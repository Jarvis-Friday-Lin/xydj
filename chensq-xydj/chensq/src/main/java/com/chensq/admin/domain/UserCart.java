package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 用户购物车对象 tyc_user_cart
 *
 * @author chensq
 * @date 2023-04-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tyc_user_cart")
public class UserCart extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * Id
     */
    @TableId(value = "id")
    private Long id;
    /**
     * stroe_id
     */
    private Long storeId;
    /**
     * user_id
     */
    private Long userId;
    /**
     * 状态
     */
    private String status;

}
