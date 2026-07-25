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
import com.chensq.admin.domain.vo.TycAdvertVo;
import com.chensq.admin.domain.bo.TycAdvertBo;
import com.chensq.admin.service.ITycAdvertService;
import com.chensq.common.core.page.TableDataInfo;

/**
 * 广告
 *
 * @author chensq
 * @date 2023-05-30
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/advert")
public class TycAdvertController extends BaseController {

    private final ITycAdvertService iTycAdvertService;

    /**
     * 查询广告列表
     */
//    @SaCheckPermission("admin:advert:list")
    @GetMapping("/list")
    public TableDataInfo<TycAdvertVo> list(TycAdvertBo bo, PageQuery pageQuery) {
        return iTycAdvertService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出广告列表
     */
    @SaCheckPermission("admin:advert:export")
    @Log(title = "广告", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(TycAdvertBo bo, HttpServletResponse response) {
        List<TycAdvertVo> list = iTycAdvertService.queryList(bo);
        ExcelUtil.exportExcel(list, "广告", TycAdvertVo.class, response);
    }

    /**
     * 获取广告详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("admin:advert:query")
    @GetMapping("/{id}")
    public C<TycAdvertVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return C.ok(iTycAdvertService.queryById(id));
    }

    /**
     * 新增广告
     */
    @SaCheckPermission("admin:advert:add")
    @Log(title = "广告", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public C<Void> add(@Validated(AddGroup.class) @RequestBody TycAdvertBo bo) {
        return toAjax(iTycAdvertService.insertByBo(bo));
    }

    /**
     * 修改广告
     */
    @SaCheckPermission("admin:advert:edit")
    @Log(title = "广告", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public C<Void> edit(@Validated(EditGroup.class) @RequestBody TycAdvertBo bo) {
        return toAjax(iTycAdvertService.updateByBo(bo));
    }

    /**
     * 删除广告
     *
     * @param ids 主键串
     */
    @SaCheckPermission("admin:advert:remove")
    @Log(title = "广告", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public C<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iTycAdvertService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
