package com.jobnest.controller;

import com.jobnest.entity.Resume;
import com.jobnest.entity.User;
import com.jobnest.service.ApplicationService;
import com.jobnest.service.FileStorageService;
import com.jobnest.service.Mapper;
import com.jobnest.service.NotificationService;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Endpoints shared by all roles: notifications, resume download, logo files. */
@RestController
@RequestMapping("/api")
public class CommonController {
    private final NotificationService notifications;
    private final ApplicationService applications;
    private final FileStorageService files;

    public CommonController(NotificationService notifications, ApplicationService applications, FileStorageService files) {
        this.notifications = notifications; this.applications = applications; this.files = files;
    }

    @GetMapping("/notifications")
    public Map<String, Object> list(@AuthenticationPrincipal User u) { return notifications.list(u); }

    @PutMapping("/notifications/{id}/read")
    public Map<String, Object> read(@AuthenticationPrincipal User u, @PathVariable Long id) {
        notifications.markRead(u, id);
        return Mapper.m("message", "Marked as read");
    }

    @PutMapping("/notifications/read-all")
    public Map<String, Object> readAll(@AuthenticationPrincipal User u) {
        notifications.markAllRead(u);
        return Mapper.m("message", "All notifications marked as read");
    }

    @GetMapping("/resumes/{id}/download")
    public ResponseEntity<Resource> download(@AuthenticationPrincipal User u, @PathVariable Long id) {
        Resume r = applications.resumeForDownload(u, id);
        Resource res = files.load(r.getFilePath());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(r.getFileName()).build().toString())
                .body(res);
    }

    @GetMapping("/files/logos/{filename}")
    public ResponseEntity<Resource> logo(@PathVariable String filename) {
        Resource res = files.load("logos/" + filename);
        String f = filename.toLowerCase();
        MediaType type = f.endsWith(".png") ? MediaType.IMAGE_PNG : f.endsWith(".gif") ? MediaType.IMAGE_GIF
                : f.endsWith(".webp") ? MediaType.parseMediaType("image/webp") : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(type).body(res);
    }
}
