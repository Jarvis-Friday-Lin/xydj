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

/**
 * 商家结算记录业务对象 tyc_store_settlement
 *
 * @author chensq
 * @date 2023-06-04
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class TycStoreSettlementBo extends BaseEntity {

    /**
     * id
     */
    private Long id;

    /**
     * 商户id
     */
    @NotNull(message = "商户id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long storeId;

    /**
     * 结算单号
     */
    private String orderIds;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 结算类型:bank-银行卡,wx-微信，alipay-支付宝
     */
    private String settlementType;

    /**
     * 结算姓名
     */
    private String settlementName;

    /**
     * 结算银行
     */
    private String settlementBank;

    /**
     * 结算银行卡号
     */
    private String settlementBankCard;

    /**
     * 支付宝账号
     */
    private String alipayAccount;

    /**
     * 微信号
     */
    private String wechatNo;

    /**
     * 收款二维码
     */
    private String paymentCode;

    /**
     * 到账状态：0-未到账，1-已到账
     */
    private String accountStatus;

    /**
     * 结算凭证
     */
    private String settlementProof;

    /**
     * 结算时间
     */
    private Date settlementTime;

    /**
     * 审核状态：0-待审核，1-通过审核，2-审核失败
     */
    private Integer auditStatus;

    /**
     * 拒绝原因
     */
    private String refusalReason;

    /**
     * 审核员id
     */
    private Long auditId;

    /**
     * 审核时间
     */
    private Date auditTime;

    /**
     * 商户备注
     */
    private String mark;

    /**
     * 平台备注
     */
    private String platformMark;


}
