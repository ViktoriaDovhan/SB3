package com.football.ua.util;

import java.util.Set;

public class ProfanityContentFilter implements ContentFilter {

    private final Set<String> banned;

    public ProfanityContentFilter(Set<String> banned) {
        this.banned = banned;
    }

    @Override
    public String filter(String input) {
        String result = input;
        for (String w : banned) {
            result = result.replaceAll("(?i)\\b" + w + "\\b", "***");
        }
        return result;
    }
}
