package com.tool.system.service.impl;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.tool.common.core.domain.AjaxResult;
import com.tool.common.core.domain.model.LoginUser;
import com.tool.common.core.redis.RedisCache;
import com.tool.system.domain.ToolInviteRecord;
import com.tool.system.domain.vo.ConsumeTimeVo;
import com.tool.system.mapper.*;
import com.tool.system.utils.VipUtil;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import com.tool.common.annotation.DataScope;
import com.tool.common.constant.UserConstants;
import com.tool.common.core.domain.entity.SysRole;
import com.tool.common.core.domain.entity.SysUser;
import com.tool.common.exception.ServiceException;
import com.tool.common.utils.SecurityUtils;
import com.tool.common.utils.StringUtils;
import com.tool.common.utils.bean.BeanValidators;
import com.tool.common.utils.spring.SpringUtils;
import com.tool.system.domain.SysPost;
import com.tool.system.domain.SysUserPost;
import com.tool.system.domain.SysUserRole;
import com.tool.system.service.ISysConfigService;
import com.tool.system.service.ISysDeptService;
import com.tool.system.service.ISysUserService;

/**
 * 用户 业务层处理
 * 
 * @author ruoyi
 */
@Service
public class SysUserServiceImpl implements ISysUserService
{
    private static final Logger log = LoggerFactory.getLogger(SysUserServiceImpl.class);

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysPostMapper postMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private SysUserPostMapper userPostMapper;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private ISysDeptService deptService;

    @Autowired
    protected Validator validator;

    @Autowired
    public RedisTemplate redisTemplate;
    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 根据条件分页查询用户列表
     * 
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<SysUser> selectUserList(SysUser user)
    {
        return userMapper.selectUserList(user);
    }

    /**
     * 根据条件分页查询已分配用户角色列表
     * 
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<SysUser> selectAllocatedList(SysUser user)
    {
        return userMapper.selectAllocatedList(user);
    }

    /**
     * 根据条件分页查询未分配用户角色列表
     * 
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<SysUser> selectUnallocatedList(SysUser user)
    {
        return userMapper.selectUnallocatedList(user);
    }

    /**
     * 通过用户名查询用户
     * 
     * @param userName 用户名
     * @return 用户对象信息
     */
    @Override
    public SysUser selectUserByUserName(String userName)
    {
        return userMapper.selectUserByUserName(userName);
    }

    /**
     * 通过用户ID查询用户
     * 
     * @param userId 用户ID
     * @return 用户对象信息
     */
    @Override
    public SysUser selectUserById(Long userId)
    {
        return userMapper.selectUserById(userId);
    }

    /**
     * 查询用户所属角色组
     * 
     * @param userName 用户名
     * @return 结果
     */
    @Override
    public String selectUserRoleGroup(String userName)
    {
        List<SysRole> list = roleMapper.selectRolesByUserName(userName);
        if (CollectionUtils.isEmpty(list))
        {
            return StringUtils.EMPTY;
        }
        return list.stream().map(SysRole::getRoleName).collect(Collectors.joining(","));
    }

    /**
     * 查询用户所属岗位组
     * 
     * @param userName 用户名
     * @return 结果
     */
    @Override
    public String selectUserPostGroup(String userName)
    {
        List<SysPost> list = postMapper.selectPostsByUserName(userName);
        if (CollectionUtils.isEmpty(list))
        {
            return StringUtils.EMPTY;
        }
        return list.stream().map(SysPost::getPostName).collect(Collectors.joining(","));
    }

