package com.chensq.web.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.chensq.admin.domain.vo.GoodsVo;
import lombok.Data;

import java.util.List;

/**
 * 分类商品 vo
 *
 * @author chensq
 * @date 2023-04-20
 */
@Data
public class CategoryAndGoodsVo {
    private static final long serialVersionUID = 1L;

    private Long id;
    /**
     * 分类名称
     */
    private String name;
    /**
     * 购物车中改分类的数量
     */
    private int cartNumber;

    private List<GoodsVo> goodsList;

}
