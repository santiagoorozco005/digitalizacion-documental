package com.clubcampestrearmenia.digitalizaciondocumental.service.impl;

import com.clubcampestrearmenia.digitalizaciondocumental.service.FileStorageService;
import com.clubcampestrearmenia.digitalizaciondocumental.util.FileUtils;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.NoSuchAlgorithmException;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    @Value("${app.storage.path}")
    private String storagePath;

    private static final long MAX_FILE_SIZE = 52428800; // 50 MB en bytes

    @PostConstruct
    public void init() {
        System.out.println("===========================================");
        System.out.println("📂 RUTA DE ALMACENAMIENTO CONFIGURADA:");
        System.out.println("   " + storagePath);
        System.out.println("===========================================");
    }

    @Override
    public String storeFile(MultipartFile file, Long areaId, Integer year) throws IOException {
        // Validar archivo
        validateFile(file);

        // Crear estructura de directorios: storage/area_id/year/
        Path directoryPath = Paths.get(storagePath, areaId.toString(), year.toString());

        // Crear directorios si no existen
        if (!Files.exists(directoryPath)) {
            Files.createDirectories(directoryPath);
            System.out.println("✅ Directorio creado: " + directoryPath.toAbsolutePath());
        }

        // Generar nombre único
        String uniqueFileName = FileUtils.generateUniqueFileName(file.getOriginalFilename());

        // Ruta completa del archivo
        Path filePath = directoryPath.resolve(uniqueFileName);

        System.out.println("📁 Guardando archivo en: " + filePath.toAbsolutePath());

        // Copiar archivo
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        }

        System.out.println("✅ Archivo guardado exitosamente");

        // IMPORTANTE: Retornar ruta con barras normales (/) para compatibilidad multiplataforma
        String relativePath = String.format("%d/%d/%s", areaId, year, uniqueFileName);

        return relativePath;
    }

    @Override
    public String generateFileHash(MultipartFile file) throws IOException, NoSuchAlgorithmException {
        try (InputStream inputStream = file.getInputStream()) {
            return FileUtils.generateFileHash(inputStream);
        }
    }

    @Override
    public Resource loadFileAsResource(String filePath) {
        try {
            // Normalizar la ruta (convertir \ a / si es necesario)
            String normalizedPath = filePath.replace("\\", "/");

            Path file = Paths.get(storagePath).resolve(normalizedPath).normalize();
            Resource resource = new UrlResource(file.toUri());

            if (resource.exists() && resource.isReadable()) {
                System.out.println("✅ Archivo encontrado: " + file.toAbsolutePath());
                return resource;
            } else {
                throw new RuntimeException("Archivo no encontrado: " + filePath);
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("Error al cargar archivo: " + filePath, ex);
        }
    }

    @Override
    public void deleteFile(String filePath) {
        try {
            // Normalizar la ruta
            String normalizedPath = filePath.replace("\\", "/");

            Path file = Paths.get(storagePath).resolve(normalizedPath).normalize();
            Files.deleteIfExists(file);
            System.out.println("✅ Archivo eliminado: " + file.toAbsolutePath());
        } catch (IOException ex) {
            throw new RuntimeException("Error al eliminar archivo: " + filePath, ex);
        }
    }

    @Override
    public void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("El archivo está vacío");
        }

        if (!FileUtils.isPDF(file.getOriginalFilename())) {
            throw new IllegalArgumentException("Solo se permiten archivos PDF");
        }

        if (!FileUtils.isValidSize(file.getSize(), MAX_FILE_SIZE)) {
            throw new IllegalArgumentException("El archivo excede el tamaño máximo de 50 MB");
        }
    }
}