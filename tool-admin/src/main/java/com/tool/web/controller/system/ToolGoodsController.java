package com.tool.web.controller.system;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.tool.common.annotation.Log;
import com.tool.common.core.controller.BaseController;
import com.tool.common.core.domain.AjaxResult;
import com.tool.common.enums.BusinessType;
import com.tool.system.domain.ToolGoods;
import com.tool.system.service.IToolGoodsService;
import com.tool.common.utils.poi.ExcelUtil;
import com.tool.common.core.page.TableDataInfo;

/**
 * 商品Controller
 * 
 * @author ruoyi
 * @date 2026-06-18
 */
@RestController
@RequestMapping("/system/goods")
public class ToolGoodsController extends BaseController
{
    @Autowired
    private IToolGoodsService toolGoodsService;

    /**
     * 查询商品列表
     */
//    @PreAuthorize("@ss.hasPermi('system:goods:list')")
    @GetMapping("/list")
    public TableDataInfo list(ToolGoods toolGoods)
    {
        startPage();
        List<ToolGoods> list = toolGoodsService.selectToolGoodsList(toolGoods);
        return getDataTable(list);
    }

    /**
     * 导出商品列表
     */
//    @PreAuthorize("@ss.hasPermi('system:goods:export')")
    @Log(title = "商品", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ToolGoods toolGoods)
    {
        List<ToolGoods> list = toolGoodsService.selectToolGoodsList(toolGoods);
        ExcelUtil<ToolGoods> util = new ExcelUtil<ToolGoods>(ToolGoods.class);
        util.exportExcel(response, list, "商品数据");
    }

    /**
     * 获取商品详细信息
     */
//    @PreAuthorize("@ss.hasPermi('system:goods:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(toolGoodsService.selectToolGoodsById(id));
    }

    /**
     * 新增商品
     */
//    @PreAuthorize("@ss.hasPermi('system:goods:add')")
    @Log(title = "商品", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ToolGoods toolGoods)
    {
        return toAjax(toolGoodsService.insertToolGoods(toolGoods));
    }

    /**
     * 修改商品
     */
//    @PreAuthorize("@ss.hasPermi('system:goods:edit')")
    @Log(title = "商品", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ToolGoods toolGoods)
    {
        return toAjax(toolGoodsService.updateToolGoods(toolGoods));
    }

    /**
     * 删除商品
     */
//    @PreAuthorize("@ss.hasPermi('system:goods:remove')")
    @Log(title = "商品", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(toolGoodsService.deleteToolGoodsByIds(ids));
    }
}
