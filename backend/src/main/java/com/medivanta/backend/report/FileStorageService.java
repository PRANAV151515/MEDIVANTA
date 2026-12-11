package com.medivanta.backend.report;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final String PDF_SIGNATURE = "%PDF-";

    private final Path rootDir;

    public FileStorageService(@Value("${app.storage.reports-dir}") String reportsDir) throws IOException {
        this.rootDir = Paths.get(reportsDir).toAbsolutePath().normalize();
        Files.createDirectories(rootDir);
    }

    public String storePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");
        }

        if (!hasPdfSignature(file)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PDF files are allowed");
        }

        String storedName = UUID.randomUUID() + ".pdf";
        Path target = rootDir.resolve(storedName).normalize();

        if (!target.startsWith(rootDir)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid file path");
        }

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store file");
        }

        return storedName;
    }

    public Path resolve(String storedFileName) {
        Path path = rootDir.resolve(storedFileName).normalize();

        if (!path.startsWith(rootDir) || !Files.exists(path)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found");
        }

        return path;
    }

    private boolean hasPdfSignature(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            byte[] header = in.readNBytes(PDF_SIGNATURE.length());
            return new String(header, StandardCharsets.US_ASCII).equals(PDF_SIGNATURE);
        } catch (IOException e) {
            return false;
        }
    }
}