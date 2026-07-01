package com.tool.web.controller.api;

import com.tool.common.core.controller.BaseController;
import com.tool.common.core.domain.AjaxResult;
import com.tool.system.domain.vo.ConsumeTimeVo;
import com.tool.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/*
 * @Discription: 用户
 * @Author: bx.zhao
 * @Date: 2026/6/22 10:09
 */
@RestController
@RequestMapping("/api/user")
public class UserController extends BaseController {

    @Autowired
    private ISysUserService userService;;

    @GetMapping("/getUserInfo")
    public AjaxResult getUserInfo()
    {
        return success(userService.getUserInfo());
    }

    /*
     * @Discription: 是否邀请
     * @Author: bx.zhao
     * @Date: 2026/6/21 15:58
     * @param inviteUid
     * @param newUid
     * @Return com.tool.common.core.domain.AjaxResult
     */
    @GetMapping("/checkInvite")
    public AjaxResult checkInvite(Long inviteUid, Long newUid)
    {
        return userService.checkInvite(inviteUid, newUid);
    }

    /**
     * 消耗次数接口：高阶去水印使用
     */
    @PostMapping("/consumeTime")
    public AjaxResult consumeTime(@RequestBody ConsumeTimeVo consumeTimeVo) {
        // 1. 校验业务类型只允许高阶去水印
        if (!"highWaterMark".equals(consumeTimeVo.getType())) {
            return AjaxResult.error("仅支持高阶去水印消耗");
        }
        // 2. 调用service扣减次数（内部包含幂等、库存判断、扣减、日志）
        return AjaxResult.success(userService.consumeQuota(consumeTimeVo));
    }
}


