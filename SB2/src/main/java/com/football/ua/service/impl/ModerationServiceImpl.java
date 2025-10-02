package com.football.ua.service.impl;

import com.football.ua.service.ModerationService;
import com.football.ua.util.ContentFilter;
import org.springframework.stereotype.Service;

@Service
public class ModerationServiceImpl implements ModerationService {

    private final ContentFilter contentFilter;

    public ModerationServiceImpl(ContentFilter contentFilter) {
        this.contentFilter = contentFilter;
    }

    @Override
    public String moderate(String text) {
        return contentFilter.filter(text);
    }
}
