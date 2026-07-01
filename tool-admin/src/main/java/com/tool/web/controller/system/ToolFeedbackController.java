package com.tool.web.controller.system;

import com.tool.common.annotation.Log;
import com.tool.common.core.controller.BaseController;
import com.tool.common.core.domain.AjaxResult;
import com.tool.common.core.page.TableDataInfo;
import com.tool.common.enums.BusinessType;
import com.tool.common.utils.poi.ExcelUtil;
import com.tool.system.domain.ToolFeedback;
import com.tool.system.service.IToolFeedbackService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 意见Controller
 * 
 * @author ruoyi
 * @date 2026-06-09
 */
@RestController
@RequestMapping("/system/feedback")
public class ToolFeedbackController extends BaseController
{
    @Autowired
    private IToolFeedbackService toolFeedbackService;

    /**
     * 查询意见列表
     */
//    @PreAuthorize("@ss.hasPermi('system:feedback:list')")
    @GetMapping("/list")
    public TableDataInfo list(ToolFeedback toolFeedback)
    {
        startPage();
        List<ToolFeedback> list = toolFeedbackService.selectToolFeedbackList(toolFeedback);
        return getDataTable(list);
    }

    /**
     * 导出意见列表
     */
//    @PreAuthorize("@ss.hasPermi('system:feedback:export')")
    @Log(title = "意见", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ToolFeedback toolFeedback)
    {
        List<ToolFeedback> list = toolFeedbackService.selectToolFeedbackList(toolFeedback);
        ExcelUtil<ToolFeedback> util = new ExcelUtil<ToolFeedback>(ToolFeedback.class);
        util.exportExcel(response, list, "意见数据");
    }

    /**
     * 获取意见详细信息
     */
//    @PreAuthorize("@ss.hasPermi('system:feedback:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(toolFeedbackService.selectToolFeedbackById(id));
    }

    /**
     * 新增意见
     */
//    @PreAuthorize("@ss.hasPermi('system:feedback:add')")
    @Log(title = "意见", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ToolFeedback toolFeedback)
    {
        return toAjax(toolFeedbackService.insertToolFeedback(toolFeedback));
    }

    /**
     * 修改意见
     */
//    @PreAuthorize("@ss.hasPermi('system:feedback:edit')")
    @Log(title = "意见", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ToolFeedback toolFeedback)
    {
        return toAjax(toolFeedbackService.updateToolFeedback(toolFeedback));
    }

    /**
     * 删除意见
     */
//    @PreAuthorize("@ss.hasPermi('system:feedback:remove')")
    @Log(title = "意见", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(toolFeedbackService.deleteToolFeedbackByIds(ids));
    }
}
