package com.chensq.web.controller.admin;

import java.util.List;
import java.util.Arrays;

import cn.dev33.satoken.annotation.SaMode;
import com.chensq.admin.domain.RecycleOrder;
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
import com.chensq.admin.domain.vo.RecycleOrderVo;
import com.chensq.admin.service.IRecycleOrderService;
import com.chensq.common.core.page.TableDataInfo;

/**
 * 回收下单
 *
 * @author zzx
 * @date 2023-04-19
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/recycleOrder")
public class RecycleOrderController extends BaseController {

    private final IRecycleOrderService iRecycleOrderService;

    /**
     * 查询回收下单列表
     */
    @GetMapping("/list")
    public TableDataInfo<RecycleOrderVo> list(RecycleOrder bo, PageQuery pageQuery) {
        return iRecycleOrderService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出回收下单列表
     */
    @SaCheckPermission("admin:recycleOrder:export")
    @Log(title = "回收下单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(RecycleOrder bo, HttpServletResponse response) {
        List<RecycleOrderVo> list = iRecycleOrderService.queryList(bo);
        ExcelUtil.exportExcel(list, "回收下单", RecycleOrderVo.class, response);
    }

    /**
     * 获取回收下单详细信息
     *
     * @param id 主键
     */
    @GetMapping("/{id}")
    public C<RecycleOrderVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return C.ok(iRecycleOrderService.queryById(id));
    }

    /**
     * 新增回收下单
     */
    @SaCheckPermission("admin:recycleOrder:add")
    @Log(title = "回收下单", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public C<Void> add(@Validated(AddGroup.class) @RequestBody RecycleOrder bo) {
        return toAjax(iRecycleOrderService.insertByBo(bo));
    }

    /**
     * 修改回收下单
     */
    @SaCheckPermission(value = {"admin:recycleOrder:edit","admin:recycleOrder:recycle","admin:recycleOrder:over"},mode = SaMode.OR)
    @Log(title = "回收下单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public C<Void> edit(@Validated(EditGroup.class) @RequestBody RecycleOrder bo) {
        return toAjax(iRecycleOrderService.updateByBo(bo));
    }

    /**
     * 删除回收下单
     *
     * @param ids 主键串
     */
    @SaCheckPermission("admin:recycleOrder:remove")
    @Log(title = "回收下单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public C<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iRecycleOrderService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
