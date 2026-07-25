package com.chensq.admin.domain.bo;

import com.chensq.common.core.domain.BaseEntity;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.math.BigDecimal;

/**
 * 回收分类业务对象 tyc_recycle_sort
 *
 * @author zzx
 * @date 2023-04-19
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class RecycleSortBo extends BaseEntity {

    /**
     * 序号
     */
    @NotNull(message = "序号不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 分类名称
     */
    @NotBlank(message = "分类名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String classifyName;

    /**
     * 分类图标
     */
    @NotBlank(message = "分类图标不能为空", groups = { AddGroup.class, EditGroup.class })
    private String classifyIcon;

    /**
     * 分类排序
     */
    @NotBlank(message = "分类排序不能为空", groups = { AddGroup.class, EditGroup.class })
    private String calssifySort;

    /**
     * 分类价格
     */
    @NotNull(message = "分类价格不能为空", groups = { AddGroup.class, EditGroup.class })
    private BigDecimal price;

    /**
     * 单位
     */
    private String unit;

    /**
     * 备注
     */
    private String remark;


}
