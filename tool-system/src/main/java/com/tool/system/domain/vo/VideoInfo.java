package com.tool.system.domain.vo;

import lombok.Data;

import java.util.List;

@Data
public class VideoInfo {
    // 原有字段
    private String videoUrl;
    private String coverUrl;

    // 新增：幻灯片/实况照片无水印原图列表
    private List<String> imageUrlList;
}