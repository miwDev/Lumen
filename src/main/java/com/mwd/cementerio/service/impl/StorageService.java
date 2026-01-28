package com.mwd.cementerio.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class StorageService {

    @Value("${app.assets.root}")
    private String assetsRoot;

    /**
     * Guarda un archivo en la subcarpeta especificada.
     *
     * @param file       El archivo a guardar
     * @param folderName El nombre de la subcarpeta (ej: "aytoProfiles", "difuntos", "parcelas")
     * @return La ruta relativa para guardar en BD (ej: "assets/aytoProfiles/foto.jpg")
     */
    public String store(MultipartFile file, String folderName) {
        if (file.isEmpty()) {
            return null;
        }

        try {
            Path folderPath = Paths.get(assetsRoot).resolve(folderName);

            if (!Files.exists(folderPath)) {
                Files.createDirectories(folderPath);
            }

            String filename = UUID.randomUUID().toString();
            String originalFilename = file.getOriginalFilename();
            String extension = "";

            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String storedFilename = filename + extension;

            Path destinationFile = folderPath.resolve(storedFilename);
            Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);

            return "assets/" + folderName + "/" + storedFilename;

        } catch (IOException e) {
            throw new RuntimeException("Fallo al guardar el fichero en " + folderName, e);
        }
    }

    public void deleteFile(String relativePath) {
        if (relativePath == null) return;
        try {
            String cleanPath = relativePath.replace("assets/", "");

            Path file = Paths.get(assetsRoot).resolve(cleanPath);
            Files.deleteIfExists(file);
        } catch (IOException e) {
            System.err.println("Error borrando fichero: " + e.getMessage());
        }
    }
}