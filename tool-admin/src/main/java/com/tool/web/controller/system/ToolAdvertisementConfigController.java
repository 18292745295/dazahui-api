package com.tool.web.controller.system;

import com.tool.common.annotation.Anonymous;
import com.tool.common.annotation.Log;
import com.tool.common.core.controller.BaseController;
import com.tool.common.core.domain.AjaxResult;
import com.tool.common.core.page.TableDataInfo;
import com.tool.common.enums.BusinessType;
import com.tool.common.utils.poi.ExcelUtil;
import com.tool.system.domain.ToolAdvertisementConfig;
import com.tool.system.service.ToolAdvertisementConfigService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Anonymous
@RestController
@RequestMapping("/system/toolAdvertisementConfig")
public class ToolAdvertisementConfigController  extends BaseController {

    @Autowired
    private ToolAdvertisementConfigService toolAdvertisementConfigService;

    /**
     * 查询微信广告类型配置列表
     */
//    @PreAuthorize("@ss.hasPermi('system:config:list')")
    @GetMapping("/list")
    public TableDataInfo list(ToolAdvertisementConfig toolAdvertisementConfig)
    {
        startPage();
        List<ToolAdvertisementConfig> list = toolAdvertisementConfigService.selectToolAdvertisementConfigList(toolAdvertisementConfig);
        return getDataTable(list);
    }

    /**
     * 导出微信广告类型配置列表
     */
//    @PreAuthorize("@ss.hasPermi('system:config:export')")
    @Log(title = "微信广告类型配置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ToolAdvertisementConfig toolAdvertisementConfig)
    {
        List<ToolAdvertisementConfig> list = toolAdvertisementConfigService.selectToolAdvertisementConfigList(toolAdvertisementConfig);
        ExcelUtil<ToolAdvertisementConfig> util = new ExcelUtil<ToolAdvertisementConfig>(ToolAdvertisementConfig.class);
        util.exportExcel(response, list, "微信广告类型配置数据");
    }

    /**
     * 获取微信广告类型配置详细信息
     */
//    @PreAuthorize("@ss.hasPermi('system:config:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(toolAdvertisementConfigService.selectToolAdvertisementConfigById(id));
    }

    /**
     * 新增微信广告类型配置
     */
//    @PreAuthorize("@ss.hasPermi('system:config:add')")
    @Log(title = "微信广告类型配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ToolAdvertisementConfig toolAdvertisementConfig)
    {
        return toAjax(toolAdvertisementConfigService.insertToolAdvertisementConfig(toolAdvertisementConfig));
    }

    /**
     * 修改微信广告类型配置
     */
//    @PreAuthorize("@ss.hasPermi('system:config:edit')")
    @Log(title = "微信广告类型配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ToolAdvertisementConfig toolAdvertisementConfig)
    {
        return toAjax(toolAdvertisementConfigService.updateToolAdvertisementConfig(toolAdvertisementConfig));
    }

    /**
     * 删除微信广告类型配置
     */
//    @PreAuthorize("@ss.hasPermi('system:config:remove')")
    @Log(title = "微信广告类型配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(toolAdvertisementConfigService.deleteToolAdvertisementConfigByIds(ids));
    }
}