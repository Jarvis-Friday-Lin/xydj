package com.chensq.admin.domain.bo;

import com.chensq.common.core.domain.BaseEntity;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 订单业务对象 tyc_order
 *
 * @author chensq
 * @date 2023-04-28
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class TycOrderBo  extends BaseEntity{

    /**
     * Id
     */
    @NotNull(message = "Id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 商店id
     */
    @NotNull(message = "商店id不能为空", groups = { AddGroup.class})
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
//    @JsonFormat(pattern = "yyyy-MM-dd hh:mm")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm")
    private Date completeTime;

    /**
     * 取消时间
     */
    private Date cancelTime;

    /**
     * 0:待支付 1:进行中 2:已完成 3:取消 4:待取消 5:取消失败
     */
    private String orderStatus;
    //退款理由
    private String refundReason;
    /**
     * 地址id 仅用于前端选择地址后传递
     */
    private Long addressId;
}
