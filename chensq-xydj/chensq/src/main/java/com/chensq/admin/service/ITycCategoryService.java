package com.chensq.admin.service;

import com.chensq.admin.domain.TycCategory;
import com.chensq.admin.domain.bo.GoodsBo;
import com.chensq.admin.domain.vo.GoodsVo;
import com.chensq.admin.domain.vo.TycCategoryVo;
import com.chensq.admin.domain.bo.TycCategoryBo;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.web.vo.CategoryAndGoodsVo;

import java.util.Collection;
import java.util.List;

/**
 * 分类Service接口
 *
 * @author chensq
 * @date 2023-04-20
 */
public interface ITycCategoryService {

    /**
     * 查询分类
     */
    TycCategoryVo queryById(Long id);

    /**
     * 查询分类列表
     */
    TableDataInfo<TycCategoryVo> queryPageList(TycCategoryBo bo, PageQuery pageQuery);

    /**
     * 查询分类列表
     */
    List<TycCategoryVo> queryList(TycCategoryBo bo);

    /**
     * 新增分类
     */
    Boolean insertByBo(TycCategoryBo bo);

    /**
     * 修改分类
     */
    Boolean updateByBo(TycCategoryBo bo);

    /**
     * 校验并批量删除分类信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<CategoryAndGoodsVo> listGoodsAndCategory(TycCategoryBo goodsBo);
}
