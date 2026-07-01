package com.tool.common.core.domain;

public class InpaintDTO {
    // 前端传的原图base64
    private String image;
    // 前端传的遮罩图base64
    private String mask;

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getMask() {
        return mask;
    }

    public void setMask(String mask) {
        this.mask = mask;
    }
}