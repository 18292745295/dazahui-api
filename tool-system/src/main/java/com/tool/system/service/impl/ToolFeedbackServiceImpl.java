package com.tool.system.service.impl;

import java.util.List;

import com.tool.common.core.domain.model.LoginUser;
import com.tool.common.utils.DateUtils;
import com.tool.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.tool.system.mapper.ToolFeedbackMapper;
import com.tool.system.domain.ToolFeedback;
import com.tool.system.service.IToolFeedbackService;

/**
 * 意见Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-06-09
 */
@Service
public class ToolFeedbackServiceImpl implements IToolFeedbackService 
{
    @Autowired
    private ToolFeedbackMapper toolFeedbackMapper;

    /**
     * 查询意见
     * 
     * @param id 意见主键
     * @return 意见
     */
    @Override
    public ToolFeedback selectToolFeedbackById(Long id)
    {
        return toolFeedbackMapper.selectToolFeedbackById(id);
    }

    /**
     * 查询意见列表
     * 
     * @param toolFeedback 意见
     * @return 意见
     */
    @Override
    public List<ToolFeedback> selectToolFeedbackList(ToolFeedback toolFeedback)
    {
        return toolFeedbackMapper.selectToolFeedbackList(toolFeedback);
    }

    /**
     * 新增意见
     * 
     * @param toolFeedback 意见
     * @return 结果
     */
    @Override
    public int insertToolFeedback(ToolFeedback toolFeedback)
    {
        // 从登录信息里拿 userId（最标准，绝对不会空）
        LoginUser loginUser = SecurityUtils.getLoginUser();
        toolFeedback.setUserId(loginUser.getUser().getUserId());
        toolFeedback.setCreateTime(DateUtils.getNowDate());
        return toolFeedbackMapper.insertToolFeedback(toolFeedback);
    }

    /**
     * 修改意见
     * 
     * @param toolFeedback 意见
     * @return 结果
     */
    @Override
    public int updateToolFeedback(ToolFeedback toolFeedback)
    {
        return toolFeedbackMapper.updateToolFeedback(toolFeedback);
    }

    /**
     * 批量删除意见
     * 
     * @param ids 需要删除的意见主键
     * @return 结果
     */
    @Override
    public int deleteToolFeedbackByIds(Long[] ids)
    {
        return toolFeedbackMapper.deleteToolFeedbackByIds(ids);
    }

    /**
     * 删除意见信息
     * 
     * @param id 意见主键
     * @return 结果
     */
    @Override
    public int deleteToolFeedbackById(Long id)
    {
        return toolFeedbackMapper.deleteToolFeedbackById(id);
    }
}
