package com.chensq.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chensq.admin.domain.Store;
import com.chensq.admin.domain.TycOrder;
import com.chensq.admin.domain.TycOrderGoods;
import com.chensq.admin.domain.bo.TycOrderBo;
import com.chensq.admin.domain.vo.StoreVo;
import com.chensq.admin.domain.vo.TycOrderVo;
import com.chensq.admin.mapper.StoreMapper;
import com.chensq.admin.mapper.TycOrderGoodsMapper;
import com.chensq.admin.mapper.TycOrderMapper;
import com.chensq.admin.service.IStoreService;
import com.chensq.admin.service.ITycOrderService;
import com.chensq.admin.utils.OrderPrintUtil;
import com.chensq.common.constant.UserConstants;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.domain.entity.SysDept;
import com.chensq.common.core.domain.entity.SysUser;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.helper.DataBaseHelper;
import com.chensq.common.utils.StreamUtils;
import com.chensq.common.utils.StringUtils;
import com.chensq.common.utils.redis.RedisUtils;
import com.chensq.system.mapper.SysDeptMapper;
import com.chensq.system.mapper.SysUserMapper;
import com.chensq.websocket.domain.ChensqSocketMsg;
import com.chensq.websocket.utils.WebsocketUtil;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.TextMessage;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 订单Service业务层处理
 *
 * @author chensq
 * @date 2023-04-28
 */
@RequiredArgsConstructor
@Service
public class TycOrderServiceImpl implements ITycOrderService {

