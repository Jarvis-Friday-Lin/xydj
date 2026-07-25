package com.chensq.admin.domain.vo;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.chensq.admin.domain.RecycleOrder;
import lombok.Data;


/**
 * 回收下单视图对象 tyc_recycle_order
 *
 * @author zzx
 * @date 2023-04-19
 */
@Data
@ExcelIgnoreUnannotated
public class RecycleOrderVo {

    private static final long serialVersionUID = 1L;

    private Long id;
    /**
     * 预估重量
     */
    private Long communityId;
    /**
     * 预约时间
     */
    private Long wxUser;
    /**
     * 楼栋号
     */
    private String roomNum;
    /**
     * 联系人
     */
    private String linkName;
    /**
     * 电话
     */
    private String phone;
    /**
     * 预约时间
     */
    private Date reserveTime;
    /**
     * 预计价格
     */
    private BigDecimal price;
    /**
     * 完成时间
     */
    private Date overTime;
    private String payInfo;
    /**
     * 实际价格
     */
    private BigDecimal realPrice;
    /**
     * 完成证明
     */
    private String overProve;
    private Integer state;
    /**
     * 备注
     */
    private String remark;
    private Long userId;
    private String userName;
    private Date createTime;
    private Date updateTime;
    private String updateBy;

    private List<RecycleOrder.OrderInfo> info;

}
