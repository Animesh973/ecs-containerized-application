package com.veridox;

import com.veridox.service.PdfStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PdfStorageServiceTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    public void storeAndLoad_ShouldPersistPdfBytes() throws Exception {
        PdfStorageService storageService = new PdfStorageService(temporaryDirectory.toString());
        byte[] pdfBytes = "test-pdf-content".getBytes();

        storageService.store("contract-123", pdfBytes);

        assertArrayEquals(pdfBytes, storageService.load("contract-123"));
    }

    @Test
    public void store_ShouldRejectPathTraversalContractId() {
        PdfStorageService storageService = new PdfStorageService(temporaryDirectory.toString());

        assertThrows(
                IllegalArgumentException.class,
                () -> storageService.store("../outside", "test".getBytes())
        );
    }
}
