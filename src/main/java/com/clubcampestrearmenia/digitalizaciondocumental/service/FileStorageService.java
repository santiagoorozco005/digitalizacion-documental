package com.clubcampestrearmenia.digitalizaciondocumental.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;

public interface FileStorageService {

    // Almacenar archivo y retornar ruta
    String storeFile(MultipartFile file, Long areaId, Integer year) throws IOException;

    // Generar hash del archivo
    String generateFileHash(MultipartFile file) throws IOException, NoSuchAlgorithmException;

    // Cargar archivo como Resource
    Resource loadFileAsResource(String filePath);

    // Eliminar archivo físico
    void deleteFile(String filePath);

    // Validar archivo
    void validateFile(MultipartFile file);
}