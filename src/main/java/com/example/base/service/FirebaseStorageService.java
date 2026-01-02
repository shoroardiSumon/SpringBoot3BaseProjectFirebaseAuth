package com.example.base.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Service interface for handling file storage operations.
 */
public interface FirebaseStorageService {

    /**
     * Uploads a file and returns its accessible URL.
     *
     * @param file      The file to upload.
     * @param ownerId   The ID of the owner of the file.
     * @param folder    The folder/category to store the file in.
     * @return The URL of the uploaded file.
     * @throws IOException If an error occurs during file upload.
     */
    String uploadFile(MultipartFile file, Integer ownerId, String folder) throws IOException;

    /**
     * Deletes a file by its URL or path.
     *
     * @param fileUrl The URL or path of the file to delete.
     */
    void deleteFile(String fileUrl);

    /**
     * Gets the public URL of a file.
     *
     * @param filePath The path of the file.
     * @return The public URL of the file.
     */
    String getFileUrl(String filePath);
}
