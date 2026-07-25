package com.chensq.web.controller.wx;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chensq.admin.domain.TycUserCart;
import com.chensq.admin.mapper.TycUserCartMapper;
import com.chensq.common.core.controller.BaseController;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.web.vo.CartQueryVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wx/cart")
public class WxUserCartController extends BaseController {

    private final TycUserCartMapper tycUserCartMapper;
    /**
     * 用户购物车查询
     */
    @GetMapping("/store/{storeId}")
    public TableDataInfo<TycUserCart> listCart(@NotNull @PathVariable Long storeId) {
        return TableDataInfo.build(getUserCart(storeId));
    }


    public List<TycUserCart> getUserCart(Long storeId) {
        TycUserCart tycUserCart = new TycUserCart();
        tycUserCart.setStoreId(storeId);
        tycUserCart.setUserId(getUserId());
        List<TycUserCart> userCarts = tycUserCartMapper.listCartAndGoodsAndSku(tycUserCart);
        userCarts = Optional.ofNullable(userCarts).orElse(new ArrayList<>());
        return userCarts;
    }


    /**
     * 用户修改购物车
     *
     * @param userCart
     * @return
     */
    @PostMapping("/changeCart")
    @Transactional
    public C<Void> changeCart(@RequestBody TycUserCart userCart) {
        log.info("TycUserCart:{}", userCart);
        int result = 0;
        if (ObjectUtil.isNotNull(userCart.getId())) {
            TycUserCart tycUserCart = tycUserCartMapper.selectById(userCart.getId());
            Long goodsNum = tycUserCart.getGoodsNum();
            goodsNum += userCart.getGoodsNum();
            if (goodsNum > 0) {
                tycUserCart.setGoodsNum(goodsNum);
                result = tycUserCartMapper.updateById(tycUserCart);
            } else {
                result = tycUserCartMapper.deleteById(tycUserCart.getId());
            }
            return toAjax(result);
        }
        List<TycUserCart> userCartList = getUserCart(userCart.getStoreId());
        TycUserCart changeCart = new TycUserCart();
        for (TycUserCart cart : userCartList) {
            if ((userCart.getGoodsId().equals(cart.getGoodsId())) &&
                (ObjectUtil.isNull(userCart.getGoodsSkuId()) || cart.getGoodsSkuId().equals(userCart.getGoodsSkuId()))) {
                BeanUtil.copyProperties(cart, changeCart);
                changeCart.setGoodsNum(cart.getGoodsNum() + userCart.getGoodsNum());
                break;
            }
        }

        //根据id是否为null判断 插入或者更新
        //根据商品数量判断 是否需要删除
        if (ObjectUtil.isNotNull(changeCart.getId())) {
            if (changeCart.getGoodsNum() > 0) {
                //更新
                result = tycUserCartMapper.updateById(changeCart);
            } else {
                //删除
                result = tycUserCartMapper.deleteById(changeCart.getId());
            }
        } else {
            BeanUtil.copyProperties(userCart, changeCart);
            changeCart.setUserId(getUserId());
            if (changeCart.getGoodsNum() > 0) {
                //插入
                result = tycUserCartMapper.insert(changeCart);
            }
        }

        return toAjax(result);
    }

    @GetMapping("/{cartId}")
    public TableDataInfo<CartQueryVo> listCartById(@PathVariable Long cartId) {
//        List<CartQueryVo> cartGoodsList = listCartGoodsWxVo(cartId);
//        TycUserCart tycUserCart = tycUserCartMapper.selectVoById(cartId);
        log.debug("不知道干嘛的cartId:{}", cartId);
//        return TableDataInfo.build(Optional.ofNullable(cartGoodsList).orElse(new ArrayList<>()));
        return TableDataInfo.build(new ArrayList<>());
    }

    /**
     * 用户购物车查询
     */
    @DeleteMapping("/store/{storeId}")
    public C<Void> rmCart(@NotNull @PathVariable Long storeId) {
        LambdaQueryWrapper<TycUserCart> lqw = new LambdaQueryWrapper<>();
        lqw.eq(TycUserCart::getUserId,getUserId());
        lqw.eq(TycUserCart::getStoreId,storeId);
        return toAjax(tycUserCartMapper.delete(lqw));
    }
}
