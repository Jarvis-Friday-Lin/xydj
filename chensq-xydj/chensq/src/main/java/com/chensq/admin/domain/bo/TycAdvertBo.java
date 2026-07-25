package com.chensq.admin.domain.bo;

import com.chensq.common.core.domain.BaseEntity;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;


/**
 * 广告业务对象 tyc_advert
 *
 * @author chensq
 * @date 2023-05-30
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class TycAdvertBo extends BaseEntity {

    /**
     * 广告id
     */
    private Long id;

    /**
     * 广告key
     */
    @NotBlank(message = "广告key不能为空", groups = { AddGroup.class, EditGroup.class })
    private String keyStr;

    /**
     * 图片名称
     */
    private String imgName;

    /**
     * 图片地址
     */
    @NotBlank(message = "图片地址不能为空", groups = { AddGroup.class, EditGroup.class })
    private String imgUrl;

    /**
     * 链接地址
     */
    private String link;

    /**
     * 状态
     */
    private String status;

    /**
     * 排序
     */
    private Long sort;

    /**
     * 备注
     */
    private String remark;


}
