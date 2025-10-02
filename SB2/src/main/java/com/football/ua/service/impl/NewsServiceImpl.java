package com.football.ua.service.impl;

import com.football.ua.service.ModerationService;
import com.football.ua.service.NewsService;
import com.football.ua.service.NotificationService;
import org.springframework.stereotype.Service;

@Service
public class NewsServiceImpl implements NewsService {

    private final ModerationService moderationService;
    private final NotificationService notificationService;

    public NewsServiceImpl(ModerationService moderationService,
                           NotificationService notificationService) {
        this.moderationService = moderationService;
        this.notificationService = notificationService;
    }

    @Override
    public String publish(String title, String body) {
        String cleanBody = moderationService.moderate(body);
        notificationService.notifyAll("news", "Published: " + title);
        return cleanBody;
    }
}
