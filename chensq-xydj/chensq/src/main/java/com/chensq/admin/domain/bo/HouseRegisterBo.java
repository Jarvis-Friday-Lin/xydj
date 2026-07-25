package com.chensq.admin.domain.bo;

import com.chensq.common.core.domain.BaseEntity;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 房屋登记业务对象 tyc_house_register
 *
 * @author zzx
 * @date 2023-04-20
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class HouseRegisterBo extends BaseEntity {

    /**
     *
     */
    @NotNull(message = "id不能为空", groups = { EditGroup.class })
    private Long id;

    private Long userId;

    private Long communityId;

    /**
     * 小区名称
     */
    private String homeName;

    /**
     * 房间号
     */
    @NotNull(message = "房间号不能为空", groups = { AddGroup.class})
    private String homeNum;

    /**
     * 业主姓名
     */
    @NotBlank(message = "业主姓名不能为空", groups = { AddGroup.class})
    private String ownerName;

    /**
     * 电话
     */
    @NotBlank(message = "电话不能为空", groups = { AddGroup.class})
    private String phone;

    /**
     * 日期
     */
    private String date;

    /**
     * 状态
     */
    private Integer status;
    private String img;

    /**
     * 备注
     */
    private String remark;

    /**
     * 原因
     */
    private String reason;


}
