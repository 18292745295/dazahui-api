package com.tool.web.controller.api;

import com.tool.common.annotation.Log;
import com.tool.common.core.controller.BaseController;
import com.tool.common.core.domain.AjaxResult;
import com.tool.common.enums.BusinessType;
import com.tool.system.domain.ToolFeedback;
import com.tool.system.service.IToolFeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 意见Controller
 * 
 * @author ruoyi
 * @date 2026-06-09
 */
@RestController
@RequestMapping("/api/feedback")
public class FeedbackController extends BaseController
{
    @Autowired
    private IToolFeedbackService toolFeedbackService;

    /**
     * 新增意见
     */
//    @PreAuthorize("@ss.hasPermi('system:feedback:add')")
    @Log(title = "意见", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public AjaxResult add(@RequestBody ToolFeedback toolFeedback)
    {
        return toAjax(toolFeedbackService.insertToolFeedback(toolFeedback));
    }
}
