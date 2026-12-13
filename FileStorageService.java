package com.jobnest.service;

import com.jobnest.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {
    private final Path root;

    public FileStorageService(@Value("${app.upload-dir}") String dir) throws IOException {
        this.root = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(root.resolve("resumes"));
        Files.createDirectories(root.resolve("logos"));
    }

    /** Stores a PDF resume and returns its relative path (resumes/uuid.pdf). */
    public String storeResume(MultipartFile file) {
        if (file == null || file.isEmpty()) throw ApiException.badRequest("Please choose a PDF file.");
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (!name.endsWith(".pdf")) throw ApiException.badRequest("Only PDF resumes are allowed.");
        try (InputStream in = file.getInputStream()) {
            byte[] head = in.readNBytes(4);
            if (head.length < 4 || head[0] != '%' || head[1] != 'P' || head[2] != 'D' || head[3] != 'F')
                throw ApiException.badRequest("The uploaded file is not a valid PDF.");
        } catch (IOException e) {
            throw ApiException.badRequest("Could not read the uploaded file.");
        }
        return save(file, "resumes", ".pdf");
    }

    public String storeLogo(MultipartFile file) {
        if (file == null || file.isEmpty()) throw ApiException.badRequest("Please choose an image file.");
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        String ext = name.contains(".") ? name.substring(name.lastIndexOf('.')) : "";
        if (!Set.of(".png", ".jpg", ".jpeg", ".webp", ".gif").contains(ext))
            throw ApiException.badRequest("Logo must be a PNG, JPG, WEBP or GIF image.");
        return save(file, "logos", ext);
    }

    private String save(MultipartFile file, String folder, String ext) {
        String stored = UUID.randomUUID() + ext;
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, root.resolve(folder).resolve(stored), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ApiException(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR, "Could not store file.");
        }
        return folder + "/" + stored;
    }

    public Resource load(String relativePath) {
        try {
            Path p = root.resolve(relativePath).normalize();
            if (!p.startsWith(root)) throw ApiException.badRequest("Invalid file path.");
            Resource r = new UrlResource(p.toUri());
            if (!r.exists()) throw ApiException.notFound("File not found.");
            return r;
        } catch (java.net.MalformedURLException e) {
            throw ApiException.notFound("File not found.");
        }
    }
}
