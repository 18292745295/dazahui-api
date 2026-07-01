package com.tool.common.enums;

import lombok.Getter;

@Getter
public enum VipType {
    DAY(1, 1, "日卡"),
    MONTH(30, 2, "月卡"),
    YEAR(365, 3, "年卡");

    private final int days;
    private final int level;
    private final String desc;

    VipType(int days, int level, String desc) {
        this.days = days;
        this.level = level;
        this.desc = desc;
    }

    public static VipType fromDays(Long days) {
        if (days == null) return null;
        for (VipType type : values()) {
            if (type.days == days.intValue()) {
                return type;
            }
        }
        return null;
    }
}