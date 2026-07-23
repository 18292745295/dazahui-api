package com.tool.system.domain.vo;

import lombok.Data;
@Data
public class UserUsageVo {
    private Long userId;
    private String startDate;
    private String endDate;
    private Integer pageNum;
    private Integer pageSize;
}
