package com.veridox.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

@Service
public class PdfStorageService {

    private final Path storagePath;

    public PdfStorageService(
            @Value("${app.pdf.storage-path:${PDF_STORAGE_PATH:/tmp/veridox/pdfs}}") String storagePath) {
        this.storagePath = Paths.get(storagePath).toAbsolutePath().normalize();
    }

    public void store(String contractId, byte[] pdfBytes) throws IOException {
        validateContractId(contractId);
        Files.createDirectories(storagePath);
        Files.write(
                pdfPath(contractId),
                pdfBytes,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
        );
    }

    public byte[] load(String contractId) throws IOException {
        validateContractId(contractId);
        return Files.readAllBytes(pdfPath(contractId));
    }

    private Path pdfPath(String contractId) {
        return storagePath.resolve(contractId + ".pdf").normalize();
    }

    private void validateContractId(String contractId) {
        if (contractId == null || !contractId.matches("[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException("Invalid contract ID");
        }
    }
}
