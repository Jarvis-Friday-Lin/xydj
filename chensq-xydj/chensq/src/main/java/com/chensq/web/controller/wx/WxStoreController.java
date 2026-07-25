package com.chensq.web.controller.wx;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.util.ObjectUtil;
import com.chensq.admin.constant.WxConstant;
import com.chensq.admin.domain.bo.StoreBo;
import com.chensq.admin.domain.bo.TycCategoryBo;
import com.chensq.admin.domain.vo.StoreVo;
import com.chensq.admin.domain.vo.TycCategoryVo;
import com.chensq.admin.service.IStoreService;
import com.chensq.admin.service.ITycCategoryService;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.web.vo.CategoryAndGoodsVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wx/store")
public class WxStoreController {

    private final IStoreService storeService;
    private final ITycCategoryService categoryService;

    /**
     * 查询 商店分类
     *
     * @return
     */
    @SaIgnore
    @Cacheable(cacheNames = "tyc:wx:category#0#3h#0",key = "'categoryList'")
    @GetMapping("/category")
    public TableDataInfo<TycCategoryVo> queryStoreCategories() {
        TycCategoryBo tycCategoryBo = new TycCategoryBo();
        tycCategoryBo.setKeyStr(WxConstant.STORE_CATEGORY_KEY);
        tycCategoryBo.setStatus("0");
        PageQuery pageQuery = new PageQuery();
        pageQuery.setPageNum(1);
        pageQuery.setPageSize(7);
        pageQuery.setOrderByColumn("sort");
        pageQuery.setIsAsc("asc");
        return categoryService.queryPageList(tycCategoryBo, pageQuery);
    }

    /**
     * 查询 商店分类
     *
     * @return
     */
    @SaIgnore
    @GetMapping("/category/{categoryId}")
    public C<TycCategoryVo> getCategoryById(@PathVariable("categoryId")Long categoryId) {
        return C.ok(categoryService.queryById(categoryId));
    }

    /**
     * 查询 商店列表
     *
     * @return
     */
    @SaIgnore
    @GetMapping
    public C<Map<String, Object>> store(StoreBo storeBo, PageQuery pageQuery) {
        Map<String, Object> result = new HashMap<>();
        TableDataInfo<StoreVo> storeTable;
        if (ObjectUtil.isNotNull(storeBo.getCategoryId())) {
            storeTable = storeService.queryPageList(storeBo, pageQuery);
        } else {
            storeBo.setCommunityId(null);
            List<Long> categoryIds = new ArrayList<>();
            categoryIds.add(17L);
            categoryIds.add(19L);
            storeTable = storeService.queryPageListIgnore(storeBo, pageQuery, categoryIds);
        }
        result.put("rows", storeTable.getRows());
        result.put("total", storeTable.getTotal());
        return C.ok(result);
    }

    /**
     * 查询商店详情
     *
     * @param id
     */
    @GetMapping("/{id}")
    public C<StoreVo> store(@PathVariable("id") Long id) {
        return C.ok(storeService.queryById(id));
    }


}
