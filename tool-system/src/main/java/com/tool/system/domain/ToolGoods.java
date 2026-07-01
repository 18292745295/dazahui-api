package com.tool.system.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.tool.common.annotation.Excel;
import com.tool.common.core.domain.BaseEntity;

/**
 * 商品对象 tool_goods
 * 
 * @author ruoyi
 * @date 2026-06-18
 */
public class ToolGoods extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private Long id;

    /** 套餐名称 */
    @Excel(name = "套餐名称")
    private String goodsName;

    /** 售价 */
    @Excel(name = "售价")
    private BigDecimal price;

    /** VIP天数，0=次数包 */
    @Excel(name = "VIP天数，0=次数包")
    private Long vipDays;

    /** 赠送高阶次数 */
    @Excel(name = "赠送高阶次数")
    private Long giveNum;

    /** 1上架 0下架 */
    @Excel(name = "1上架 0下架")
    private Long status;

    private String tip;

    private BigDecimal oldPrice;

    private String tag;

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getTip() {
        return tip;
    }

    public void setTip(String tip) {
        this.tip = tip;
    }

    public BigDecimal getOldPrice() {
        return oldPrice;
    }

    public void setOldPrice(BigDecimal oldPrice) {
        this.oldPrice = oldPrice;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setGoodsName(String goodsName) 
    {
        this.goodsName = goodsName;
    }

    public String getGoodsName() 
    {
        return goodsName;
    }

    public void setPrice(BigDecimal price) 
    {
        this.price = price;
    }

    public BigDecimal getPrice() 
    {
        return price;
    }

    public void setVipDays(Long vipDays) 
    {
        this.vipDays = vipDays;
    }

    public Long getVipDays() 
    {
        return vipDays;
    }

    public void setGiveNum(Long giveNum) 
    {
        this.giveNum = giveNum;
    }

    public Long getGiveNum() 
    {
        return giveNum;
    }

    public void setStatus(Long status) 
    {
        this.status = status;
    }

    public Long getStatus() 
    {
        return status;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("goodsName", getGoodsName())
            .append("price", getPrice())
            .append("vipDays", getVipDays())
            .append("giveNum", getGiveNum())
            .append("status", getStatus())
            .append("createTime", getCreateTime())
            .toString();
    }
}
