package com.chensq.web.controller.wx;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.chensq.admin.domain.TycOrder;
import com.chensq.admin.domain.TycOrderGoods;
import com.chensq.admin.domain.TycUserCart;
import com.chensq.admin.domain.bo.TycOrderBo;
import com.chensq.admin.domain.vo.TycOrderVo;
import com.chensq.admin.domain.vo.UserAddressVo;
import com.chensq.admin.mapper.TycOrderGoodsMapper;
import com.chensq.admin.mapper.TycUserCartMapper;
import com.chensq.admin.mapper.UserAddressMapper;
import com.chensq.admin.service.IStoreService;
import com.chensq.admin.service.ITycOrderService;
import com.chensq.admin.service.IUserAddressService;
import com.chensq.common.core.controller.BaseController;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.utils.StringUtils;
import com.chensq.common.utils.redis.RedisUtils;
import com.chensq.websocket.domain.ChensqSocketMsg;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RedissonClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wx/order")
public class WxOrderController extends BaseController {

    private final WxUserCartController userCartController;


    private final ITycOrderService orderService;
    private final UserAddressMapper userAddressMapper;
    private final TycUserCartMapper tycUserCartMapper;
    private final TycOrderGoodsMapper orderGoodsMapper;
    private final IUserAddressService userAddressService;
    private final IStoreService storeService;
    private final WxPayController wxPay;
    /**
     * 创建订单
     *
     * @param bo
     * @return
     */
    @PostMapping
    @Transactional
    public C<TycOrderBo> createOrder(@RequestBody @Validated({AddGroup.class}) TycOrderBo bo) {
        log.info("创建订单参数: {} ", bo);
        Long userId = getUserId();
        Long storeId = bo.getStoreId();
        List<TycUserCart> userCart = userCartController.getUserCart(storeId);
        if (CollectionUtil.isEmpty(userCart)) {
            return C.fail("购物车为空，请刷新后重试");
        }

        //填充订单参数
        bo.setUserId(userId);
        bo.setCreateTime(new Date());
        if ("0".equals(bo.getOrderType()) && ObjectUtil.isNotNull(bo.getAddressId())) {
            UserAddressVo addressVo = userAddressMapper.getAddressVoById(bo.getAddressId());
            if (ObjectUtil.isNull(addressVo)) {
                return C.fail("收货地址为空，请刷新后重试");
            }
            bo.setLinkName(addressVo.getLinkName());
            bo.setLinkPhone(addressVo.getPhone());
            bo.setLinkAddress(addressVo.getCommunity().getCommunityName()+" "+addressVo.getCommunity().getCommunityAddress());
            bo.setLinkZoneName(addressVo.getZoneName());
        } else if ("1".equals(bo.getOrderType())) {
            if (StringUtils.isBlank(bo.getLinkPhone())) {
                return C.fail("预留电话为空");
            }
        }
        else if ("2".equals(bo.getOrderType())) {
            if (StringUtils.isBlank(bo.getLinkZoneName())) {
                return C.fail("系统错误，请联系管理员");
            }
        }
        orderService.insertByBo(bo);

        AtomicLong totalNum = new AtomicLong(0);
        AtomicLong totalPrice = new AtomicLong(0);
        List<TycOrderGoods> orderGoodsList = new ArrayList<>();
        Long orderId = bo.getId();
        userCart.forEach(cart -> {
            TycOrderGoods orderGoods = new TycOrderGoods();
            orderGoods.setGoodsId(cart.getGoodsId());
            orderGoods.setOrderId(orderId);
            orderGoods.setUserId(userId);
            orderGoods.setStoreId(storeId);

            orderGoods.setGoodsSkuId(cart.getGoodsSkuId());
            orderGoods.setImgUrl(cart.getGoods().getGoodsImg());
            orderGoods.setGoodsName(cart.getGoods().getName());
            orderGoods.setIsProduct(cart.getGoods().getIsProduct());
            if (ObjectUtil.isNotNull(cart.getTycGoodsSku())) {
                orderGoods.setGoodsProps(cart.getTycGoodsSku().getGoodsProps());
                if (StringUtils.isNotBlank(cart.getTycGoodsSku().getGoodsImg())) {
                    orderGoods.setImgUrl(cart.getTycGoodsSku().getGoodsImg());
                }
            }
            orderGoods.setTotalNum(cart.getGoodsNum());
            totalNum.updateAndGet(sum -> sum + cart.getGoodsNum());
            Long price = 0L;
            if ("0".equals(cart.getGoods().getIsProduct())) {
                price = cart.getGoods().getPrice();
            } else {
                price = cart.getTycGoodsSku().getGoodsPrice();
            }
            Long finalPrice = price;
            orderGoods.setGoodsPrice(price);
            orderGoods.setTotalPrice(cart.getGoodsNum() * finalPrice);
            totalPrice.updateAndGet(sum -> sum + cart.getGoodsNum() * finalPrice);
            orderGoodsList.add(orderGoods);
        });
        orderGoodsMapper.insertBatch(orderGoodsList);
        //购物车数据转存后 删除原来的数据
        List<Long> deleteIds = userCart.stream().map(TycUserCart::getId).collect(Collectors.toList());
        tycUserCartMapper.deleteBatchIds(deleteIds);
        bo.setTotalAmount(totalPrice.get());
        bo.setTotalGoods(totalNum.get());
        //转移购物车数据到 订单商品记录表
        orderService.updateByBo(bo);
//        RedisUtils.addDelay(bo,30L, TimeUnit.SECONDS);
        RedissonClient client = RedisUtils.getClient();
        RScoredSortedSet<Long> set = client.getScoredSortedSet("order_set");
        set.add(new Date().getTime() + TimeUnit.MINUTES.toMillis(15L), bo.getId());
        return C.ok(bo);
    }

