package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单对象 tyc_order
 *
 * @author chensq
 * @date 2023-04-28
 */
@Data
@TableName("tyc_order")
public class TycOrder {

    private static final long serialVersionUID=1L;

    /**
     * Id
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 商店id
     */
    private Long storeId;
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 收货人姓名
     */
    private String linkName;
    /**
     * 收货人手机号
     */
    private String linkPhone;
    /**
     * 收货人地址
     */
    private String linkAddress;
    /**
     * 收货人详细楼栋门牌号
     */
    private String linkZoneName;
    /**
     * 买家备注
     */
    private String remark;

    private String orderType;
    /**
     * 支付方式(1微信)
     */
    private String payType;
    /**
     * 商品总价
     */
    private Long totalAmount;
    /**
     * 商品总数量
     */
    private Long totalGoods;
    /**
     * 实付金额
     */
    private Integer realPayAmount;
    /**
     * 微信支付交易号
     */
    private String transactionId;
    /**
     * 是否已评价(0否 1是)
     */
    private String isComment;
    /**
     * 预约时间
     */
    private Date reservationTime;
    /**
     * 付款时间
     */
    private Date payTime;
    /**
     * 完成时间
     */
    private Date completeTime;
    //退款理由
    private String refundReason;
    /**
     * 取消时间
     */
    private Date cancelTime;
    /**
     * 0:待支付 1:进行中 2:已完成 3:取消 4:待取消 5:取消失败
     */
    private String orderStatus;

    private Date createTime;
}
