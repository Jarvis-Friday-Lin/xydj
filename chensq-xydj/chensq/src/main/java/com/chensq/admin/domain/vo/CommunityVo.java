package com.chensq.admin.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.chensq.admin.domain.Community;
import com.chensq.common.annotation.ExcelDictFormat;
import com.chensq.common.convert.ExcelDictConvert;
import lombok.Data;

import java.util.List;
import java.util.Map;


/**
 * 小区视图对象 tyc_community
 *
 * @author zzx
 * @date 2023-04-25
 */
@Data
@ExcelIgnoreUnannotated
public class CommunityVo {

    private static final long serialVersionUID = 1L;

    /**
     * 小区id
     */
    @ExcelProperty(value = "小区id")
    private Long communityId;

    private Long deptId;
    /**
     * 小区名称
     */
    @ExcelProperty(value = "小区名称")
    private String communityName;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private Integer communityState;

    /**
     * 小区经度
     */
    @ExcelProperty(value = "小区经度")
    private String communityLng;

    /**
     * 小区纬度
     */
    @ExcelProperty(value = "小区纬度")
    private String communityLat;

    /**
     * 小区地址
     */
    @ExcelProperty(value = "小区地址")
    private String communityAddress;

    /**
     * 排序
     */
    @ExcelProperty(value = "排序")
    private Long sort;

    private Map<String,String> numObjs;

    private List<Map<String,String>> payList;

    private List<Map<String,String>> linkList;

    private Double distance;
}
