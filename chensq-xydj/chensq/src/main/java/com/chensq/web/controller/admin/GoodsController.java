package com.chensq.web.controller.admin;

import java.util.List;
import java.util.Arrays;

import lombok.RequiredArgsConstructor;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import com.chensq.common.annotation.RepeatSubmit;
import com.chensq.common.annotation.Log;
import com.chensq.common.core.controller.BaseController;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.core.validate.EditGroup;
import com.chensq.common.enums.BusinessType;
import com.chensq.common.utils.poi.ExcelUtil;
import com.chensq.admin.domain.vo.GoodsVo;
import com.chensq.admin.domain.bo.GoodsBo;
import com.chensq.admin.service.IGoodsService;
import com.chensq.common.core.page.TableDataInfo;

/**
 * 商品
 *
 * @author chensq
 * @date 2023-04-20
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/goods")
public class GoodsController extends BaseController {

    private final IGoodsService iGoodsService;

    /**
     * 查询商品列表
     */
//    @SaCheckPermission("admin:goods:list")
    @GetMapping("/list")
    public TableDataInfo<GoodsVo> list(GoodsBo bo, PageQuery pageQuery) {
        return iGoodsService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出商品列表
     */
    @SaCheckPermission("admin:goods:export")
    @Log(title = "商品", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(GoodsBo bo, HttpServletResponse response) {
        List<GoodsVo> list = iGoodsService.queryList(bo);
        ExcelUtil.exportExcel(list, "商品", GoodsVo.class, response);
    }

    /**
     * 获取商品详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("admin:goods:query")
    @GetMapping("/{id}")
    public C<GoodsVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return C.ok(iGoodsService.queryGoodsById(id));
    }

    /**
     * 新增商品
     */
    @SaCheckPermission("admin:goods:add")
    @Log(title = "商品", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public C<Void> add(@Validated(AddGroup.class) @RequestBody GoodsBo bo) {
        return toAjax(iGoodsService.insertOrUpdateGoodsByBo(bo));
    }
//    public C<Void> add(@Validated(AddGroup.class) @RequestBody GoodsBo bo) {
//        return toAjax(iGoodsService.insertByBo(bo));
//    }

    /**
     * 修改商品
     */
    @SaCheckPermission("admin:goods:edit")
    @Log(title = "商品", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public C<Void> edit(@Validated(EditGroup.class) @RequestBody GoodsBo bo) {
        return toAjax(iGoodsService.insertOrUpdateGoodsByBo(bo));
    }

    /**
     * 删除商品
     *
     * @param ids 主键串
     */
    @SaCheckPermission("admin:goods:remove")
    @Log(title = "商品", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public C<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iGoodsService.deleteWithValidByIds(Arrays.asList(ids), true));
    }

    /**
     * 修改商品
     */
    @SaCheckPermission("admin:goods:edit")
    @Log(title = "商品", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/changeStatus")
    public C<Void> changeStatus(@RequestBody GoodsBo bo) {
        return toAjax(iGoodsService.updateByBo(bo));
    }
}
