package com.tool.common.enums;

import lombok.Getter;

@Getter
public enum VipLevelEnum {
    NO_VIP(0, "未开通会员"),
    DAY_TRIAL(1, "单日体验会员"),
    MONTH_CARD(2, "月度尊享会员"),
    YEAR_CARD(3, "年度至尊会员");

    private final Integer level;
    private final String desc;

    // 构造方法补全desc赋值
    VipLevelEnum(Integer level, String desc) {
        this.level = level;
        this.desc = desc;
    }

    // 根据等级匹配文案
    public static String getDescByLevel(Integer level) {
        if (level == null) {
            return "";
        }
        for (VipLevelEnum item : values()) {
            if (item.getLevel().equals(level)) {
                return item.getDesc();
            }
        }
        return "";
    }
}