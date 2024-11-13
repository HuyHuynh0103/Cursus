package com.fsa.cursus.service.impl;

import com.cloudinary.Cloudinary;
import com.fsa.cursus.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service("cloudFileService")
public class CloudFileServiceImpl implements FileService {
    private final Cloudinary cloudinary;

    @Autowired
    public CloudFileServiceImpl(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    @Override
    public String uploadFile(MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return null; // Or throw an exception (optional)
            }

            Map<String, String> data = cloudinary.uploader().upload(file.getBytes(), Map.of());
            return data.getOrDefault("url", "").toString();
        } catch (IOException io) {
            io.printStackTrace();
            return null;
        }
    }

    @Override
    public String uploadVideoFile(MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return null; // Or throw an exception (optional)
            }

            Map<String, Object> options = Map.of("resource_type", "video");
            Map<String, String> data = cloudinary.uploader().upload(file.getBytes(), options);
            return data.getOrDefault("url", "").toString();
        } catch (IOException io) {
            io.printStackTrace();
            return null;
        }
    }
}