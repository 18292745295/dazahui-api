package com.tool.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.tool.common.annotation.Excel;
import com.tool.common.core.domain.BaseEntity;

/**
 * 意见对象 tool_feedback
 * 
 * @author ruoyi
 * @date 2026-06-09
 */
public class ToolFeedback extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private Long id;

    /** 意见内容 */
    @Excel(name = "意见内容")
    private String content;

    /** 联系方式 */
    @Excel(name = "联系方式")
    private String tel;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setContent(String content) 
    {
        this.content = content;
    }

    public String getContent() 
    {
        return content;
    }

    public void setTel(String tel) 
    {
        this.tel = tel;
    }

    public String getTel() 
    {
        return tel;
    }

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("content", getContent())
            .append("tel", getTel())
            .append("userId", getUserId())
            .append("createTime", getCreateTime())
            .toString();
    }
}
