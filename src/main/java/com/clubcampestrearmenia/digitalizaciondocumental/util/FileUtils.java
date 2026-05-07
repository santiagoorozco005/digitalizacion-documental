package com.clubcampestrearmenia.digitalizaciondocumental.util;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileUtils {

    // Generar hash SHA-256 de un archivo
    public static String generateFileHash(InputStream inputStream) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] buffer = new byte[8192];
        int bytesRead;

        while ((bytesRead = inputStream.read(buffer)) != -1) {
            digest.update(buffer, 0, bytesRead);
        }

        byte[] hashBytes = digest.digest();
        StringBuilder sb = new StringBuilder();
        for (byte b : hashBytes) {
            sb.append(String.format("%02x", b));
        }

        return sb.toString();
    }

    // Generar nombre único para archivo
    public static String generateUniqueFileName(String originalFileName) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
        String extension = getFileExtension(originalFileName);
        String baseName = getFileNameWithoutExtension(originalFileName);

        // Limpiar nombre (solo letras, números, guiones y guiones bajos)
        baseName = baseName.replaceAll("[^a-zA-Z0-9_-]", "_");

        return baseName + "_" + timestamp + extension;
    }

    // Obtener extensión del archivo
    public static String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }

    // Obtener nombre sin extensión
    public static String getFileNameWithoutExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return fileName;
        }
        return fileName.substring(0, fileName.lastIndexOf("."));
    }

    // Validar que sea PDF
    public static boolean isPDF(String fileName) {
        return fileName != null && fileName.toLowerCase().endsWith(".pdf");
    }

    // Validar tamaño (en bytes)
    public static boolean isValidSize(long size, long maxSizeInBytes) {
        return size > 0 && size <= maxSizeInBytes;
    }
}