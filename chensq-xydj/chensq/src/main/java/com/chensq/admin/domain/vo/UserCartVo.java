package com.chensq.admin.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.chensq.common.annotation.ExcelDictFormat;
import com.chensq.common.convert.ExcelDictConvert;
import lombok.Data;


/**
 * 用户购物车视图对象 tyc_user_cart
 *
 * @author chensq
 * @date 2023-04-20
 */
@Data
@ExcelIgnoreUnannotated
public class UserCartVo {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @ExcelProperty(value = "Id")
    private Long id;

    /**
     * stroe_id
     */
    @ExcelProperty(value = "stroe_id")
    private Long storeId;

    /**
     * user_id
     */
    @ExcelProperty(value = "user_id")
    private Long userId;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private String status;


}
