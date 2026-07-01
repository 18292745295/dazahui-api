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
import com.tool.system.domain.ToolPayOrder;
import com.tool.system.service.IToolPayOrderService;
import com.tool.common.utils.poi.ExcelUtil;
import com.tool.common.core.page.TableDataInfo;

/**
 * 订单Controller
 * 
 * @author ruoyi
 * @date 2026-06-18
 */
@RestController
@RequestMapping("/system/order")
public class ToolPayOrderController extends BaseController
{
    @Autowired
    private IToolPayOrderService toolPayOrderService;

    /**
     * 查询订单列表
     */
//    @PreAuthorize("@ss.hasPermi('system:order:list')")
    @GetMapping("/list")
    public TableDataInfo list(ToolPayOrder toolPayOrder)
    {
        startPage();
        List<ToolPayOrder> list = toolPayOrderService.selectToolPayOrderList(toolPayOrder);
        return getDataTable(list);
    }

    /**
     * 导出订单列表
     */
//    @PreAuthorize("@ss.hasPermi('system:order:export')")
    @Log(title = "订单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ToolPayOrder toolPayOrder)
    {
        List<ToolPayOrder> list = toolPayOrderService.selectToolPayOrderList(toolPayOrder);
        ExcelUtil<ToolPayOrder> util = new ExcelUtil<ToolPayOrder>(ToolPayOrder.class);
        util.exportExcel(response, list, "订单数据");
    }

    /**
     * 获取订单详细信息
     */
//    @PreAuthorize("@ss.hasPermi('system:order:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(toolPayOrderService.selectToolPayOrderById(id));
    }

    /**
     * 新增订单
     */
//    @PreAuthorize("@ss.hasPermi('system:order:add')")
    @Log(title = "订单", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ToolPayOrder toolPayOrder)
    {
        return toAjax(toolPayOrderService.insertToolPayOrder(toolPayOrder));
    }

    /**
     * 修改订单
     */
//    @PreAuthorize("@ss.hasPermi('system:order:edit')")
    @Log(title = "订单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ToolPayOrder toolPayOrder)
    {
        return toAjax(toolPayOrderService.updateToolPayOrder(toolPayOrder));
    }

    /**
     * 删除订单
     */
//    @PreAuthorize("@ss.hasPermi('system:order:remove')")
    @Log(title = "订单", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(toolPayOrderService.deleteToolPayOrderByIds(ids));
    }
}
