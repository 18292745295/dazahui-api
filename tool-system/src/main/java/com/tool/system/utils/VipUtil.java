package com.tool.system.utils;

import com.tool.common.core.domain.entity.SysUser;
import com.tool.common.utils.StringUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class VipUtil {
    /**
     * 判断 VIP 是否有效
     */
    public static boolean isVipValid(SysUser user) {
        if (user == null || user.getVipLevel() == null || user.getVipLevel() == 0) {
            return false;
        }
        String vipEnd = user.getVipEnd();
        if (StringUtils.isEmpty(vipEnd)) {
            return false;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date endDate = sdf.parse(vipEnd);
            return endDate.after(new Date());
        } catch (ParseException e) {
            return false;
        }
    }
}