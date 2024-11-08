package com.fsa.cursus.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {
    String uploadFile(MultipartFile file);
    String uploadVideoFile(MultipartFile file);
}

