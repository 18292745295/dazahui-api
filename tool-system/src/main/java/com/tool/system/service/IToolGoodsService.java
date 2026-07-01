package com.tool.system.service;

import java.util.List;
import com.tool.system.domain.ToolGoods;

/**
 * 商品Service接口
 * 
 * @author ruoyi
 * @date 2026-06-18
 */
public interface IToolGoodsService 
{
    /**
     * 查询商品
     * 
     * @param id 商品主键
     * @return 商品
     */
    public ToolGoods selectToolGoodsById(Long id);

    /**
     * 查询商品列表
     * 
     * @param toolGoods 商品
     * @return 商品集合
     */
    public List<ToolGoods> selectToolGoodsList(ToolGoods toolGoods);

    /**
     * 新增商品
     * 
     * @param toolGoods 商品
     * @return 结果
     */
    public int insertToolGoods(ToolGoods toolGoods);

    /**
     * 修改商品
     * 
     * @param toolGoods 商品
     * @return 结果
     */
    public int updateToolGoods(ToolGoods toolGoods);

    /**
     * 批量删除商品
     * 
     * @param ids 需要删除的商品主键集合
     * @return 结果
     */
    public int deleteToolGoodsByIds(Long[] ids);

    /**
     * 删除商品信息
     * 
     * @param id 商品主键
     * @return 结果
     */
    public int deleteToolGoodsById(Long id);
}
