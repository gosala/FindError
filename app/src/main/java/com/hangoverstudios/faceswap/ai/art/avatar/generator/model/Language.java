package com.hangoverstudios.faceswap.ai.art.avatar.generator.model;

public class Language {
    private String convertedName; // Localized name
    private String englishName;   // English name
    private String code;          // Language code
    private boolean isSelected;   // Selection state
    private String launguageCountryIcon;   // Selection state

    public Language(String convertedName, String englishName, String code) {
        this.convertedName = convertedName;
        this.englishName = englishName;
        this.code = code;
        this.isSelected = false; // Default to not selected
    }

    public Language(String convertedName, String englishName, String code,String launguageCountryIcon) {
        this.convertedName = convertedName;
        this.englishName = englishName;
        this.code = code;
        this.launguageCountryIcon = launguageCountryIcon;
        this.isSelected = false; // Default to not selected
    }

    public String getLaunguageCountryIcon() {
        return launguageCountryIcon;
    }

    public void setLaunguageCountryIcon(String launguageCountryIcon) {
        this.launguageCountryIcon = launguageCountryIcon;
    }

    public String getConvertedName() {
        return convertedName;
    }

    public void setConvertedName(String convertedName) {
        this.convertedName = convertedName;
    }

    public String getEnglishName() {
        return englishName;
    }

    public void setEnglishName(String englishName) {
        this.englishName = englishName;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}
