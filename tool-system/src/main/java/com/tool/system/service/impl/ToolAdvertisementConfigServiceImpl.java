package com.tool.system.service.impl;

import com.tool.system.domain.ToolAdvertisementConfig;
import com.tool.system.mapper.ToolAdvertisementConfigMapper;
import com.tool.system.service.ToolAdvertisementConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ToolAdvertisementConfigServiceImpl implements ToolAdvertisementConfigService {


    @Autowired
    private ToolAdvertisementConfigMapper toolAdvertisementConfigMapper;

    @Override
    public Map<String, Object> getToolAdvertisementConfigByType(Integer type) {

        Map<String, Object> map = new HashMap<>();

        // ================== 你后台控制这里 ==================
//        boolean showAd = false;    // 上线广告改成 true
//        String bannerId = "adunit-你的广告ID"; // 广告ID

        ToolAdvertisementConfig toolAdvertisementConfig = toolAdvertisementConfigMapper.getToolAdvertisementConfigByType(type);
        if (toolAdvertisementConfig != null) {
            Integer isShow = toolAdvertisementConfig.getIsShow();
            String bannerId = toolAdvertisementConfig.getBannerId();
            map.put("showAd", isShow == 1 ? true : false);
            map.put("bannerId", bannerId);
        } else {
            map.put("showAd", false);
            map.put("bannerId", null);
        }

        return map;
    }

    /**
     * 查询微信广告类型配置
     *
     * @param id 微信广告类型配置主键
     * @return 微信广告类型配置
     */
    @Override
    public ToolAdvertisementConfig selectToolAdvertisementConfigById(Long id)
    {
        return toolAdvertisementConfigMapper.selectToolAdvertisementConfigById(id);
    }

    /**
     * 查询微信广告类型配置列表
     *
     * @param toolAdvertisementConfig 微信广告类型配置
     * @return 微信广告类型配置
     */
    @Override
    public List<ToolAdvertisementConfig> selectToolAdvertisementConfigList(ToolAdvertisementConfig toolAdvertisementConfig)
    {
        List<ToolAdvertisementConfig> toolAdvertisementConfigs = toolAdvertisementConfigMapper.selectToolAdvertisementConfigList(toolAdvertisementConfig);
        toolAdvertisementConfigs.stream().peek(obj -> {
            obj.setTypeName(obj.getType() == 1 ? "banner广告" : "未知");
            obj.setIsShowName(obj.getIsShow() == 1 ? "是" : "否");
        }).collect(Collectors.toList()); // 或者终止操作
        return toolAdvertisementConfigs;
    }

    /**
     * 新增微信广告类型配置
     *
     * @param toolAdvertisementConfig 微信广告类型配置
     * @return 结果
     */
    @Override
    public int insertToolAdvertisementConfig(ToolAdvertisementConfig toolAdvertisementConfig)
    {
        return toolAdvertisementConfigMapper.insertToolAdvertisementConfig(toolAdvertisementConfig);
    }

    /**
     * 修改微信广告类型配置
     *
     * @param toolAdvertisementConfig 微信广告类型配置
     * @return 结果
     */
    @Override
    public int updateToolAdvertisementConfig(ToolAdvertisementConfig toolAdvertisementConfig)
    {
        return toolAdvertisementConfigMapper.updateToolAdvertisementConfig(toolAdvertisementConfig);
    }

    /**
     * 批量删除微信广告类型配置
     *
     * @param ids 需要删除的微信广告类型配置主键
     * @return 结果
     */
    @Override
    public int deleteToolAdvertisementConfigByIds(Long[] ids)
    {
        return toolAdvertisementConfigMapper.deleteToolAdvertisementConfigByIds(ids);
    }

    /**
     * 删除微信广告类型配置信息
     *
     * @param id 微信广告类型配置主键
     * @return 结果
     */
    @Override
    public int deleteToolAdvertisementConfigById(Long id)
    {
        return toolAdvertisementConfigMapper.deleteToolAdvertisementConfigById(id);
    }
}


