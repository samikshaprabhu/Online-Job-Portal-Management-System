package com.jobnest.service;

import com.jobnest.entity.Notification;
import com.jobnest.entity.User;
import com.jobnest.exception.ApiException;
import com.jobnest.repository.NotificationRepository;
import com.jobnest.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class NotificationService {
    private final NotificationRepository repo;
    private final UserRepository users;

    public NotificationService(NotificationRepository repo, UserRepository users) {
        this.repo = repo; this.users = users;
    }

    public void notify(User user, String message) {
        Notification n = new Notification();
        n.setUser(user);
        n.setMessage(message);
        repo.save(n);
    }

    public void notifyAdmins(String message) {
        for (User u : users.findAllByOrderByCreatedAtDesc())
            if ("ADMIN".equals(u.getRole().getName())) notify(u, message);
    }

    public Map<String, Object> list(User user) {
        List<Map<String, Object>> items = repo.findTop50ByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(Mapper::notification).toList();
        return Mapper.m("items", items, "unread", repo.countByUserIdAndReadFalse(user.getId()));
    }

    @Transactional
    public void markRead(User user, Long id) {
        Notification n = repo.findById(id).orElseThrow(() -> ApiException.notFound("Notification not found"));
        if (!n.getUser().getId().equals(user.getId())) throw ApiException.forbidden("Not your notification");
        n.setRead(true);
        repo.save(n);
    }

    @Transactional
    public void markAllRead(User user) {
        List<Notification> list = repo.findByUserIdAndReadFalse(user.getId());
        list.forEach(n -> n.setRead(true));
        repo.saveAll(list);
    }
}
