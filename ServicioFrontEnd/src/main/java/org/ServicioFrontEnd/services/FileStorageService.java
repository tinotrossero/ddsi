package org.ServicioFrontEnd.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);
    private final Path uploadPath;

    public FileStorageService() {
        // Get the path relative to the ServicioFrontEnd module
        String moduleDir = System.getProperty("user.dir");
        logger.info("=== FileStorageService Initialization ===");
        logger.info("Working directory: {}", moduleDir);

        if (moduleDir.endsWith("2025-tpa-mi-no-grupo-07")) {
            // Running from parent directory, navigate to ServicioFrontEnd
            uploadPath = Paths.get(moduleDir, "ServicioFrontEnd/src/main/resources/static/uploads");
        } else {
            // Running from ServicioFrontEnd directory
            uploadPath = Paths.get(moduleDir, "src/main/resources/static/uploads");
        }

        logger.info("Upload path configured: {}", uploadPath.toAbsolutePath());

        try {
            Files.createDirectories(uploadPath);
            logger.info("Upload directory created/verified successfully");
        } catch (IOException e) {
            logger.error("Failed to create upload directory", e);
            throw new RuntimeException("No se pudo crear el directorio de uploads", e);
        }
    }

    public String saveFile(MultipartFile file) {
        if (file.isEmpty()) {
            logger.warn("Attempted to save empty file");
            throw new IllegalArgumentException("El archivo está vacío");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            logger.warn("Attempted to save file with invalid name");
            throw new IllegalArgumentException("Nombre de archivo inválido");
        }

        String extension = getFileExtension(originalFilename);
        String uniqueFilename = UUID.randomUUID().toString() + extension;

        try {
            Path targetLocation = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            logger.info("=== File Saved Successfully ===");
            logger.info("Original filename: {}", originalFilename);
            logger.info("Saved as: {}", uniqueFilename);
            logger.info("Full path: {}", targetLocation.toAbsolutePath());
            logger.info("File exists: {}", Files.exists(targetLocation));
            logger.info("Returning URL: /uploads/{}", uniqueFilename);

            return "/uploads/" + uniqueFilename;
        } catch (IOException e) {
            logger.error("Error saving file: {}", originalFilename, e);
            throw new RuntimeException("Error al guardar el archivo: " + originalFilename, e);
        }
    }

    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf(".");
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex);
    }

    public void deleteFile(String fileUrl) {
        if (fileUrl == null || !fileUrl.startsWith("/uploads/")) {
            return;
        }

        String filename = fileUrl.substring("/uploads/".length());
        try {
            Path filePath = uploadPath.resolve(filename);
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Error al eliminar el archivo: " + filename, e);
        }
    }
}