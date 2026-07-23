package com.tool.system.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import com.tool.common.core.domain.entity.SysUser;
import com.tool.common.utils.DateUtils;
import com.tool.common.utils.StringUtils;
import com.tool.system.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.tool.system.mapper.ToolUserOperationMapper;
import com.tool.system.domain.ToolUserOperation;
import com.tool.system.service.IToolUserOperationService;

/**
 * 【请填写功能名称】Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-06-14
 */
@Service
public class ToolUserOperationServiceImpl implements IToolUserOperationService 
{
    @Autowired
    private ToolUserOperationMapper toolUserOperationMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 查询【请填写功能名称】
     * 
     * @param id 【请填写功能名称】主键
     * @return 【请填写功能名称】
     */
    @Override
    public ToolUserOperation selectToolUserOperationById(Long id)
    {
        return toolUserOperationMapper.selectToolUserOperationById(id);
    }

    /**
     * 查询【请填写功能名称】列表
     * 
     * @param toolUserOperation 【请填写功能名称】
     * @return 【请填写功能名称】
     */
    @Override
    public List<ToolUserOperation> selectToolUserOperationList(ToolUserOperation toolUserOperation)
    {
        List<ToolUserOperation> toolUserOperations = toolUserOperationMapper.selectToolUserOperationList(toolUserOperation);
        toolUserOperations.stream().peek( tool -> {
            SysUser sysUser = sysUserMapper.selectUserById(tool.getUserId());
            tool.setUserName(sysUser == null ? null : sysUser.getUserName());
            String type = tool.getType();
            String typeName = "";
            if (StringUtils.equals(type, "1")) {
                typeName = "图片";
            }
            if (StringUtils.equals(type, "2")) {
                typeName = "视频";
            }
            tool.setTypeName(typeName);
        }).collect(Collectors.toList());
        return toolUserOperations;
    }

    /**
     * 新增【请填写功能名称】
     * 
     * @param toolUserOperation 【请填写功能名称】
     * @return 结果
     */
    @Override
    public int insertToolUserOperation(ToolUserOperation toolUserOperation)
    {
        toolUserOperation.setCreateTime(DateUtils.getNowDate());
        return toolUserOperationMapper.insertToolUserOperation(toolUserOperation);
    }

    /**
     * 修改【请填写功能名称】
     * 
     * @param toolUserOperation 【请填写功能名称】
     * @return 结果
     */
    @Override
    public int updateToolUserOperation(ToolUserOperation toolUserOperation)
    {
        return toolUserOperationMapper.updateToolUserOperation(toolUserOperation);
    }

    /**
     * 批量删除【请填写功能名称】
     * 
     * @param ids 需要删除的【请填写功能名称】主键
     * @return 结果
     */
    @Override
    public int deleteToolUserOperationByIds(Long[] ids)
    {
        return toolUserOperationMapper.deleteToolUserOperationByIds(ids);
    }

    /**
     * 删除【请填写功能名称】信息
     * 
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    @Override
    public int deleteToolUserOperationById(Long id)
    {
        return toolUserOperationMapper.deleteToolUserOperationById(id);
    }


    @Override
    public List<ToolUserOperation> selectUserUsageStatList(Long userId, String startDate, String endDate, int offset, Integer pageSize){
        return toolUserOperationMapper.selectUserUsageStatList(userId, startDate, endDate, offset, pageSize);
    }

    @Override
    public Long countUserUsageStat(Long userId, String startDate, String endDate) {
        return toolUserOperationMapper.countUserUsageStat(userId, startDate, endDate);
    }
}
