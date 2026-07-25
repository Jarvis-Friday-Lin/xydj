package com.chensq.admin.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.chensq.admin.domain.Store;
import com.chensq.admin.domain.co.FileList;
import com.chensq.common.annotation.ExcelDictFormat;
import com.chensq.common.convert.ExcelDictConvert;
import lombok.Data;

import java.util.List;


/**
 * 合同管理视图对象 tyc_contract
 *
 * @author zzx
 * @date 2023-05-18
 */
@Data
@ExcelIgnoreUnannotated
public class ContractVo {

    private static final long serialVersionUID = 1L;

    /**
     * 合同id
     */
    @ExcelProperty(value = "合同id")
    private Long contractId;

    /**
     * 合同名称
     */
    @ExcelProperty(value = "合同名称")
    private String contractName;

    /**
     * 合同类型
     */
    private List<FileList> file;

    /**
     * 排序
     */
    @ExcelProperty(value = "排序")
    private Long sort;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private String status;


}
