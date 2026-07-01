package com.tool.system.service;

import java.util.List;
import com.tool.system.domain.ToolInviteRecord;

/**
 * 【请填写功能名称】Service接口
 * 
 * @author ruoyi
 * @date 2026-06-18
 */
public interface IToolInviteRecordService 
{
    /**
     * 查询【请填写功能名称】
     * 
     * @param id 【请填写功能名称】主键
     * @return 【请填写功能名称】
     */
    public ToolInviteRecord selectToolInviteRecordById(Long id);

    /**
     * 查询【请填写功能名称】列表
     * 
     * @param toolInviteRecord 【请填写功能名称】
     * @return 【请填写功能名称】集合
     */
    public List<ToolInviteRecord> selectToolInviteRecordList(ToolInviteRecord toolInviteRecord);

    /**
     * 新增【请填写功能名称】
     * 
     * @param toolInviteRecord 【请填写功能名称】
     * @return 结果
     */
    public int insertToolInviteRecord(ToolInviteRecord toolInviteRecord);

    /**
     * 修改【请填写功能名称】
     * 
     * @param toolInviteRecord 【请填写功能名称】
     * @return 结果
     */
    public int updateToolInviteRecord(ToolInviteRecord toolInviteRecord);

    /**
     * 批量删除【请填写功能名称】
     * 
     * @param ids 需要删除的【请填写功能名称】主键集合
     * @return 结果
     */
    public int deleteToolInviteRecordByIds(Long[] ids);

    /**
     * 删除【请填写功能名称】信息
     * 
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    public int deleteToolInviteRecordById(Long id);
}
