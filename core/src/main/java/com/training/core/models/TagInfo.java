package com.training.core.models;

public class TagInfo {

    private final String tagId;
    private final String tagTitle;

    public TagInfo(String tagId, String tagTitle) {
        this.tagId = tagId;
        this.tagTitle = tagTitle;
    }

    public String getTagId() {
        return tagId;
    }

    public String getTagTitle() {
        return tagTitle;
    }
}
