package com.tool.system.domain;

import kotlin.jvm.Transient;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.tool.common.annotation.Excel;
import com.tool.common.core.domain.BaseEntity;

/**
 * 【请填写功能名称】对象 tool_user_operation
 * 
 * @author ruoyi
 * @date 2026-06-14
 */
public class ToolUserOperation extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private Long id;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 输入文件名 */
    @Excel(name = "输入文件名")
    private String inputName;

    /** 输出文件名 */
    @Excel(name = "输出文件名")
    private String outputName;

    /** 1:图片水印 2视频水印 */
    @Excel(name = "1:图片水印 2视频水印")
    private String type;

    @Transient
    private String userName;

    @Transient
    private String typeName;

    @Transient
    private Integer num;

    public Integer getNum() {
        return num;
    }

    public void setNum(Integer num) {
        this.num = num;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
    }

    public void setInputName(String inputName) 
    {
        this.inputName = inputName;
    }

    public String getInputName() 
    {
        return inputName;
    }

    public void setOutputName(String outputName) 
    {
        this.outputName = outputName;
    }

    public String getOutputName() 
    {
        return outputName;
    }

    public void setType(String type) 
    {
        this.type = type;
    }

    public String getType() 
    {
        return type;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("userId", getUserId())
            .append("inputName", getInputName())
            .append("outputName", getOutputName())
            .append("createTime", getCreateTime())
            .append("type", getType())
            .toString();
    }
}
