package com.chensq.admin.domain.vo;

import com.chensq.admin.domain.RecycleOrder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class RecycleOrderWxVo {

    private static final long serialVersionUID = 1L;

    private Long id;
    /**
     * 预估重量
     */
    private Long communityId;
    /**
     * 预约时间
     */
    private Long wxUser;
    /**
     * 楼栋号
     */
    private String roomNum;
    /**
     * 联系人
     */
    private String linkName;
    /**
     * 电话
     */
    private String phone;
    /**
     * 预约时间
     */
    private Date reserveTime;
    /**
     * 预计价格
     */
    private BigDecimal price;
    /**
     * 完成时间
     */
    private Date overTime;
    private String payInfo;
    /**
     * 实际价格
     */
    private BigDecimal realPrice;
    /**
     * 完成证明
     */
    private String overProve;
    private Integer state;
    /**
     * 备注
     */
    private String remark;
    private String userName;
    private Date createTime;

    private List<RecycleOrder.OrderInfo> info;

    private CommunityVo community;
}