    /**
     * 更新订单
     */
    @PutMapping
    public C<Void> editOrder(@RequestBody @Validated TycOrderBo bo) {
        log.info("更新订单参数: {} ", bo);
        String linkPhone = bo.getLinkPhone();
        if (ObjectUtil.isNotNull(bo.getAddressId())) {
            UserAddressVo addressVo = userAddressService.queryById(bo.getAddressId());
            bo.setLinkName(addressVo.getLinkName());
            bo.setLinkPhone(addressVo.getPhone());
            bo.setLinkAddress(addressVo.getAddress() + " " + addressVo.getAddressName());
            bo.setLinkZoneName(addressVo.getZoneName());
        }
        if (StringUtils.isNotBlank(linkPhone)) {
            bo.setLinkPhone(linkPhone);
        }
        return toAjax(orderService.updateByBo(bo));
    }

    /**
     * 订单列表
     *
     * @return
     */
    @GetMapping
    public C<Map<String, Object>> listOrder(TycOrderBo bo, PageQuery query) {
        Map<String, Object> result = new HashMap<>();
        bo.setUserId(getUserId());
        TableDataInfo<TycOrderVo> orderPage = orderService.queryPageList(bo, query);
        List<TycOrderVo> orderList = orderPage.getRows();
        orderList.forEach(order -> {
            order.setStore(storeService.queryById(order.getStoreId()));
            order.setOrderGoodsList(orderGoodsMapper.selectList(new QueryWrapper<TycOrderGoods>().lambda().eq(TycOrderGoods::getOrderId, order.getId())));
        });
        result.put("rows", orderList);
        result.put("total", orderPage.getTotal());
        return C.ok(result);
    }


    /**
     * 根据id查询订单
     *
     * @param orderId
     * @return
     */
    @GetMapping("/{orderId}")
    public C<TycOrderVo> getOrder(@PathVariable Long orderId) {
        TycOrderVo order = orderService.queryById(orderId);
        if (ObjectUtil.isNull(order)) {
            return C.fail("根据id:{" + orderId + "},查询不到order");
        }
        order.setStore(storeService.queryById(order.getStoreId()));
        order.setOrderGoodsList(orderGoodsMapper.selectList(new QueryWrapper<TycOrderGoods>().lambda().eq(TycOrderGoods::getOrderId, order.getId())));
        return C.ok(order);
    }

    @DeleteMapping("/{orderId}")
    public C<TycOrderVo> cancelOrder(@PathVariable Long orderId) {
        TycOrderVo order = orderService.queryById(orderId);
        TycOrderBo bo = new TycOrderBo();
        bo.setId(orderId);
        bo.setCancelTime(new Date());
        if (order != null){
            if ("0".equals(order.getOrderStatus())){
                bo.setOrderStatus("3");
            }
            if ("1".equals(order.getOrderStatus())){
                bo.setOrderStatus("4");
                ChensqSocketMsg msg = ChensqSocketMsg.Build();
                msg.setMsg("你有一条新的退款申请");
                msg.setOrderId(orderId.toString());
                msg.setType("refundOrder");
                orderService.sendMsgByStoreId(order.getStoreId(),msg.toTextMessage());
            }
            orderService.updateByBo(bo);

        }
        return getOrder(orderId);
    }

//    @SaIgnore
//    @GetMapping("/websocker/{orderId}")
    public C<Void> test(@PathVariable("orderId") Long orderId) {
        TycOrderVo orderVo = orderService.queryById(orderId);
        assert orderVo != null;
        TycOrder order = new TycOrder();
        BeanUtil.copyProperties(orderVo,order);
        wxPay.Refund(order);
        return C.ok();
    }

}
