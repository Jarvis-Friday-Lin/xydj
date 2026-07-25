package com.chensq.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.chensq.common.exception.base.BaseException;
import com.chensq.common.utils.StringUtils;
import com.chensq.web.vo.CartQueryVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.chensq.admin.domain.bo.CartGoodsBo;
import com.chensq.admin.domain.vo.CartGoodsVo;
import com.chensq.admin.domain.CartGoods;
import com.chensq.admin.mapper.CartGoodsMapper;
import com.chensq.admin.service.ICartGoodsService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 购物车Service业务层处理
 *
 * @author chensq
 * @date 2023-04-20
 */
@RequiredArgsConstructor
@Service
public class CartGoodsServiceImpl implements ICartGoodsService {

    private final CartGoodsMapper baseMapper;

    /**
     * 查询购物车
     */
    @Override
    public CartGoodsVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询购物车列表
     */
    @Override
    public TableDataInfo<CartGoodsVo> queryPageList(CartGoodsBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<CartGoods> lqw = buildQueryWrapper(bo);
        Page<CartGoodsVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询购物车列表
     */
    @Override
    public List<CartGoodsVo> queryList(CartGoodsBo bo) {
        LambdaQueryWrapper<CartGoods> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<CartGoods> buildQueryWrapper(CartGoodsBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<CartGoods> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getCartId() != null, CartGoods::getCartId, bo.getCartId());
        lqw.eq(bo.getGoodsId() != null, CartGoods::getGoodsId, bo.getGoodsId());
        lqw.eq(bo.getPrice() != null, CartGoods::getPrice, bo.getPrice());
        lqw.apply(bo.getProduct() != null,"product -> '$.name' = {0}", bo.getParams().get("name"));
//        lqw.eq(bo.getProduct() != null, CartGoods::getProduct, bo.getProduct());
//        lqw.eq((bo.getProduct()), CartGoods::getProduct, bo.getProduct());
        lqw.eq(bo.getNum() != null, CartGoods::getNum, bo.getNum());
        return lqw;
    }

    /**
     * 新增购物车
     */
    @Override
    public Boolean insertByBo(CartGoodsBo bo) {
        CartGoods add = BeanUtil.toBean(bo, CartGoods.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改购物车
     */
    @Override
    public Boolean updateByBo(CartGoodsBo bo) {
        CartGoods update = BeanUtil.toBean(bo, CartGoods.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(CartGoods entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除购物车
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<CartQueryVo> listCartGoods(CartGoodsBo cartGoodsBo) {
        return baseMapper.selectCartList(cartGoodsBo.getCartId());
    }

    @Override
    public Boolean insertOrUpdate(CartGoodsBo cartGoodsBo) {
        Boolean res = false;
        CartGoodsBo queryBo = new CartGoodsBo();
        BeanUtil.copyProperties(cartGoodsBo,queryBo);
        queryBo.setPrice(null);
        queryBo.setNum(null);
        Map<String, Object> params = new HashMap<>();
        params.put("name",cartGoodsBo.getProduct().getName());
        queryBo.setParams(params);
        LambdaQueryWrapper<CartGoods> lqw = buildQueryWrapper(queryBo);
        CartGoods cartGoods = baseMapper.selectOne(lqw);
        if (ObjectUtil.isNull(cartGoods)&&cartGoodsBo.getNum()>0){
            cartGoods = new CartGoods();
            BeanUtil.copyProperties(cartGoodsBo,cartGoods);
            int insert = baseMapper.insert(cartGoods);
            res = insert > 0;
        }else {
            long sum = cartGoods.getNum() + cartGoodsBo.getNum();
            if (sum >0){
                cartGoods.setNum(sum);
                int update = baseMapper.updateById(cartGoods);
                res = update >0;
            }else {
                int delete = baseMapper.deleteById(cartGoods);
                res = delete >0;
            }
        }
        return res;
    }

    private LambdaQueryWrapper<CartGoods> buildMineQueryWrapper(CartGoodsBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<CartGoods> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getCartId() != null, CartGoods::getCartId, bo.getCartId());
        lqw.eq(bo.getGoodsId() != null, CartGoods::getGoodsId, bo.getGoodsId());
        lqw.eq(bo.getPrice() != null, CartGoods::getPrice, bo.getPrice());
//        lqw.eq(StringUtils.isNotBlank(bo.getProduct()), CartGoods::getProduct, bo.getProduct());
//        lqw.eq(bo.getProduct() != null, CartGoods::getProduct, bo.getProduct().toString());
        lqw.eq(bo.getNum() != null, CartGoods::getNum, bo.getNum());
        return lqw;
    }
}
