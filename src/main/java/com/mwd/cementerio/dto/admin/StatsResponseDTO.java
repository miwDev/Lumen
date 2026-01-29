package com.mwd.cementerio.dto.admin;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class StatsResponseDTO {
    // 1. KPIs Generales (Tarjetas superiores)
    private long totalAyuntamientos;
    private long totalDifuntos;
    private long totalIngresosEstimados; // Basado en concesiones, por ejemplo

    // 2. Gráfica Lineal: Evolución Mensual (Últimos 6 meses)
    private List<String> mesesLabels; // ["Ene", "Feb", "Mar"...]
    private List<Long> altasPorMes;   // [5, 12, 8...]

    // 3. Gráfica Donut: Ocupación de Parcelas
    private long parcelasLibres;
    private long parcelasOcupadas;

    // 4. Gráfica Barras: Histórico Anual de Difuntos
    private List<String> aniosLabels;      // ["2023", "2024", "2025"]
    private List<Long> difuntosPorAnio;    // [120, 145, 45...]
}