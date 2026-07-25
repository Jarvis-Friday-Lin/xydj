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
import com.chensq.admin.domain.vo.TycCategoryVo;
import com.chensq.admin.domain.bo.TycCategoryBo;
import com.chensq.admin.service.ITycCategoryService;
import com.chensq.common.core.page.TableDataInfo;

/**
 * 分类
 *
 * @author chensq
 * @date 2023-04-20
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/tycCategory")
public class TycCategoryController extends BaseController {

    private final ITycCategoryService iTycCategoryService;

    /**
     * 查询分类列表
     */
//    @SaCheckPermission("admin:tycCategory:list")
    @GetMapping("/list")
    public TableDataInfo<TycCategoryVo> list(TycCategoryBo bo, PageQuery pageQuery) {
        return iTycCategoryService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出分类列表
     */
    @SaCheckPermission("admin:tycCategory:export")
    @Log(title = "分类", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(TycCategoryBo bo, HttpServletResponse response) {
        List<TycCategoryVo> list = iTycCategoryService.queryList(bo);
        ExcelUtil.exportExcel(list, "分类", TycCategoryVo.class, response);
    }

    /**
     * 获取分类详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("admin:tycCategory:query")
    @GetMapping("/{id}")
    public C<TycCategoryVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return C.ok(iTycCategoryService.queryById(id));
    }

    /**
     * 新增分类
     */
    @SaCheckPermission("admin:tycCategory:add")
    @Log(title = "分类", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public C<Void> add(@Validated(AddGroup.class) @RequestBody TycCategoryBo bo) {
        return toAjax(iTycCategoryService.insertByBo(bo));
    }

    /**
     * 修改分类
     */
    @SaCheckPermission("admin:tycCategory:edit")
    @Log(title = "分类", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public C<Void> edit(@Validated(EditGroup.class) @RequestBody TycCategoryBo bo) {
        return toAjax(iTycCategoryService.updateByBo(bo));
    }

    /**
     * 删除分类
     *
     * @param ids 主键串
     */
    @SaCheckPermission("admin:tycCategory:remove")
    @Log(title = "分类", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public C<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iTycCategoryService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
