package com.tool.system.domain.vo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConsumeTimeVo {
    // 用户openId
    @NotBlank(message = "用户标识不能为空")
    private String userId;

    // 业务类型 highWaterMark=高阶去水印
    @NotBlank(message = "业务类型不能为空")
    private String type;

    // 幂等唯一ID，前端随机uuid
    @NotBlank(message = "幂等标识不能为空")
    private String uniqueId;
}

