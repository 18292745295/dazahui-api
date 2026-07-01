package com.tool.system.service;

import java.util.List;
import com.tool.system.domain.ToolFeedback;

/**
 * 意见Service接口
 * 
 * @author ruoyi
 * @date 2026-06-09
 */
public interface IToolFeedbackService 
{
    /**
     * 查询意见
     * 
     * @param id 意见主键
     * @return 意见
     */
    public ToolFeedback selectToolFeedbackById(Long id);

    /**
     * 查询意见列表
     * 
     * @param toolFeedback 意见
     * @return 意见集合
     */
    public List<ToolFeedback> selectToolFeedbackList(ToolFeedback toolFeedback);

    /**
     * 新增意见
     * 
     * @param toolFeedback 意见
     * @return 结果
     */
    public int insertToolFeedback(ToolFeedback toolFeedback);

    /**
     * 修改意见
     * 
     * @param toolFeedback 意见
     * @return 结果
     */
    public int updateToolFeedback(ToolFeedback toolFeedback);

    /**
     * 批量删除意见
     * 
     * @param ids 需要删除的意见主键集合
     * @return 结果
     */
    public int deleteToolFeedbackByIds(Long[] ids);

    /**
     * 删除意见信息
     * 
     * @param id 意见主键
     * @return 结果
     */
    public int deleteToolFeedbackById(Long id);
}
