package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.chensq.common.core.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 回收下单对象 tyc_recycle_order
 *
 * @author zzx
 * @date 2023-04-19
 */
@Data
@TableName(value = "tyc_recycle_order",autoResultMap = true)
public class RecycleOrder{

    private static final long serialVersionUID=1L;

    /**
     * 序号
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 预估重量
     */
    private Long communityId;
    /**
     * 微信用户id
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
    @TableField(exist = false)
    private List<Integer> states;
    private Integer state;
    /**
     * 备注
     */
    private String remark;
    private Long userId;
    private String userName;
    private Date createTime;
    private Date updateTime;
    private String updateBy;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<OrderInfo> info;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderInfo{
        private Long sortId;
        private String name;
        private String width;
        private String realWidth;
        private String img;
    }
}
