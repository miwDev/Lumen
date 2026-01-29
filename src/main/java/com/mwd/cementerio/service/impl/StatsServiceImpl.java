package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.admin.StatsResponseDTO;
import com.mwd.cementerio.repository.*;
import com.mwd.cementerio.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final AyuntamientoRepository ayuntamientoRepository;
    private final DifuntoRepository difuntoRepository;
    private final ParcelaRepository parcelaRepository;
    private final ConcesionRepository concesionRepository;

    @Override
    public StatsResponseDTO getAdminStats() {
        // --- 1. CALCULAR KPIS (DATOS GENERALES) ---
        long totalAytos = ayuntamientoRepository.count();
        long totalDifuntos = difuntoRepository.count();

        // Ingresos Estimados: Contamos concesiones.
        // Si tuvieras una tabla 'Factura', sumarías el total aquí.
        long totalIngresos = concesionRepository.count();

        // Ocupación
        long totalParcelas = parcelaRepository.count();
        long parcelasOcupadas = parcelaRepository.countByConcesionIsNotNull();
        long parcelasLibres = totalParcelas - parcelasOcupadas;

        // --- 2. PROCESAR GRÁFICA LINEAL (ÚLTIMOS 6 MESES) ---
        // Calculamos fecha de inicio: hace 6 meses, día 1
        LocalDate seisMesesAtras = LocalDate.now().minusMonths(6).withDayOfMonth(1);

        // Obtenemos datos crudos: [Mes(int), Cantidad(long)]
        List<Object[]> rawMensual = difuntoRepository.countEntierrosPorMesDesde(seisMesesAtras);

        // Map para acceso rápido: Mes -> Cantidad
        Map<Integer, Long> mapaMeses = new HashMap<>();
        for (Object[] row : rawMensual) {
            // JPQL devuelve Integer para MONTH y Long para COUNT
            mapaMeses.put((Integer) row[0], (Long) row[1]);
        }

        List<String> labelsMeses = new ArrayList<>();
        List<Long> dataMeses = new ArrayList<>();

        // Iteramos los últimos 6 meses cronológicamente para rellenar huecos con 0
        for (int i = 5; i >= 0; i--) {
            LocalDate fecha = LocalDate.now().minusMonths(i);
            int mesNum = fecha.getMonthValue();

            // Nombre bonito: "Ene", "Feb"...
            String nombreMes = fecha.getMonth().getDisplayName(TextStyle.SHORT, new Locale("es", "ES"));
            // Capitalizar: "ene" -> "Ene"
            nombreMes = nombreMes.substring(0, 1).toUpperCase() + nombreMes.substring(1);

            labelsMeses.add(nombreMes);
            dataMeses.add(mapaMeses.getOrDefault(mesNum, 0L));
        }

        // --- 3. PROCESAR GRÁFICA DE BARRAS (HISTÓRICO ANUAL) ---
        // Obtenemos datos crudos: [Año(int), Cantidad(long)]
        List<Object[]> rawAnual = difuntoRepository.countDifuntosPorAnio();

        List<String> labelsAnios = new ArrayList<>();
        List<Long> dataAnios = new ArrayList<>();

        // Tomamos los últimos 8 años disponibles para no saturar la gráfica
        int maxYears = 8;
        int startIdx = Math.max(0, rawAnual.size() - maxYears);

        for (int i = startIdx; i < rawAnual.size(); i++) {
            Object[] row = rawAnual.get(i);
            labelsAnios.add(String.valueOf(row[0])); // Año
            dataAnios.add((Long) row[1]);            // Cantidad
        }

        // --- 4. CONSTRUIR DTO ---
        return StatsResponseDTO.builder()
                .totalAyuntamientos(totalAytos)
                .totalDifuntos(totalDifuntos)
                .totalIngresosEstimados(totalIngresos)
                .mesesLabels(labelsMeses)
                .altasPorMes(dataMeses)
                .parcelasLibres(parcelasLibres)
                .parcelasOcupadas(parcelasOcupadas)
                .aniosLabels(labelsAnios)
                .difuntosPorAnio(dataAnios)
                .build();
    }
}