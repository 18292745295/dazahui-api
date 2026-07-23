package com.tool.web.controller.system;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.tool.system.domain.vo.UserUsageVo;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.tool.common.annotation.Log;
import com.tool.common.core.controller.BaseController;
import com.tool.common.core.domain.AjaxResult;
import com.tool.common.enums.BusinessType;
import com.tool.system.domain.ToolUserOperation;
import com.tool.system.service.IToolUserOperationService;
import com.tool.common.utils.poi.ExcelUtil;
import com.tool.common.core.page.TableDataInfo;

/**
 * 【请填写功能名称】Controller
 * 
 * @author ruoyi
 * @date 2026-06-14
 */
@RestController
@RequestMapping("/system/operation")
public class ToolUserOperationController extends BaseController
{
    @Autowired
    private IToolUserOperationService toolUserOperationService;

    /**
     * 查询【请填写功能名称】列表
     */
//    @PreAuthorize("@ss.hasPermi('system:operation:list')")
    @GetMapping("/list")
    public TableDataInfo list(ToolUserOperation toolUserOperation)
    {
        startPage();
        List<ToolUserOperation> list = toolUserOperationService.selectToolUserOperationList(toolUserOperation);
        return getDataTable(list);
    }

    /**
     * 导出【请填写功能名称】列表
     */
//    @PreAuthorize("@ss.hasPermi('system:operation:export')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ToolUserOperation toolUserOperation)
    {
        List<ToolUserOperation> list = toolUserOperationService.selectToolUserOperationList(toolUserOperation);
        ExcelUtil<ToolUserOperation> util = new ExcelUtil<ToolUserOperation>(ToolUserOperation.class);
        util.exportExcel(response, list, "【请填写功能名称】数据");
    }

    /**
     * 获取【请填写功能名称】详细信息
     */
//    @PreAuthorize("@ss.hasPermi('system:operation:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(toolUserOperationService.selectToolUserOperationById(id));
    }

    /**
     * 新增【请填写功能名称】
     */
//    @PreAuthorize("@ss.hasPermi('system:operation:add')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ToolUserOperation toolUserOperation)
    {
        return toAjax(toolUserOperationService.insertToolUserOperation(toolUserOperation));
    }

    /**
     * 修改【请填写功能名称】
     */
//    @PreAuthorize("@ss.hasPermi('system:operation:edit')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ToolUserOperation toolUserOperation)
    {
        return toAjax(toolUserOperationService.updateToolUserOperation(toolUserOperation));
    }

    /**
     * 删除【请填写功能名称】
     */
//    @PreAuthorize("@ss.hasPermi('system:operation:remove')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(toolUserOperationService.deleteToolUserOperationByIds(ids));
    }

    /**
     * 获取用户使用次数统计列表（分页）
     * @return 分页结果
     */
    @GetMapping("/getList")
    public AjaxResult getUsageStatList(UserUsageVo userUsageVo) {

        Integer pageNum = userUsageVo.getPageNum() == null ? 1 : userUsageVo.getPageNum();
        Integer pageSize = userUsageVo.getPageSize() == null ? 10 : userUsageVo.getPageSize();

        int offset = (pageNum - 1) * pageSize;

        Long userId = userUsageVo.getUserId();
        String startDate = userUsageVo.getStartDate();
        String endDate = userUsageVo.getEndDate();

        // 查询分页数据（返回 VO）
        List<ToolUserOperation> rows = toolUserOperationService.selectUserUsageStatList(userId, startDate, endDate, offset, pageSize);
        Long total = toolUserOperationService.countUserUsageStat(userId, startDate, endDate);

        Map<String, Object> map = new HashMap<>();
        map.put("rows", rows);
        map.put("total", total);

        return AjaxResult.success(map);
    }
}
