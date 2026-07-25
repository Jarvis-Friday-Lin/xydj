package com.chensq.admin.service;

import cn.hutool.core.date.DateTime;
import com.chensq.admin.domain.TycOrder;
import com.chensq.admin.domain.bo.TycOrderBo;
import com.chensq.admin.domain.vo.TycOrderVo;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.page.TableDataInfo;
import org.springframework.web.socket.TextMessage;

import java.util.Collection;
import java.util.List;

/**
 * 订单Service接口
 *
 * @author chensq
 * @date 2023-04-28
 */
public interface ITycOrderService {

    /**
     * 查询订单
     */
    TycOrderVo queryById(Long id);
    TycOrderVo queryAndInfoById(Long id);

    /**
     * 查询订单列表
     */
    TableDataInfo<TycOrderVo> queryPageList(TycOrderBo bo, PageQuery pageQuery);

    TableDataInfo<TycOrderVo> queryPageListAndStoreAndGoods(TycOrderBo bo, PageQuery pageQuery);

    /**
     * 查询订单列表
     */
    List<TycOrderVo> queryList(TycOrderBo bo);

    /**
     * 新增订单
     */
    Boolean insertByBo(TycOrderBo bo);

    /**
     * 修改订单
     */
    Boolean updateByBo(TycOrderBo bo);

    /**
     * 校验并批量删除订单信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    int changeOrderStatusByIds(List<Long> ids, String status);

    List<TycOrder> queryByIds(Collection<Long> ids);

    void orderComplete(TycOrder order);

    void sendMsgByStoreId(Long storeId, TextMessage msg);

    void sendMsgByOrderId(Long storeId, TextMessage msg);

    void refundOrder(Long orderId,String status);

    void overOrder(DateTime dateTime);
}
