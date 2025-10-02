package com.football.ua.model;

import jakarta.validation.constraints.NotBlank;

public class News {
    public Long id;

    @NotBlank
    public String title;

    @NotBlank
    public String content;

    public int likes;
}
