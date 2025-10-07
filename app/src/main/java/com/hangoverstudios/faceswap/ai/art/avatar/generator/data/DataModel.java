package com.hangoverstudios.faceswap.ai.art.avatar.generator.data;

public class DataModel {
    private String tag;
    private String user_type;
    private String content;
    private String watch_ad;
    private String url;
    private String prompt;
    private String style_name;
    private double identitynet_strength_ratio;
    private double adapter_strength_ratio;
    private int num_steps;
    private int seed;

    public DataModel() {

    }

    public DataModel(String tag, String user_type, String content, String watch_ad, String url) {
        this.tag = tag;
        this.user_type = user_type;
        this.content = content;
        this.watch_ad = watch_ad;
        this.url = url;
    }

    public DataModel(String tag, String user_type, String content, String watch_ad, String url, String prompt, String style_name, double identitynet_strength_ratio, double adapter_strength_ratio, int num_steps, int seed) {
        this.tag = tag;
        this.user_type = user_type;
        this.content = content;
        this.watch_ad = watch_ad;
        this.url = url;
        this.prompt = prompt;
        this.style_name = style_name;
        this.identitynet_strength_ratio = identitynet_strength_ratio;
        this.adapter_strength_ratio = adapter_strength_ratio;
        this.num_steps = num_steps;
        this.seed = seed;
    }

    public String getTag() {

        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getStyle_name() {
        return style_name;
    }

    public void setStyle_name(String style_name) {
        this.style_name = style_name;
    }

    public double getIdentitynet_strength_ratio() {
        return identitynet_strength_ratio;
    }

    public void setIdentitynet_strength_ratio(double identitynet_strength_ratio) {
        this.identitynet_strength_ratio = identitynet_strength_ratio;
    }

    public double getAdapter_strength_ratio() {
        return adapter_strength_ratio;
    }

    public void setAdapter_strength_ratio(double adapter_strength_ratio) {
        this.adapter_strength_ratio = adapter_strength_ratio;
    }

    public int getNum_steps() {
        return num_steps;
    }

    public void setNum_steps(int num_steps) {
        this.num_steps = num_steps;
    }

    public int getSeed() {
        return seed;
    }

    public void setSeed(int seed) {
        this.seed = seed;
    }

    public String getUser_type() {
        return user_type;
    }

    public void setUser_type(String user_type) {
        this.user_type = user_type;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getWatch_ad() {
        return watch_ad;
    }

    public void setWatch_ad(String watch_ad) {
        this.watch_ad = watch_ad;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