    /**
     * 校验用户名称是否唯一
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean checkUserNameUnique(SysUser user)
    {
        Long userId = StringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        SysUser info = userMapper.checkUserNameUnique(user.getUserName());
        if (StringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验手机号码是否唯一
     *
     * @param user 用户信息
     * @return
     */
    @Override
    public boolean checkPhoneUnique(SysUser user)
    {
        Long userId = StringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        SysUser info = userMapper.checkPhoneUnique(user.getPhonenumber());
        if (StringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验email是否唯一
     *
     * @param user 用户信息
     * @return
     */
    @Override
    public boolean checkEmailUnique(SysUser user)
    {
        Long userId = StringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        SysUser info = userMapper.checkEmailUnique(user.getEmail());
        if (StringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验用户是否允许操作
     * 
     * @param user 用户信息
     */
    @Override
    public void checkUserAllowed(SysUser user)
    {
        if (StringUtils.isNotNull(user.getUserId()) && user.isAdmin())
        {
            throw new ServiceException("不允许操作超级管理员用户");
        }
    }

    /**
     * 校验用户是否有数据权限
     * 
     * @param userId 用户id
     */
    @Override
    public void checkUserDataScope(Long userId)
    {
        if (!SecurityUtils.isAdmin())
        {
            SysUser user = new SysUser();
            user.setUserId(userId);
            List<SysUser> users = SpringUtils.getAopProxy(this).selectUserList(user);
            if (StringUtils.isEmpty(users))
            {
                throw new ServiceException("没有权限访问用户数据！");
            }
        }
    }

    /**
     * 新增保存用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @Transactional
    public int insertUser(SysUser user)
    {
        // 新增用户信息
        int rows = userMapper.insertUser(user);
        // 新增用户岗位关联
        insertUserPost(user);
        // 新增用户与角色管理
        insertUserRole(user);
        return rows;
    }

    /**
     * 注册用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean registerUser(SysUser user)
    {
        return userMapper.insertUser(user) > 0;
    }

    /**
     * 修改保存用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @Transactional
    public int updateUser(SysUser user)
    {
        Long userId = user.getUserId();
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 新增用户与角色管理
        insertUserRole(user);
        // 删除用户与岗位关联
        userPostMapper.deleteUserPostByUserId(userId);
        // 新增用户与岗位管理
        insertUserPost(user);
        return userMapper.updateUser(user);
    }

    /**
     * 用户授权角色
     * 
     * @param userId 用户ID
     * @param roleIds 角色组
     */
    @Override
    @Transactional
    public void insertUserAuth(Long userId, Long[] roleIds)
    {
        userRoleMapper.deleteUserRoleByUserId(userId);
        insertUserRole(userId, roleIds);
    }

    /**
     * 修改用户状态
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int updateUserStatus(SysUser user)
    {
        return userMapper.updateUserStatus(user.getUserId(), user.getStatus());
    }

    /**
     * 修改用户基本信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int updateUserProfile(SysUser user)
    {
        return userMapper.updateUser(user);
    }

    /**
     * 修改用户头像
     * 
     * @param userId 用户ID
     * @param avatar 头像地址
     * @return 结果
     */
    @Override
    public boolean updateUserAvatar(Long userId, String avatar)
    {
        return userMapper.updateUserAvatar(userId, avatar) > 0;
    }

    /**
     * 更新用户登录信息（IP和登录时间）
     * 
     * @param userId 用户ID
     * @param loginIp 登录IP地址
     * @param loginDate 登录时间
     * @return 结果
     */
    public void updateLoginInfo(Long userId, String loginIp, Date loginDate)
    {
        userMapper.updateLoginInfo(userId, loginIp, loginDate);
    }

    /**
     * 重置用户密码
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int resetPwd(SysUser user)
    {
        return userMapper.resetUserPwd(user.getUserId(), user.getPassword());
    }

    /**
     * 重置用户密码
     * 
     * @param userId 用户ID
     * @param password 密码
     * @return 结果
     */
    @Override
    public int resetUserPwd(Long userId, String password)
    {
        return userMapper.resetUserPwd(userId, password);
    }

    /**
     * 新增用户角色信息
     * 
     * @param user 用户对象
     */
    public void insertUserRole(SysUser user)
    {
        this.insertUserRole(user.getUserId(), user.getRoleIds());
    }

    /**
     * 新增用户岗位信息
     * 
     * @param user 用户对象
     */
    public void insertUserPost(SysUser user)
    {
        Long[] posts = user.getPostIds();
        if (StringUtils.isNotEmpty(posts))
        {
            // 新增用户与岗位管理
            List<SysUserPost> list = new ArrayList<SysUserPost>(posts.length);
            for (Long postId : posts)
            {
                SysUserPost up = new SysUserPost();
                up.setUserId(user.getUserId());
                up.setPostId(postId);
                list.add(up);
            }
            userPostMapper.batchUserPost(list);
        }
    }

    /**
     * 新增用户角色信息
     * 
     * @param userId 用户ID
     * @param roleIds 角色组
     */
    public void insertUserRole(Long userId, Long[] roleIds)
    {
        if (StringUtils.isNotEmpty(roleIds))
        {
            // 新增用户与角色管理
            List<SysUserRole> list = new ArrayList<SysUserRole>(roleIds.length);
            for (Long roleId : roleIds)
            {
                SysUserRole ur = new SysUserRole();
                ur.setUserId(userId);
                ur.setRoleId(roleId);
                list.add(ur);
            }
            userRoleMapper.batchUserRole(list);
        }
    }

    /**
     * 通过用户ID删除用户
     * 
     * @param userId 用户ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteUserById(Long userId)
    {
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 删除用户与岗位表
        userPostMapper.deleteUserPostByUserId(userId);
        return userMapper.deleteUserById(userId);
    }

    /**
     * 批量删除用户信息
     * 
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteUserByIds(Long[] userIds)
    {
        for (Long userId : userIds)
        {
            checkUserAllowed(new SysUser(userId));
            checkUserDataScope(userId);
        }
        // 删除用户与角色关联
        userRoleMapper.deleteUserRole(userIds);
        // 删除用户与岗位关联
        userPostMapper.deleteUserPost(userIds);
        return userMapper.deleteUserByIds(userIds);
    }

    /**
     * 导入用户数据
     * 
     * @param userList 用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Override
    public String importUser(List<SysUser> userList, Boolean isUpdateSupport, String operName)
    {
        if (StringUtils.isNull(userList) || userList.size() == 0)
        {
            throw new ServiceException("导入用户数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (SysUser user : userList)
        {
            try
            {
                // 验证是否存在这个用户
                SysUser u = userMapper.selectUserByUserName(user.getUserName());
                if (StringUtils.isNull(u))
                {
                    BeanValidators.validateWithException(validator, user);
                    deptService.checkDeptDataScope(user.getDeptId());
                    String password = configService.selectConfigByKey("sys.user.initPassword");
                    user.setPassword(SecurityUtils.encryptPassword(password));
                    user.setCreateBy(operName);
                    userMapper.insertUser(user);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 导入成功");
                }
                else if (isUpdateSupport)
                {
                    BeanValidators.validateWithException(validator, user);
                    checkUserAllowed(u);
                    checkUserDataScope(u.getUserId());
                    deptService.checkDeptDataScope(user.getDeptId());
                    user.setUserId(u.getUserId());
                    user.setDeptId(u.getDeptId());
                    user.setUpdateBy(operName);
                    userMapper.updateUser(user);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 更新成功");
                }
                else
                {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、账号 " + user.getUserName() + " 已存在");
                }
            }
            catch (Exception e)
            {
                failureNum++;
                String msg = "<br/>" + failureNum + "、账号 " + user.getUserName() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0)
        {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new ServiceException(failureMsg.toString());
        }
        else
        {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }


    //*********************************************************************小程序端

    @Autowired
    private ToolInviteRecordMapper toolInviteRecordMapper;

    @Override
    public SysUser selectUserByOpenId(String openId) {
        return userMapper.selectUserByOpenId(openId);
    }

    @Override
    public SysUser getUserInfo() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser != null) {
            SysUser sysUser = userMapper.selectUserById(loginUser.getUserId());
            if (sysUser == null) {
                return null;
            }
            Long vipLevel = sysUser.getVipLevel() == null ? 0L : sysUser.getVipLevel();
            if (vipLevel != null && vipLevel == 0) {
                sysUser.setVipLevelName("未开通会员");
            } else if (vipLevel != null && vipLevel == 1) {
                sysUser.setVipLevelName("单日体验会员");
            } else if (vipLevel != null && vipLevel == 2) {
                sysUser.setVipLevelName("月度尊享会员");
            } else if (vipLevel != null && vipLevel == 3) {
                sysUser.setVipLevelName("年度至尊会员");
            }

            //判断会员是否过期
            boolean vipValid = VipUtil.isVipValid(sysUser);
            if (!vipValid) {
                sysUser.setVipLevel(0L);
                sysUser.setVipStart("");
                sysUser.setVipEnd("");
                userMapper.updateUser(sysUser);
            }

            return sysUser;
        }
        return null;
    }

    /**
     * 校验邀请关系，发放奖励
     */
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult checkInvite(Long inviteUid, Long newUid) {
        // 1. 不能自己邀请自己
        if (inviteUid.equals(newUid)) {
            return AjaxResult.error(1001, "不能自己邀请自己");
        }

        // 2. 查询邀请人是否存在
        SysUser inviteUser = userMapper.selectUserById(inviteUid);
        if (inviteUser == null) {
            return AjaxResult.error(1004, "邀请人账号不存在");
        }

        // 3. 查询是否已经邀请过（唯一索引兜底，这里可简化）
        ToolInviteRecord condition = new ToolInviteRecord();
        condition.setInviteUid(inviteUid);
        condition.setNewUid(newUid);
        List<ToolInviteRecord> existing = toolInviteRecordMapper.selectToolInviteRecordList(condition);
        if (existing != null && !existing.isEmpty()) {
            return AjaxResult.error(1002, "该好友已被你邀请过，无法重复领取奖励");
        }

        // 4. 被邀请人是否为新用户（建议加上“是否已被其他用户邀请”的校验）
        SysUser newUser = userMapper.selectUserById(newUid);
        if (newUser == null) {
            return AjaxResult.error(1004, "被邀请用户不存在");
        }
        // 注册时间1小时内算新用户
        Date createTime = newUser.getCreateTime();
        Date now = new Date();
        long diff = now.getTime() - createTime.getTime();
        if (diff > 3600_000L) { // 超过1小时
            return AjaxResult.error(1003, "对方不是新注册用户，无邀请奖励");
        }

        // 5. 检查该新用户是否已被其他人邀请过（可选）
        ToolInviteRecord checkOther = new ToolInviteRecord();
        checkOther.setNewUid(newUid);
        List<ToolInviteRecord> otherRecords = toolInviteRecordMapper.selectToolInviteRecordList(checkOther);
        if (otherRecords != null && !otherRecords.isEmpty()) {
            return AjaxResult.error(1005, "该用户已被其他用户邀请过");
        }

        // 6. 新增邀请记录
        ToolInviteRecord record = new ToolInviteRecord();
        record.setInviteUid(inviteUid);
        record.setNewUid(newUid);
        record.setCreateTime(now);
        toolInviteRecordMapper.insertToolInviteRecord(record);

        // 7. 给邀请人 +5次高阶额度
        userMapper.addAdvanceNum(inviteUid);

        return AjaxResult.success("邀请成功，已发放5次高阶工具额度给邀请人");
    }

    @Override
    public Map<String, Object> consumeQuota(ConsumeTimeVo dto) {
        Map<String, Object> resultMap = new HashMap<>();

        String userId = dto.getUserId();
        String uniqueId = dto.getUniqueId();
        String bizType = dto.getType(); // 读取DTO里的type，字段统一

        String redisIdempotentKey = "idempotent:consume:" + uniqueId;
        // 幂等防重复提交
        Boolean exist = redisTemplate.hasKey(redisIdempotentKey);
        if (Boolean.TRUE.equals(exist)) {
            throw new RuntimeException("请勿重复提交操作");
        }

        // 查询用户配额
        SysUser sysUser = userMapper.selectUserById(Long.parseLong(userId));

        // VIP无限次数，不扣减
        if (sysUser.getVipLevel() > 0) {
            redisTemplate.opsForValue().set(redisIdempotentKey, 1, 5, TimeUnit.MINUTES);
            saveLog(userId, bizType, 1, 0);
            resultMap.put("consumeCount", 1);
            resultMap.put("remainCount", -1);
            resultMap.put("isUnlimited", true);
            return resultMap;
        }

        int remain = sysUser.getAdvancedNum();
        if (remain <= 0) {
            throw new RuntimeException("高阶去水印次数已用完，请购买次数包或开通会员");
        }

        // 扣减次数
        int newRemain = remain - 1;
        sysUser.setAdvancedNum(newRemain);
        sysUserMapper.updateUser(sysUser);

        // 设置幂等缓存
        redisTemplate.opsForValue().set(redisIdempotentKey, 1, 5, TimeUnit.MINUTES);
        // 保存消耗日志
        saveLog(userId, bizType, 1, newRemain);

        resultMap.put("consumeCount", 1);
        resultMap.put("remainCount", newRemain);
        resultMap.put("isUnlimited", false);
        return resultMap;
    }

    /**
     * 保存消耗日志
     */
    private void saveLog(String userId, String type, int consumeNum, int remain) {
        // 自行组装日志实体插入数据库
    }
}
