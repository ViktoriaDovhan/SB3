package com.football.ua.service.impl;

import com.football.ua.service.NotificationService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private Clock clock;

    @PostConstruct
    public void init() {
        System.out.println("[NotificationService] ready at " + clock.instant());
    }

    @PreDestroy
    public void shutdown() {
        System.out.println("[NotificationService] shutting down at " + clock.instant());
    }

    @Override
    public void notifyAll(String channel, String message) {
        System.out.println("[" + clock.instant() + "] [" + channel + "] " + message);
    }
}
