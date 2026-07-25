package com.chensq.admin.domain.bo;

import com.chensq.admin.domain.Community;
import com.chensq.common.core.domain.BaseEntity;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;
import java.util.List;
import java.util.Map;


/**
 * 小区业务对象 tyc_community
 *
 * @author zzx
 * @date 2023-04-25
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class CommunityBo extends BaseEntity {

    /**
     * 小区id
     */
    @NotNull(message = "小区id不能为空", groups = { EditGroup.class })
    private Long communityId;
    private Long deptId;

    /**
     * 小区名称
     */
    @NotBlank(message = "小区名称不能为空", groups = { AddGroup.class })
    private String communityName;

    /**
     * 状态
     */
    private Integer communityState;

    /**
     * 小区经度
     */
    @NotBlank(message = "小区地址有误，请重新选择", groups = { AddGroup.class, EditGroup.class })
    private String communityLng;

    /**
     * 小区纬度
     */
    @NotBlank(message = "小区地址有误，请重新选择", groups = { AddGroup.class, EditGroup.class })
    private String communityLat;

    /**
     * 小区地址
     */
    @NotBlank(message = "小区地址有误，请重新选择", groups = { AddGroup.class, EditGroup.class })
    private String communityAddress;

    /**
     * 排序
     */
    private Long sort;

    private Map<String,String> numObjs;

    private List<Map<String,String>> payList;

    private List<Map<String,String>> linkList;
}
