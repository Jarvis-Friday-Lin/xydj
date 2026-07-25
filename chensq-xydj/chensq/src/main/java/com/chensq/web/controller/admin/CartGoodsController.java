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
import com.chensq.admin.domain.vo.CartGoodsVo;
import com.chensq.admin.domain.bo.CartGoodsBo;
import com.chensq.admin.service.ICartGoodsService;
import com.chensq.common.core.page.TableDataInfo;

/**
 * 购物车
 *
 * @author chensq
 * @date 2023-04-20
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/cart")
public class CartGoodsController extends BaseController {

    private final ICartGoodsService iCartGoodsService;

    /**
     * 查询购物车列表
     */
    @SaCheckPermission("admin:cart:list")
    @GetMapping("/list")
    public TableDataInfo<CartGoodsVo> list(CartGoodsBo bo, PageQuery pageQuery) {
        return iCartGoodsService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出购物车列表
     */
    @SaCheckPermission("admin:cart:export")
    @Log(title = "购物车", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(CartGoodsBo bo, HttpServletResponse response) {
        List<CartGoodsVo> list = iCartGoodsService.queryList(bo);
        ExcelUtil.exportExcel(list, "购物车", CartGoodsVo.class, response);
    }

    /**
     * 获取购物车详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("admin:cart:query")
    @GetMapping("/{id}")
    public C<CartGoodsVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return C.ok(iCartGoodsService.queryById(id));
    }

    /**
     * 新增购物车
     */
    @SaCheckPermission("admin:cart:add")
    @Log(title = "购物车", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public C<Void> add(@Validated(AddGroup.class) @RequestBody CartGoodsBo bo) {
        return toAjax(iCartGoodsService.insertByBo(bo));
    }

    /**
     * 修改购物车
     */
    @SaCheckPermission("admin:cart:edit")
    @Log(title = "购物车", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public C<Void> edit(@Validated(EditGroup.class) @RequestBody CartGoodsBo bo) {
        return toAjax(iCartGoodsService.updateByBo(bo));
    }

    /**
     * 删除购物车
     *
     * @param ids 主键串
     */
    @SaCheckPermission("admin:cart:remove")
    @Log(title = "购物车", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public C<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iCartGoodsService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
