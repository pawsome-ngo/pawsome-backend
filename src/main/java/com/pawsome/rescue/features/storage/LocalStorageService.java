package com.pawsome.rescue.features.storage;

import com.pawsome.rescue.features.storage.exception.StorageException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class LocalStorageService {

    private static final Logger logger = LoggerFactory.getLogger(LocalStorageService.class);
    private final Path fileStorageLocation;

    @Autowired
    public LocalStorageService(@Value("${file.upload-dir}") String uploadDir) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new StorageException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    /**
     * Stores a file with a UUID-based name. (Calls the prefixed version with empty prefix).
     * @param file The file to store.
     * @return The generated filename (e.g., "UUID.ext").
     */
    public String storeFile(MultipartFile file) {
        // Call the new method with an empty prefix for backward compatibility and non-chat uploads
        return storeFile(file, "");
    }

    /**
     * Stores a file with an optional prefix and a UUID-based name.
     * Ensures the prefix is clean (alphanumeric + underscore).
     * @param file The file to store.
     * @param prefix A string to prepend to the UUID (e.g., "chat"). Should not include trailing underscore.
     * @return The generated filename (e.g., "prefix_UUID.ext" or "UUID.ext" if prefix is empty/null).
     */
    public String storeFile(MultipartFile file, String prefix) {
        if (file == null || file.isEmpty()) {
            throw new StorageException("Failed to store empty file.");
        }
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        String fileExtension = "";
        try {
            // Basic check for potentially malicious extensions or very long names
            if (originalFileName == null || originalFileName.length() > 255 || originalFileName.matches(".*\\.(exe|bat|sh|php|js)$")) {
                // Allow common media/doc types, reject others (adjust regex as needed)
                if (!originalFileName.matches("(?i).*\\.(jpg|jpeg|png|gif|webp|mp4|mov|avi|mp3|wav|ogg|pdf|doc|docx|txt)$")) {
                    logger.warn("Potentially unsafe or overly long filename rejected: {}", originalFileName);
                    throw new StorageException("Invalid or potentially unsafe filename: " + originalFileName);
                }
            }
            int lastDot = originalFileName.lastIndexOf(".");
            if (lastDot != -1) {
                fileExtension = originalFileName.substring(lastDot);
                // Basic validation for extension length
                if (fileExtension.length() > 6) {
                    fileExtension = ""; // Ignore overly long extensions
                    logger.warn("Ignoring potentially invalid file extension for original file: {}", originalFileName);
                }
            }
        } catch (Exception e) {
            logger.warn("Could not determine file extension for: {}", originalFileName, e);
            fileExtension = ""; // Ensure it's empty on error
        }

        // Clean the prefix: allow only letters, numbers, underscore. Add underscore if prefix exists.
        String cleanPrefix = (prefix == null || prefix.isBlank())
                ? ""
                : prefix.replaceAll("[^a-zA-Z0-9_]", "") + "_";

        String uniqueID = UUID.randomUUID().toString();
        // Construct filename: prefix_UUID.extension (or UUID.extension if no prefix)
        String finalFileName = cleanPrefix + uniqueID + fileExtension;

        try {
            // Final security check on the generated name
            if (finalFileName.contains("..")) {
                throw new StorageException("Generated filename contains invalid path sequence: " + finalFileName);
            }

            Path targetLocation = this.fileStorageLocation.resolve(finalFileName).normalize();

            // Double check it's still within the storage location after normalization
            if (!targetLocation.startsWith(this.fileStorageLocation)) {
                throw new StorageException("Target path is outside storage directory: " + finalFileName);
            }

            // Prevent overwriting - though UUID makes this highly unlikely
            if (Files.exists(targetLocation)) {
                logger.error("Generated filename collision (highly unlikely): {}", finalFileName);
                // Regenerate or throw error
                finalFileName = cleanPrefix + UUID.randomUUID().toString() + fileExtension; // Try one more time
                targetLocation = this.fileStorageLocation.resolve(finalFileName).normalize();
                if (Files.exists(targetLocation) || !targetLocation.startsWith(this.fileStorageLocation)) { // Check again
                    throw new StorageException("Filename collision occurred after retry for: " + finalFileName);
                }
            }


            // Copy the file to the target location
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            logger.info("Stored file successfully: {}", finalFileName);
            return finalFileName; // Return the actual filename (e.g., "chat_UUID.ext")

        } catch (IOException ex) {
            logger.error("Could not store file {}. Original name: {}", finalFileName, originalFileName, ex);
            throw new StorageException("Could not store file " + finalFileName + ". Please try again!", ex);
        }
    }

    public Resource loadFileAsResource(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                return resource;
            } else {
                throw new StorageException("File not found " + fileName);
            }
        } catch (MalformedURLException ex) {
            throw new StorageException("File not found " + fileName, ex);
        }
    }

    // Optional: Add a delete method if you need it
    public void deleteFile(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            if (Files.exists(filePath)) {
                Files.delete(filePath);
            }
        } catch (IOException ex) {
            throw new StorageException("Could not delete file " + fileName, ex);
        }
    }

    public void deleteAllFiles() {
        logger.warn("Attempting to delete all files in upload directory: {}", fileStorageLocation);
        try {
            // Iterate and delete files first
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(fileStorageLocation)) {
                for (Path entry : stream) {
                    if (Files.isRegularFile(entry)) {
                        Files.delete(entry);
                    } else if (Files.isDirectory(entry)) {
                        FileSystemUtils.deleteRecursively(entry); // Delete subdirectories if any
                    }
                }
            }
            logger.info("Successfully deleted contents of upload directory.");
        } catch (IOException e) {
            logger.error("Could not delete all files in upload directory: {}", fileStorageLocation, e);
            // Decide if this should throw an exception or just log
            throw new StorageException("Could not delete all files in upload directory.", e);
        }
    }
}