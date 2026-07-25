package com.chensq.admin.domain.bo;

import com.chensq.common.core.domain.BaseEntity;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;


/**
 * 用户购物车业务对象 tyc_user_cart
 *
 * @author chensq
 * @date 2023-04-20
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class UserCartBo extends BaseEntity {

    /**
     * Id
     */
    @NotNull(message = "Id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * stroe_id
     */
    @NotNull(message = "stroe_id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long storeId;

    /**
     * user_id
     */
    @NotNull(message = "user_id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long userId;

    /**
     * 状态
     */
    @NotBlank(message = "状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private String status;


}
