package com.tool.system.domain.vo;

public class VideoInfo {
    // 无水印视频地址
    private String videoUrl;
    // 封面地址
    private String coverUrl;

    // getter & setter
    public String getVideoUrl() {
        return videoUrl;
    }
    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }
    public String getCoverUrl() {
        return coverUrl;
    }
    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }
}