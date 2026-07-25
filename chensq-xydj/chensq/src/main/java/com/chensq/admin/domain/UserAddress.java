package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 用户地址对象 tyc_user_address
 *
 * @author chensq
 * @date 2023-04-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tyc_user_address")
public class UserAddress extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     *
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 用户_id
     */
    private Long userId;

    /**
     * 小区id
     */
    private Long communityId;
    /**
     * 联系人
     */
    private String linkName;
    /**
     * 手机号
     */
    private String phone;
    /**
     * 性别
     */
    private String sex;
    /**
     * 详细地址
     */
    private String address;
    /**
     * 地址名称
     */
    private String addressName;
    /**
     * 门牌号
     */
    private String zoneName;
    /**
     * 地址标签
     */
    private String type;
    /**
     * 纬度
     */
    private BigDecimal latitude;
    /**
     * 经度
     */
    private BigDecimal lonitude;

}
