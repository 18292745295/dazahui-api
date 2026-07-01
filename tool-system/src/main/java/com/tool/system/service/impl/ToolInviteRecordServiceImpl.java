package com.tool.system.service.impl;

import java.util.List;
import com.tool.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.tool.system.mapper.ToolInviteRecordMapper;
import com.tool.system.domain.ToolInviteRecord;
import com.tool.system.service.IToolInviteRecordService;

/**
 * 【请填写功能名称】Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-06-18
 */
@Service
public class ToolInviteRecordServiceImpl implements IToolInviteRecordService 
{
    @Autowired
    private ToolInviteRecordMapper toolInviteRecordMapper;

    /**
     * 查询【请填写功能名称】
     * 
     * @param id 【请填写功能名称】主键
     * @return 【请填写功能名称】
     */
    @Override
    public ToolInviteRecord selectToolInviteRecordById(Long id)
    {
        return toolInviteRecordMapper.selectToolInviteRecordById(id);
    }

    /**
     * 查询【请填写功能名称】列表
     * 
     * @param toolInviteRecord 【请填写功能名称】
     * @return 【请填写功能名称】
     */
    @Override
    public List<ToolInviteRecord> selectToolInviteRecordList(ToolInviteRecord toolInviteRecord)
    {
        return toolInviteRecordMapper.selectToolInviteRecordList(toolInviteRecord);
    }

    /**
     * 新增【请填写功能名称】
     * 
     * @param toolInviteRecord 【请填写功能名称】
     * @return 结果
     */
    @Override
    public int insertToolInviteRecord(ToolInviteRecord toolInviteRecord)
    {
        toolInviteRecord.setCreateTime(DateUtils.getNowDate());
        return toolInviteRecordMapper.insertToolInviteRecord(toolInviteRecord);
    }

    /**
     * 修改【请填写功能名称】
     * 
     * @param toolInviteRecord 【请填写功能名称】
     * @return 结果
     */
    @Override
    public int updateToolInviteRecord(ToolInviteRecord toolInviteRecord)
    {
        return toolInviteRecordMapper.updateToolInviteRecord(toolInviteRecord);
    }

    /**
     * 批量删除【请填写功能名称】
     * 
     * @param ids 需要删除的【请填写功能名称】主键
     * @return 结果
     */
    @Override
    public int deleteToolInviteRecordByIds(Long[] ids)
    {
        return toolInviteRecordMapper.deleteToolInviteRecordByIds(ids);
    }

    /**
     * 删除【请填写功能名称】信息
     * 
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    @Override
    public int deleteToolInviteRecordById(Long id)
    {
        return toolInviteRecordMapper.deleteToolInviteRecordById(id);
    }
}
