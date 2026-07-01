package com.tool.web.controller.api;

import com.tool.system.mapper.SysUserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class ScheduledTask {

    private static final Logger logger = LoggerFactory.getLogger(ScheduledTask.class);

    @Autowired
    private SysUserMapper userMapper;  // 替换为您的 Mapper

    /**
     * 每天凌晨 00:00:00 执行一次
     * cron 表达式：秒 分 时 日 月 周
     */
    @Scheduled(cron = "1 0 0 * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void resetTodayInviteReward() {
        logger.info("开始执行每日重置 today_invite_reward 任务，时间：{}", LocalDateTime.now());
        try {
            // 执行更新：将所有用户的 today_invite_reward 设为 0
            int updatedRows = userMapper.resetTodayInviteReward();
            logger.info("重置成功，共更新 {} 条记录", updatedRows);
        } catch (Exception e) {
            logger.error("重置 today_invite_reward 失败", e);
        }
    }
}


