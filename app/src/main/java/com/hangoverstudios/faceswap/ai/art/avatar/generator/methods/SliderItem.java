package com.hangoverstudios.faceswap.ai.art.avatar.generator.methods;

public class SliderItem {
    private final int imageResourceId;
    private final String title;
    private final String subtitle;

    public SliderItem(int imageResourceId, String title, String subtitle) {
        this.imageResourceId = imageResourceId;
        this.title = title;
        this.subtitle = subtitle;
    }

    public int getImageResourceId() {
        return imageResourceId;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }
}

