package com.chensq.admin.domain.bo;

import com.chensq.common.core.domain.BaseEntity;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 分类业务对象 tyc_category
 *
 * @author chensq
 * @date 2023-04-20
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class TycCategoryBo extends BaseEntity {

    /**
     * 分类id
     */
    @NotNull(message = "分类id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * key
     */
    @NotBlank(message = "key不能为空，请联系管理", groups = { AddGroup.class, EditGroup.class })
    private String keyStr;

    /**
     * value
     */
    @NotBlank(message = "value不能为空", groups = { AddGroup.class, EditGroup.class })
    private String valueStr;

    /**
     * 状态
     */
    private String status;

    /**
     * 备注
     */
    private String remark;


    /**
     * 图片
     */
    private String img;

    private Integer sort;
}
