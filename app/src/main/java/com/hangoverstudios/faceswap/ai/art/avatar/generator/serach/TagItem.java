package com.hangoverstudios.faceswap.ai.art.avatar.generator.serach;

public class TagItem {
    private final String localizedTag;
    private final String englishTag;

    public TagItem(String localizedTag, String englishTag) {
        this.localizedTag = (localizedTag != null) ? localizedTag : "";
        this.englishTag = (englishTag != null) ? englishTag : "";
    }

    public String getLocalizedTag() {
        return localizedTag;
    }

    public String getEnglishTag() {
        return englishTag;
    }
}
