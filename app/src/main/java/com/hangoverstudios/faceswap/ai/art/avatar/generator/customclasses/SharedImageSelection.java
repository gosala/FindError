package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

public class SharedImageSelection {
    private static Uri selectedImageUri = null;
    private static boolean isDemoImage = false; // Track if demo clicked
    private static boolean isGalleryImageSelected = false; // Track if demo clicked
    private static boolean isRecentImageSelected = false; // Track if demo clicked
    private static String fromOption; // Track if demo clicked

    public static boolean isIsGalleryImageSelected() {
        return isGalleryImageSelected;
    }

    public static void setIsGalleryImageSelected(boolean isGalleryImageSelected) {
        SharedImageSelection.isGalleryImageSelected = isGalleryImageSelected;
    }

    public static boolean isIsRecentImageSelected() {
        return isRecentImageSelected;
    }

    public static void setIsRecentImageSelected(boolean isRecentImageSelected) {
        SharedImageSelection.isRecentImageSelected = isRecentImageSelected;
    }

    private static GalleryUpdateListener listener;

    public interface GalleryUpdateListener {
        void onSelectionChanged();
    }

    public static void setSelectedImageUri(Uri uri, boolean isDemo, String from) {
        selectedImageUri = uri;
        isDemoImage = isDemo;
        fromOption = from;
        /*if (listener != null) {
            listener.onSelectionChanged();
        }*/


        if (listener != null) {
            new Handler(Looper.getMainLooper()).post(() -> listener.onSelectionChanged());
        }
    }

    public static void setSelectedImageUri(Uri selectedImageUri) {
        SharedImageSelection.selectedImageUri = selectedImageUri;
    }

    public static String getFrom() {
        return fromOption;
    }

    public static void setFrom(String from) {
        fromOption = from;
    }

    public static Uri getSelectedImageUri() {
        return selectedImageUri;
    }

    public static boolean isDemoImageSelected() {
        return isDemoImage;
    }

    public static void clear() {
        selectedImageUri = null;
        isDemoImage = false;
        if (listener != null) listener.onSelectionChanged();
    }

    public static void setListener(GalleryUpdateListener updateListener) {
        listener = updateListener;
    }
}
