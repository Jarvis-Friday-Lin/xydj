package com.chensq.admin.domain.bo;

import com.chensq.common.core.domain.BaseEntity;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.math.BigDecimal;

/**
 * 用户地址业务对象 tyc_user_address
 *
 * @author chensq
 * @date 2023-04-20
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class UserAddressBo extends BaseEntity {

    /**
     *
     */
    @NotNull(message = "不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 用户_id
     */
    private Long userId;

    private Long communityId;

    /**
     * 联系人
     */
    @NotBlank(message = "联系人不能为空", groups = { AddGroup.class, EditGroup.class })
    private String linkName;

    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空", groups = { AddGroup.class, EditGroup.class })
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
    @NotBlank(message = "地址名称不能为空", groups = { AddGroup.class, EditGroup.class })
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
