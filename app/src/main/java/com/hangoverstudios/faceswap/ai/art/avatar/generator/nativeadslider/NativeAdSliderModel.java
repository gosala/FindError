package com.hangoverstudios.faceswap.ai.art.avatar.generator.nativeadslider;

public class NativeAdSliderModel {

    private String  sliderImage ;
    private String sliderAppUrl;


    public NativeAdSliderModel(String sliderImage, String sliderAppUrl) {
        this.sliderImage = sliderImage;
        this.sliderAppUrl = sliderAppUrl;
    }

    public String getSliderImage() {
        return sliderImage;
    }


    public String getSliderAppUrl() {
        return sliderAppUrl;
    }

}
