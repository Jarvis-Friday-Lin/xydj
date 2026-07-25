package com.chensq.web.controller.wx;

import com.chensq.admin.constant.WxConstant;
import com.chensq.admin.domain.bo.TycCategoryBo;
import com.chensq.admin.domain.vo.GoodsVo;
import com.chensq.admin.service.IGoodsService;
import com.chensq.admin.service.ITycCategoryService;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.web.vo.CategoryAndGoodsVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;
import java.util.List;

@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wx/goods")
public class WxGoodsController {

    private final IGoodsService goodsService;
    private final ITycCategoryService categoryService;

    /**
     * 商品列表
     *
     * @param storeId
     * @return 带商品的分类列表
     */
    @GetMapping("/store/{storeId}")
    public TableDataInfo<CategoryAndGoodsVo> goodsListByStoreId(@NotNull @PathVariable Long storeId) {
        TycCategoryBo categoryBo = new TycCategoryBo();
        //根据id拼接 分类查询
        categoryBo.setKeyStr(WxConstant.GOODS_CATEGORY_KEY + storeId);
        //分类状态 为启用
        categoryBo.setStatus("0");
        List<CategoryAndGoodsVo> goodsVos = categoryService.listGoodsAndCategory(categoryBo);
        return TableDataInfo.build(goodsVos);
    }

    /**
     * 查询商品
     */
    @GetMapping("/{goodsId}")
    public C<GoodsVo> getGoods(@NotNull @PathVariable Long goodsId) {
        return C.ok(goodsService.queryGoodsById(goodsId));
    }
}
