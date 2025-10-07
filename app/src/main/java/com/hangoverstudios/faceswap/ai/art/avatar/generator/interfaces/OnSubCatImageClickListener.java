package com.hangoverstudios.faceswap.ai.art.avatar.generator.interfaces;

import java.util.List;

public interface OnSubCatImageClickListener {
    void onSubCatImageClick(List<String> urls, String name);

    void onSubCatImageClick(List<String> imageUrls, int position, String name);

    void onSubCatImageClick(List<String> imageUrls, int position, String name, String locName);

}
