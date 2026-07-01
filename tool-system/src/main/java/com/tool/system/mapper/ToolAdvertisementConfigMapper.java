package com.tool.system.mapper;

import com.tool.system.domain.ToolAdvertisementConfig;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ToolAdvertisementConfigMapper {

    ToolAdvertisementConfig getToolAdvertisementConfigByType(@Param("type") Integer type);

    /**
     * 查询微信广告类型配置
     *
     * @param id 微信广告类型配置主键
     * @return 微信广告类型配置
     */
    public ToolAdvertisementConfig selectToolAdvertisementConfigById(Long id);

    /**
     * 查询微信广告类型配置列表
     *
     * @param toolAdvertisementConfig 微信广告类型配置
     * @return 微信广告类型配置集合
     */
    public List<ToolAdvertisementConfig> selectToolAdvertisementConfigList(ToolAdvertisementConfig toolAdvertisementConfig);

    /**
     * 新增微信广告类型配置
     *
     * @param toolAdvertisementConfig 微信广告类型配置
     * @return 结果
     */
    public int insertToolAdvertisementConfig(ToolAdvertisementConfig toolAdvertisementConfig);

    /**
     * 修改微信广告类型配置
     *
     * @param toolAdvertisementConfig 微信广告类型配置
     * @return 结果
     */
    public int updateToolAdvertisementConfig(ToolAdvertisementConfig toolAdvertisementConfig);

    /**
     * 删除微信广告类型配置
     *
     * @param id 微信广告类型配置主键
     * @return 结果
     */
    public int deleteToolAdvertisementConfigById(Long id);

    /**
     * 批量删除微信广告类型配置
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteToolAdvertisementConfigByIds(Long[] ids);
}


