package com.example.base.service.impl;

import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageException;
import com.example.base.service.FirebaseStorageService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;

/**
 * Implementation of FirebaseStorageService for handling file uploads to Firebase Storage.
 */
@Service
@RequiredArgsConstructor
public class FirebaseStorageServiceImpl implements FirebaseStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FirebaseStorageServiceImpl.class);

    private final Storage storage;

    @Value("${BUCKET_NAME:default-bucket}")
    private String bucketName;

    @Value("${FIREBASE_URL:https://firebasestorage.googleapis.com/v0/b/}")
    private String firebaseUrl;

    /**
     * {@inheritDoc}
     */
    @Override
    public String uploadFile(MultipartFile file, Integer ownerId, String folder) throws IOException {
        Objects.requireNonNull(file, "File must not be null.");
        Objects.requireNonNull(folder, "Folder must not be null.");

        if (file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty.");
        }

        String fileExtension = getFileExtension(file.getOriginalFilename());
        String mimeType = file.getContentType();

        String fileKey = String.format("%s/%d/%s.%s", folder, ownerId, UUID.randomUUID(), fileExtension);
        BlobId blobId = BlobId.of(bucketName, fileKey);
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId).setContentType(mimeType).build();

        try (InputStream stream = file.getInputStream()) {
            storage.create(blobInfo, stream.readAllBytes());
            String encodedFileKey = URLEncoder.encode(fileKey, StandardCharsets.UTF_8);
            String fileUrl = String.format("%s%s/o/%s?alt=media", firebaseUrl, bucketName, encodedFileKey);
            logger.info("File uploaded successfully: {}", fileUrl);
            return fileUrl;
        } catch (StorageException | IOException e) {
            logger.error("Failed to upload file to Firebase Storage: {}", e.getMessage(), e);
            throw new IOException("Error uploading file to Firebase Storage", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) {
            logger.warn("Attempted to delete a file with a null or empty URL.");
            return;
        }

        try {
            BlobId blobId = BlobId.of(bucketName, fileUrl);
            boolean deleted = storage.delete(blobId);

            if (deleted) {
                logger.info("Successfully deleted file from Firebase Storage: {}", fileUrl);
            } else {
                logger.warn("File not found or already deleted: {}", fileUrl);
            }
        } catch (StorageException e) {
            logger.error("Error deleting file from Firebase Storage: {} - {}", fileUrl, e.getMessage(), e);
            throw new RuntimeException("Failed to delete file: " + fileUrl, e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getFileUrl(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            return null;
        }
        String encodedFileKey = URLEncoder.encode(filePath, StandardCharsets.UTF_8);
        return String.format("%s%s/o/%s?alt=media", firebaseUrl, bucketName, encodedFileKey);
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "bin";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1);
    }

}
