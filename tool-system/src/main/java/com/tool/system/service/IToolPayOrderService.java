package com.tool.system.service;

import java.util.List;
import java.util.Map;

import com.tool.common.core.domain.AjaxResult;
import com.tool.system.domain.ToolGoods;
import com.tool.system.domain.ToolPayOrder;
import com.tool.system.domain.vo.PayOrderVo;

/**
 * 订单Service接口
 * 
 * @author ruoyi
 * @date 2026-06-18
 */
public interface IToolPayOrderService 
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
     * 批量删除订单
     * 
     * @param ids 需要删除的订单主键集合
     * @return 结果
     */
    public int deleteToolPayOrderByIds(Long[] ids);

    /**
     * 删除订单信息
     * 
     * @param id 订单主键
     * @return 结果
     */
    public int deleteToolPayOrderById(Long id);

    List<ToolGoods> getGoodsList();

    Map<String, String> createPayOrder(PayOrderVo payOrderVo) throws Exception ;

    ToolPayOrder getOrderDetail(String orderNo);

    String payNotify(String orderNo, String transactionId, String openid);

    Map<String, Object> getPrice();

    AjaxResult getMeOrderList(Integer page, Integer pageSize, Integer status);
}
