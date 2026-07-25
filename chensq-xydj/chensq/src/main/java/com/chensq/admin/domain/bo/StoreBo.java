package com.chensq.admin.domain.bo;

import com.chensq.admin.domain.Store;
import com.chensq.admin.domain.co.FileList;
import com.chensq.admin.domain.co.StorePrint;
import com.chensq.common.core.domain.BaseEntity;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 商户业务对象 tyc_store
 *
 * @author chensq
 * @date 2023-04-20
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class StoreBo extends BaseEntity {

    /**
     * 商户id
     */
    @NotNull(message = "id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 分类id
     */
    @NotNull(message = "分类不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long categoryId;

    private Long deptId;

    private Long communityId;

    /**
     * 商户名称
     */
    @NotBlank(message = "商户名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String storeName;

    /**
     * 商户照片
     */
    private String storeImg;

    /**
     * 商户概述
     */
    @NotBlank(message = "商户概述不能为空", groups = { AddGroup.class, EditGroup.class })
    private String storeDescription;

    /**
     * 商户电话
     */
    @NotBlank(message = "商户电话不能为空", groups = { AddGroup.class, EditGroup.class })
    private String phone;

    /**
     * 备注
     */
    private String remark;

    /**
     * 详细地址
     */
    @NotBlank(message = "详细地址不能为空", groups = { AddGroup.class, EditGroup.class })
    private String address;

    /**
     * 地址名称
     */
    @NotBlank(message = "地址名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String addressName;

    /**
     * 纬度
     */
    @NotNull(message = "纬度不能为空", groups = { AddGroup.class, EditGroup.class })
    private BigDecimal latitude;

    /**
     * 经度
     */
    @NotNull(message = "经度不能为空", groups = { AddGroup.class, EditGroup.class })
    private BigDecimal lonitude;

    private List<FileList> file;
    private List<StorePrint> printData;

}
