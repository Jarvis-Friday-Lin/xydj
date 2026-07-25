package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 广告对象 tyc_advert
 *
 * @author chensq
 * @date 2023-05-30
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tyc_advert")
public class TycAdvert extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 广告id
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 广告key
     */
    private String keyStr;
    /**
     * 图片名称
     */
    private String imgName;
    /**
     * 图片地址
     */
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
