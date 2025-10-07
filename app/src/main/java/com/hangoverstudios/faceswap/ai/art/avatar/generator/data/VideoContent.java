package com.hangoverstudios.faceswap.ai.art.avatar.generator.data;

public class VideoContent {
    private final String tag;
    private final String user_type;
    private final String content;
    private final String watch_ad;
    private final String url;

    // Constructor
    public VideoContent(String tag, String user_type, String content, String watch_ad, String url) {
        this.tag = tag;
        this.user_type = user_type;
        this.content = content;
        this.watch_ad = watch_ad;
        this.url = url;
    }

    // Getters
    public String getTag() {
        return tag;
    }

    public String getUserType() {
        return user_type;
    }

    public String getContent() {
        return content;
    }

    public String getWatchAd() {
        return watch_ad;
    }

    public String getUrl() {
        return url;
    }

    @Override
    public String toString() {
        return "VideoContent{" +
                "tag='" + tag + '\'' +
                ", user_type='" + user_type + '\'' +
                ", content='" + content + '\'' +
                ", watch_ad='" + watch_ad + '\'' +
                ", url='" + url + '\'' +
                '}';
    }
}


