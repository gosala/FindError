package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackmodel;

public class FacePackDataModel {
    private String categoryName, thumbImage, packInfoImage,dialogPurchaseImage, packDesc, freePackCountUpto, totalItemCount, subscriptionKey;

    public FacePackDataModel(String categoryNameLoc, String packDesc, String thumbImage,String dialogPurchaseImage, String packInfoImage, String freePackCountUpto, String totalItemCount, String subscriptionKey) {
        this.categoryName = categoryNameLoc;
        this.thumbImage = thumbImage;
        this.packInfoImage = packInfoImage;
        this.dialogPurchaseImage = dialogPurchaseImage;
        this.packDesc = packDesc;
        this.freePackCountUpto = freePackCountUpto;
        this.totalItemCount = totalItemCount;
        this.subscriptionKey = subscriptionKey;
    }

    public String getDialogPurchaseImage() {
        return dialogPurchaseImage;
    }

    public void setDialogPurchaseImage(String dialogPurchaseImage) {
        this.dialogPurchaseImage = dialogPurchaseImage;
    }

    public String getSubscriptionKey() {
        return subscriptionKey;
    }

    public void setSubscriptionKey(String subscriptionKey) {
        this.subscriptionKey = subscriptionKey;
    }

    public String getTotalItemCount() {
        return totalItemCount;
    }

    public void setTotalItemCount(String totalItemCount) {
        this.totalItemCount = totalItemCount;
    }

    public String getFreePackCountUpto() {
        return freePackCountUpto;
    }

    public void setFreePackCountUpto(String freePackCountUpto) {
        this.freePackCountUpto = freePackCountUpto;
    }

    public String getPackDesc() {
        return packDesc;
    }

    public void setPackDesc(String packDesc) {
        this.packDesc = packDesc;
    }

    public String getPackInfoImage() {
        return packInfoImage;
    }

    public void setPackInfoImage(String packInfoImage) {
        this.packInfoImage = packInfoImage;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getThumbImage() {
        return thumbImage;
    }

    public void setThumbImage(String thumbImage) {
        this.thumbImage = thumbImage;
    }
}
