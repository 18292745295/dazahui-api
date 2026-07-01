package com.tool.web.controller.system;

import java.util.*;

import com.alibaba.fastjson.JSONObject;
import com.tool.common.utils.ip.AddressUtils;
import com.tool.common.utils.ip.IpUtils;
import com.tool.system.service.ISysUserService;
import com.tool.system.utils.VipUtil;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.tool.common.constant.Constants;
import com.tool.common.core.domain.AjaxResult;
import com.tool.common.core.domain.entity.SysMenu;
import com.tool.common.core.domain.entity.SysUser;
import com.tool.common.core.domain.model.LoginBody;
import com.tool.common.core.domain.model.LoginUser;
import com.tool.common.core.text.Convert;
import com.tool.common.utils.DateUtils;
import com.tool.common.utils.SecurityUtils;
import com.tool.common.utils.StringUtils;
import com.tool.framework.web.service.SysLoginService;
import com.tool.framework.web.service.SysPermissionService;
import com.tool.framework.web.service.TokenService;
import com.tool.system.service.ISysConfigService;
import com.tool.system.service.ISysMenuService;
import org.springframework.web.client.RestTemplate;

/**
 * 登录验证
 * 
 * @author ruoyi
 */
@RestController
public class SysLoginController
{
    @Autowired
    private SysLoginService loginService;

    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private ISysConfigService configService;

    /**
     * 登录方法
     * 
     * @param loginBody 登录信息
     * @return 结果
     */
    @PostMapping("/login")
    public AjaxResult login(@RequestBody LoginBody loginBody)
    {
        AjaxResult ajax = AjaxResult.success();
        // 生成令牌
        String token = loginService.login(loginBody.getUsername(), loginBody.getPassword(), loginBody.getCode(),
                loginBody.getUuid());
        ajax.put(Constants.TOKEN, token);
        return ajax;
    }

    /**
     * 获取用户信息
     * 
     * @return 用户信息
     */
    @GetMapping("getInfo")
    public AjaxResult getInfo()
    {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(user);
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(user);
        if (!loginUser.getPermissions().equals(permissions))
        {
            loginUser.setPermissions(permissions);
            tokenService.refreshToken(loginUser);
        }
        AjaxResult ajax = AjaxResult.success();
        ajax.put("user", user);
        ajax.put("roles", roles);
        ajax.put("permissions", permissions);
        ajax.put("pwdChrtype", getSysAccountChrtype());
        ajax.put("isDefaultModifyPwd", initPasswordIsModify(user.getPwdUpdateDate()));
        ajax.put("isPasswordExpired", passwordIsExpiration(user.getPwdUpdateDate()));
        return ajax;
    }

    /**
     * 获取路由信息
     * 
     * @return 路由信息
     */
    @GetMapping("getRouters")
    public AjaxResult getRouters()
    {
        Long userId = SecurityUtils.getUserId();
        List<SysMenu> menus = menuService.selectMenuTreeByUserId(userId);
        return AjaxResult.success(menuService.buildMenus(menus));
    }

    // 获取用户密码自定义配置规则
    public String getSysAccountChrtype()
    {
        return Convert.toStr(configService.selectConfigByKey("sys.account.chrtype"), "0");
    }

    // 检查初始密码是否提醒修改
    public boolean initPasswordIsModify(Date pwdUpdateDate)
    {
        Integer initPasswordModify = Convert.toInt(configService.selectConfigByKey("sys.account.initPasswordModify"));
        return initPasswordModify != null && initPasswordModify == 1 && pwdUpdateDate == null;
    }

    // 检查密码是否过期
    public boolean passwordIsExpiration(Date pwdUpdateDate)
    {
        Integer passwordValidateDays = Convert.toInt(configService.selectConfigByKey("sys.account.passwordValidateDays"));
        if (passwordValidateDays != null && passwordValidateDays > 0)
        {
            if (StringUtils.isNull(pwdUpdateDate))
            {
                // 如果从未修改过初始密码，直接提醒过期
                return true;
            }
            Date nowDate = DateUtils.getNowDate();
            return DateUtils.differentDaysByMillisecond(nowDate, pwdUpdateDate) > passwordValidateDays;
        }
        return false;
    }

    @Value("${wx.miniapp.appId}")
    private String appId;
    @Value("${wx.miniapp.appSecret}")
    private String appSecret;
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private ISysUserService userService;
//    @Autowired
//    private TokenService tokenService;

    /**
     * 小程序微信登录接口 /wx/login
     */
    @PostMapping("/wx/login")
    public AjaxResult wxLogin(@RequestBody Map<String,String> params){
        String code = params.get("code");
        //1、调用微信code2Session拿openid
        String url = String.format("https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",appId,appSecret,code);
        String res = restTemplate.getForObject(url,String.class);
        JSONObject obj = JSONObject.parseObject(res);
        String openId = obj.getString("openid");
        String unionId = obj.getString("unionid");
        String session_key = obj.getString("session_key");

        if (StringUtils.isEmpty(openId)) {
            return AjaxResult.error("openid为空，请校验appid和appsecret有否有效");
        }

        String ip = IpUtils.getIpAddr();

        //2、根据openId查询用户
        SysUser user = userService.selectUserByOpenId(openId);
        //3、不存在自动创建用户（默认普通用户，部门自选）
        if(user == null){
            user = new SysUser();
            //随机用户名，防止重复
            String randName = RandomStringUtils.randomAlphanumeric(8);
            user.setUserName("微信用户" + randName);
            user.setOpenId(openId);
            user.setUnionId(unionId);
            user.setSessionKey(session_key);
            user.setDeptId(1L);//默认部门ID
            user.setStatus("0");
            user.setLoginIp(ip);
            user.setRemark(AddressUtils.getRealAddressByIP(ip));
            user.setNickName("微信用户" + randName);
            user.setAvatar("");
            user.setVipLevel(0L);
            user.setAdvancedNum(1);
            user.setInviteNum(0);
            user.setTodayInviteReward(0);
            userService.insertUser(user);
        } else {

            //判断会员是否过期
            boolean vipValid = VipUtil.isVipValid(user);
            if (!vipValid) {
                user.setVipLevel(0L);
                user.setVipStart("");
                user.setVipEnd("");
            }

            user.setSessionKey(session_key);
            user.setLoginIp(ip);
            user.setRemark(AddressUtils.getRealAddressByIP(ip));
            user.setLoginDate(new Date());
            userService.updateUser(user);
        }
        //4、生成若依原生token，沿用原有鉴权
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getUserId());
        loginUser.setUser(user);
        String token = tokenService.createToken(loginUser);
        HashMap<String, Object> resultMap = new HashMap<>();
        resultMap.put("token", token);
        resultMap.put("userId", user.getUserId());
        return AjaxResult.success(resultMap);
    }
}
