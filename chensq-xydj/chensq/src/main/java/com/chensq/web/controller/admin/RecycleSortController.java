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
import com.chensq.admin.domain.vo.RecycleSortVo;
import com.chensq.admin.domain.bo.RecycleSortBo;
import com.chensq.admin.service.IRecycleSortService;
import com.chensq.common.core.page.TableDataInfo;

/**
 * 回收分类
 *
 * @author zzx
 * @date 2023-04-19
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/recycleSort")
public class RecycleSortController extends BaseController {

    private final IRecycleSortService iRecycleSortService;

    /**
     * 查询回收分类列表
     */
    @GetMapping("/list")
    public TableDataInfo<RecycleSortVo> list(RecycleSortBo bo, PageQuery pageQuery) {
        return iRecycleSortService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出回收分类列表
     */
    @Log(title = "回收分类", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(RecycleSortBo bo, HttpServletResponse response) {
        List<RecycleSortVo> list = iRecycleSortService.queryList(bo);
        ExcelUtil.exportExcel(list, "回收分类", RecycleSortVo.class, response);
    }

    /**
     * 获取回收分类详细信息
     *
     * @param id 主键
     */
    @GetMapping("/{id}")
    public C<RecycleSortVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return C.ok(iRecycleSortService.queryById(id));
    }

    /**
     * 新增回收分类
     */
    @Log(title = "回收分类", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public C<Void> add(@Validated(AddGroup.class) @RequestBody RecycleSortBo bo) {
        return toAjax(iRecycleSortService.insertByBo(bo));
    }

    /**
     * 修改回收分类
     */
    @Log(title = "回收分类", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public C<Void> edit(@Validated(EditGroup.class) @RequestBody RecycleSortBo bo) {
        return toAjax(iRecycleSortService.updateByBo(bo));
    }

    /**
     * 删除回收分类
     *
     * @param ids 主键串
     */
    @Log(title = "回收分类", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public C<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iRecycleSortService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
