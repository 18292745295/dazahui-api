package com.tool.system.service;

import java.util.List;
import com.tool.system.domain.ToolUserOperation;

/**
 * 【请填写功能名称】Service接口
 * 
 * @author ruoyi
 * @date 2026-06-14
 */
public interface IToolUserOperationService 
{
    /**
     * 查询【请填写功能名称】
     * 
     * @param id 【请填写功能名称】主键
     * @return 【请填写功能名称】
     */
    public ToolUserOperation selectToolUserOperationById(Long id);

    /**
     * 查询【请填写功能名称】列表
     * 
     * @param toolUserOperation 【请填写功能名称】
     * @return 【请填写功能名称】集合
     */
    public List<ToolUserOperation> selectToolUserOperationList(ToolUserOperation toolUserOperation);

    /**
     * 新增【请填写功能名称】
     * 
     * @param toolUserOperation 【请填写功能名称】
     * @return 结果
     */
    public int insertToolUserOperation(ToolUserOperation toolUserOperation);

    /**
     * 修改【请填写功能名称】
     * 
     * @param toolUserOperation 【请填写功能名称】
     * @return 结果
     */
    public int updateToolUserOperation(ToolUserOperation toolUserOperation);

    /**
     * 批量删除【请填写功能名称】
     * 
     * @param ids 需要删除的【请填写功能名称】主键集合
     * @return 结果
     */
    public int deleteToolUserOperationByIds(Long[] ids);

    /**
     * 删除【请填写功能名称】信息
     * 
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    public int deleteToolUserOperationById(Long id);

    List<ToolUserOperation> selectUserUsageStatList(Long userId, String startDate, String endDate, int offset, Integer pageSize);

    Long countUserUsageStat(Long userId, String startDate, String endDate);
}
