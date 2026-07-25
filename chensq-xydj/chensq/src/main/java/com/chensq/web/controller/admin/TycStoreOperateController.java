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
import com.chensq.admin.domain.vo.TycStoreOperateVo;
import com.chensq.admin.domain.bo.TycStoreOperateBo;
import com.chensq.admin.service.ITycStoreOperateService;
import com.chensq.common.core.page.TableDataInfo;

/**
 * 商户运营
 *
 * @author chensq
 * @date 2023-06-04
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/storeOperate")
public class TycStoreOperateController extends BaseController {

    private final ITycStoreOperateService iTycStoreOperateService;

    /**
     * 查询商户运营列表
     */
    @SaCheckPermission("admin:storeOperate:list")
    @GetMapping("/list")
    public TableDataInfo<TycStoreOperateVo> list(TycStoreOperateBo bo, PageQuery pageQuery) {
        return iTycStoreOperateService.queryPageListAndMatch(bo, pageQuery);
    }

    /**
     * 导出商户运营列表
     */
    @SaCheckPermission("admin:storeOperate:export")
    @Log(title = "商户运营", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(TycStoreOperateBo bo, HttpServletResponse response) {
        List<TycStoreOperateVo> list = iTycStoreOperateService.queryList(bo);
        ExcelUtil.exportExcel(list, "商户运营", TycStoreOperateVo.class, response);
    }

    /**
     * 获取商户运营详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("admin:storeOperate:query")
    @GetMapping("/{id}")
    public C<TycStoreOperateVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return C.ok(iTycStoreOperateService.queryById(id));
    }

    /**
     * 新增商户运营
     */
    @SaCheckPermission("admin:storeOperate:add")
    @Log(title = "商户运营", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public C<Void> add(@Validated(AddGroup.class) @RequestBody TycStoreOperateBo bo) {
        return toAjax(iTycStoreOperateService.insertByBo(bo));
    }

    /**
     * 修改商户运营
     */
    @SaCheckPermission("admin:storeOperate:edit")
    @Log(title = "商户运营", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public C<Void> edit(@Validated(EditGroup.class) @RequestBody TycStoreOperateBo bo) {
        return toAjax(iTycStoreOperateService.updateByBo(bo));
    }

    /**
     * 删除商户运营
     *
     * @param ids 主键串
     */
    @SaCheckPermission("admin:storeOperate:remove")
    @Log(title = "商户运营", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public C<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iTycStoreOperateService.deleteWithValidByIds(Arrays.asList(ids), true));
    }

    /**
     * 获取商户运营详细信息
     *
     * @param id 主键
     */
    @GetMapping("/store/{id}")
    public TableDataInfo<TycStoreOperateVo> getDivideByStoreId(@NotNull(message = "系统错误")
                                        @PathVariable Long id) {
        return TableDataInfo.build(iTycStoreOperateService.queryByStoreId(id));
    }
}
