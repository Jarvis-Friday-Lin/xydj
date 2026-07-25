package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.chensq.admin.domain.co.FileList;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;


/**
 * 合同管理对象 tyc_contract
 *
 * @author zzx
 * @date 2023-05-18
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "tyc_contract",autoResultMap = true)
public class Contract extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 合同id
     */
    @TableId(value = "contract_id")
    private Long contractId;
    /**
     * 合同名称
     */
    private String contractName;
    /**
     * 合同文件
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<FileList> file;
    /**
     * 排序
     */
    private Long sort;
    /**
     * 状态
     */
    private String status;

}
