package com.tool.web.controller.api;

import com.tool.common.annotation.Anonymous;
import com.tool.common.core.controller.BaseController;
import com.tool.system.service.ToolAdvertisementConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static com.tool.common.core.domain.AjaxResult.success;
import static com.tool.common.utils.PageUtils.startPage;

/*
 * @Discription: 广告配置
 * @Author: bx.zhao
 * @Date: 2026/6/22 10:09
 */
@Anonymous
@RestController
@RequestMapping("/api/advertisementConfig")
public class AdvertisementConfigController extends BaseController {

    @Autowired
    private ToolAdvertisementConfigService toolAdvertisementConfigService;

    @GetMapping("/getIsShow")
    public ResponseEntity<Map<String, Object>> getAdConfig(Integer type) {
        Map<String, Object> map = toolAdvertisementConfigService.getToolAdvertisementConfigByType(type);
        return ResponseEntity.ok(map);
    }

}