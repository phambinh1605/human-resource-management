package com.rm.profile_service.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)

public class UploadService {
    @Value("${file.storage.path}")
    String fileStoragePath;

    public String handleSavingAvatar(MultipartFile file) {
        if(file.isEmpty()) return "";
        String rootPath = Paths.get(fileStoragePath).toAbsolutePath().toString();
        String finalName;
        try{
            byte[] bytes = file.getBytes();
            // Create the target directory if it doesn't exist
            File dir = new File(rootPath);
            if (!dir.exists()) {
                boolean dirCreated = dir.mkdirs();
                if (dirCreated) {
                    System.out.println("Directory created at: " + dir.getAbsolutePath());
                } else {
                    throw new IOException("Failed to create directory: " + dir.getAbsolutePath());
                }
            } else {
                System.out.println("Directory already exists at: " + dir.getAbsolutePath());
            }

            finalName = System.currentTimeMillis() + "-" + file.getOriginalFilename();
            File serverFile = new File(dir.getAbsolutePath() + File.separator + finalName);
            try (BufferedOutputStream stream = new BufferedOutputStream(new FileOutputStream(serverFile))) {
                stream.write(bytes);
                System.out.println("File saved successfully at: " + serverFile.getAbsolutePath());
            }
        } catch (IOException e) {
            throw new RuntimeException("Error saving avatar file: " + e.getMessage(), e);
        }
        return finalName;
    }

    //delete avatar
    public void handleDeleteAvatar(String avatar) {
        Path path = Paths.get(fileStoragePath, avatar);
        try{
            Files.deleteIfExists(path);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
