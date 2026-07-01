package com.tool.system.mapper;

import java.util.List;
import com.tool.system.domain.ToolPayOrder;
import org.apache.ibatis.annotations.Select;

/**
 * 订单Mapper接口
 * 
 * @author ruoyi
 * @date 2026-06-18
 */
public interface ToolPayOrderMapper 
{
    /**
     * 查询订单
     * 
     * @param id 订单主键
     * @return 订单
     */
    public ToolPayOrder selectToolPayOrderById(Long id);

    /**
     * 查询订单列表
     * 
     * @param toolPayOrder 订单
     * @return 订单集合
     */
    public List<ToolPayOrder> selectToolPayOrderList(ToolPayOrder toolPayOrder);

    /**
     * 新增订单
     * 
     * @param toolPayOrder 订单
     * @return 结果
     */
    public int insertToolPayOrder(ToolPayOrder toolPayOrder);

    /**
     * 修改订单
     * 
     * @param toolPayOrder 订单
     * @return 结果
     */
    public int updateToolPayOrder(ToolPayOrder toolPayOrder);

    /**
     * 删除订单
     * 
     * @param id 订单主键
     * @return 结果
     */
    public int deleteToolPayOrderById(Long id);

    /**
     * 批量删除订单
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteToolPayOrderByIds(Long[] ids);

    ToolPayOrder selectToolPayOrderByOrderNo(String orderNo);

//    List<ToolPayOrder> getMeOrderList(Integer page, Integer pageSize, String openId);
}
