package com.tekion.news.controller.web;

public class StoryNotFoundException extends RuntimeException {

    private final String storyId;

    public StoryNotFoundException(String storyId) {
        super("Story not found: " + storyId);
        this.storyId = storyId;
    }

    public String getStoryId() {
        return storyId;
    }
}
