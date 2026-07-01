package com.tool.system.service.impl;

import java.util.List;
import com.tool.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.tool.system.mapper.ToolGoodsMapper;
import com.tool.system.domain.ToolGoods;
import com.tool.system.service.IToolGoodsService;

/**
 * 商品Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-06-18
 */
@Service
public class ToolGoodsServiceImpl implements IToolGoodsService 
{
    @Autowired
    private ToolGoodsMapper toolGoodsMapper;

    /**
     * 查询商品
     * 
     * @param id 商品主键
     * @return 商品
     */
    @Override
    public ToolGoods selectToolGoodsById(Long id)
    {
        return toolGoodsMapper.selectToolGoodsById(id);
    }

    /**
     * 查询商品列表
     * 
     * @param toolGoods 商品
     * @return 商品
     */
    @Override
    public List<ToolGoods> selectToolGoodsList(ToolGoods toolGoods)
    {
        return toolGoodsMapper.selectToolGoodsList(toolGoods);
    }

    /**
     * 新增商品
     * 
     * @param toolGoods 商品
     * @return 结果
     */
    @Override
    public int insertToolGoods(ToolGoods toolGoods)
    {
        toolGoods.setCreateTime(DateUtils.getNowDate());
        return toolGoodsMapper.insertToolGoods(toolGoods);
    }

    /**
     * 修改商品
     * 
     * @param toolGoods 商品
     * @return 结果
     */
    @Override
    public int updateToolGoods(ToolGoods toolGoods)
    {
        return toolGoodsMapper.updateToolGoods(toolGoods);
    }

    /**
     * 批量删除商品
     * 
     * @param ids 需要删除的商品主键
     * @return 结果
     */
    @Override
    public int deleteToolGoodsByIds(Long[] ids)
    {
        return toolGoodsMapper.deleteToolGoodsByIds(ids);
    }

    /**
     * 删除商品信息
     * 
     * @param id 商品主键
     * @return 结果
     */
    @Override
    public int deleteToolGoodsById(Long id)
    {
        return toolGoodsMapper.deleteToolGoodsById(id);
    }
}
