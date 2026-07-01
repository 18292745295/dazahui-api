package com.tool.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.tool.common.annotation.Excel;
import com.tool.common.core.domain.BaseEntity;

/**
 * 【请填写功能名称】对象 tool_invite_record
 * 
 * @author ruoyi
 * @date 2026-06-18
 */
public class ToolInviteRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private Long id;

    /** 邀请人ID */
    @Excel(name = "邀请人ID")
    private Long inviteUid;

    /** 被邀请新用户ID */
    @Excel(name = "被邀请新用户ID")
    private Long newUid;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setInviteUid(Long inviteUid) 
    {
        this.inviteUid = inviteUid;
    }

    public Long getInviteUid() 
    {
        return inviteUid;
    }

    public void setNewUid(Long newUid) 
    {
        this.newUid = newUid;
    }

    public Long getNewUid() 
    {
        return newUid;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("inviteUid", getInviteUid())
            .append("newUid", getNewUid())
            .append("createTime", getCreateTime())
            .toString();
    }
}
