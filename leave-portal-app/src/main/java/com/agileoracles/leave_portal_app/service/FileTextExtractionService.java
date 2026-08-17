package com.agileoracles.leave_portal_app.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class FileTextExtractionService {

    public String extractText(
            MultipartFile file)
            throws IOException {

        String fileName =
                file.getOriginalFilename();

        if (fileName == null
                || fileName.isBlank()) {

            throw new IllegalArgumentException(
                    "File name is missing"
            );
        }

        String lowerCaseName =
                fileName.toLowerCase();

        if (lowerCaseName.endsWith(
                ".txt")) {

            return new String(
                    file.getBytes(),
                    StandardCharsets.UTF_8
            );
        }

        if (lowerCaseName.endsWith(
                ".pdf")) {

            try (var document =
                         Loader.loadPDF(
                                 file.getBytes()
                         )) {

                PDFTextStripper stripper =
                        new PDFTextStripper();

                return stripper
                        .getText(document);
            }
        }

        throw new IllegalArgumentException(
                "Unsupported file type. Only .txt and .pdf files are allowed."
        );
    }
}