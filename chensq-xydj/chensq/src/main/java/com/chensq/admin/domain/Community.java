package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;


/**
 * 小区对象 tyc_community
 *
 * @author zzx
 * @date 2023-04-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "tyc_community",autoResultMap = true)
public class Community extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 小区id
     */
    @TableId(value = "community_id")
    private Long communityId;
    private Long deptId;
    /**
     * 小区名称
     */
    private String communityName;
    /**
     * 状态
     */
    private Integer communityState;
    /**
     * 小区经度
     */
    private String communityLng;
    /**
     * 小区纬度
     */
    private String communityLat;
    /**
     * 小区地址
     */
    private String communityAddress;

    /**
     * 排序
     */
    private Long sort;

    @TableField(typeHandler = JacksonTypeHandler.class, value = "num_json")
    private Map<String,String> numObjs;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String,String>> payList;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String,String>> linkList;
}