    private final TycOrderMapper baseMapper;
    private final StoreMapper storeMapper;
    private final SysUserMapper userMapper;
    private final SysDeptMapper deptMapper;
    private final WebsocketUtil websocketUtil;
    private final OrderPrintUtil orderPrintUtil;
    private final IStoreService storeService;
    private final TycOrderGoodsMapper orderGoodsMapper;
    /**
     * 查询订单
     */
    @Override
    public TycOrderVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }
    @Override
    public TycOrderVo queryAndInfoById(Long id) {
        TycOrderVo order = baseMapper.selectVoById(id);
        order.setStore(storeService.queryById(order.getStoreId()));
        order.setOrderGoodsList(orderGoodsMapper.selectList(new QueryWrapper<TycOrderGoods>().lambda().eq(TycOrderGoods::getOrderId, order.getId())));
        return order;
    }

    /**
     * 查询订单列表
     */
    @Override
    public TableDataInfo<TycOrderVo> queryPageList(TycOrderBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<TycOrder> lqw = buildQueryWrapper(bo);
        Page<TycOrderVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public TableDataInfo<TycOrderVo> queryPageListAndStoreAndGoods(TycOrderBo bo, PageQuery pageQuery) {
        //bo.getId() 存放的是部门id
        Long id = bo.getId();
        LambdaQueryWrapper<TycOrder> lqw = buildQueryWrapper(bo);
        List<Store> stores = getStoreByDeptId(id);
        //处理数据

        Map<Long, Store> storeMap = stores.stream().collect(Collectors.toMap(Store::getId, store -> store));
        List<Long> storeIds = stores.stream().map(Store::getId).collect(Collectors.toList());
        //根据商店id 查询订单
        lqw.in(TycOrder::getStoreId, storeIds);

        Page<TycOrderVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        //把商店信息封装到订单中
        List<TycOrderVo> records = result.getRecords();
        for (TycOrderVo record : records) {
            Store store = storeMap.get(record.getStoreId());
            StoreVo storeVo = new StoreVo();
            BeanUtil.copyProperties(store, storeVo);
            record.setStore(storeVo);
        }
        return TableDataInfo.build(result);
    }

    /**
     * 查询订单列表
     */
    @Override
    public List<TycOrderVo> queryList(TycOrderBo bo) {
        Long id = bo.getId();
        LambdaQueryWrapper<TycOrder> lqw = buildQueryWrapper(bo);
        Map<Long, Store> storeMap = new HashMap<>();
        if (id != null){
            List<Store> stores = getStoreByDeptId(id);
            List<Long> storeIds = stores.stream().map(Store::getId).collect(Collectors.toList());
            storeMap = stores.stream().collect(Collectors.toMap(Store::getId, store -> store));
            //根据商店id 查询订单
            lqw.in(TycOrder::getStoreId, storeIds);
        }
        List<TycOrderVo> tycOrderVos = baseMapper.selectVoList(lqw);
        for (TycOrderVo record : tycOrderVos) {
            Store store = storeMap.get(record.getStoreId());
            if (store == null){
                store = storeMapper.selectById(record.getStoreId());
                storeMap.put(record.getStoreId(), store);
            }
            StoreVo storeVo = BeanUtil.copyProperties(store, StoreVo.class);
            record.setStore(storeVo);
        }

        return tycOrderVos;
    }

    private List<Store> getStoreByDeptId(Long id){
        List<SysDept> sysDepts = deptMapper.selectDeptListByDeptId(id);
        List<Long> ids = new ArrayList<>();
        if (CollUtil.isNotEmpty(sysDepts)){
            List<Long> collect = sysDepts.stream().map(SysDept::getDeptId).collect(Collectors.toList());
            ids.addAll(collect);
        }
        ids.add(id);
        LambdaQueryWrapper<Store> storeLqw = new LambdaQueryWrapper<>();
        storeLqw.in(Store::getDeptId, ids);
        return storeMapper.selectList(storeLqw);
    }

    private LambdaQueryWrapper<TycOrder> buildQueryWrapper(TycOrderBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<TycOrder> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getStoreId() != null, TycOrder::getStoreId, bo.getStoreId());
        lqw.eq( StringUtils.isNotBlank(bo.getOrderType()), TycOrder::getOrderType, bo.getOrderType());;
        lqw.eq(bo.getUserId() != null, TycOrder::getUserId, bo.getUserId());
        lqw.eq(StringUtils.isNotBlank(bo.getOrderStatus()), TycOrder::getOrderStatus, bo.getOrderStatus());
        lqw.between(params.get("beginCreateTime") != null && params.get("endCreateTime") != null,
            TycOrder::getCreateTime, params.get("beginCreateTime"), params.get("endCreateTime"));
        return lqw;
    }

    /**
     * 新增订单
     */
    @Override
    public Boolean insertByBo(TycOrderBo bo) {
        TycOrder add = BeanUtil.toBean(bo, TycOrder.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改订单
     */
    @Override
    public Boolean updateByBo(TycOrderBo bo) {
        TycOrder update = BeanUtil.toBean(bo, TycOrder.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(TycOrder entity) {
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除订单
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    @Transactional
    public int changeOrderStatusByIds(List<Long> ids, String status) {
        List<TycOrder> tycOrders = queryByIds(ids);
        List<Long> collect = tycOrders.stream().filter(order -> order.getOrderStatus().equals("0")).map(TycOrder::getId).collect(Collectors.toList());
        int result = -1;
        if (CollUtil.isNotEmpty(collect)) {
            result = baseMapper.changeOrderStatusByIds(collect, status);
        }
        return result;
    }

    @Override
    public List<TycOrder> queryByIds(Collection<Long> ids) {
        return baseMapper.queryByIds(ids);
    }

    @Override
    @Transactional
    @Async
    public void orderComplete(TycOrder order) {
        LambdaQueryWrapper<TycOrder> lqw = new LambdaQueryWrapper<>();
        lqw.eq(TycOrder::getId, order.getId());
        lqw.eq(TycOrder::getOrderStatus, order.getOrderStatus());
        TycOrder o = baseMapper.selectOne(lqw);
        if (o != null && "0".equals(o.getOrderStatus())) {
            o.setOrderStatus("1");
            o.setPayTime(new Date());
            o.setPayType("1");
            o.setTransactionId(order.getTransactionId());
            o.setRealPayAmount(order.getRealPayAmount());
            baseMapper.updateById(o);
            String orderType = "";
            switch (o.getOrderType()) {
                case "0":
                    orderType = "外卖";
                    break;
                case "1":
                    orderType = "到店";
                    break;
                case "2":
                    orderType = "点餐";
                    break;
                default:
                    orderType = "";
            }
            String msg = "您有一个新的" + orderType + "订单，请即时查看";
            ChensqSocketMsg build = ChensqSocketMsg.Build();
            build.setMsg(msg);
            build.setOrderId(o.getId().toString());
            build.setType("newOrder");
            sendMsgByStoreId(o.getStoreId(),build.toTextMessage());
            orderPrintUtil.print(queryAndInfoById(o.getId()));
        }


    }
    @Override
    public void sendMsgByStoreId(Long storeId,TextMessage msg){
        Store store = storeMapper.selectById(storeId);
//            SysDept deptList = deptMapper.selectVoById(store.getDeptId());
        //查询子部门信息
        LambdaQueryWrapper<SysDept> deptLwq = new LambdaQueryWrapper<>();
        deptLwq.eq(SysDept::getStatus, UserConstants.DEPT_NORMAL)
            .apply(DataBaseHelper.findInSet(store.getDeptId(), "ancestors"));
        List<SysDept> deptList = deptMapper.selectList(deptLwq);
        List<Long> deptIds = deptList.stream().map(SysDept::getDeptId).collect(Collectors.toList());
        deptIds.add(store.getDeptId());
        LambdaQueryWrapper<SysUser> userLqw = new LambdaQueryWrapper<>();
        userLqw.in(SysUser::getDeptId, deptIds);
        List<SysUser> sysUsers = userMapper.selectList(userLqw);
        List<Long> userIds = StreamUtils.toList(sysUsers, SysUser::getUserId);
        for (Long userId : userIds) {
            if (userId == 1L) {
                continue;
            }
            websocketUtil.sendMessageByUserId(userId.toString(), msg);
        }
    }
    @Override
    public void sendMsgByOrderId(Long orderId,TextMessage msg){
        TycOrder order = baseMapper.selectById(orderId);
        assert order != null;
        sendMsgByStoreId(order.getStoreId(),msg);
    }

    @Override
    public void refundOrder(Long orderId,String status) {
        LambdaQueryWrapper<TycOrder> lqw = new LambdaQueryWrapper<>();
        lqw.eq(TycOrder::getId, orderId);
        lqw.in(TycOrder::getOrderStatus, "4");
        TycOrder o = baseMapper.selectOne(lqw);
        if (o!=null){
            o.setOrderStatus(status);
            baseMapper.updateById(o);
        }
        RedisUtils.deleteObject("tyc_refundOrder_" + orderId);
    }

    @Override
    public void overOrder(DateTime dateTime) {
        LambdaUpdateWrapper<TycOrder> luw = new LambdaUpdateWrapper<>();
        luw.set(TycOrder::getOrderStatus, 2)
            .set(TycOrder::getCompleteTime, new Date())
            .eq(TycOrder::getOrderStatus, 1)
            .le(TycOrder::getPayTime, dateTime);
        baseMapper.update(null, luw);
    }
}
