package com.chensq.web.controller.admin;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Arrays;

import cn.hutool.core.collection.CollUtil;
import com.chensq.admin.domain.TycPayment;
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
import com.chensq.common.core.validate.EditGroup;
import com.chensq.common.enums.BusinessType;
import com.chensq.common.utils.poi.ExcelUtil;
import com.chensq.admin.service.ITycPaymentService;
import com.chensq.common.core.page.TableDataInfo;

/**
 * 物业缴费
 *
 * @author chensq
 * @date 2024-01-25
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/payment")
public class TycPaymentController extends BaseController {

    private final ITycPaymentService iTycPaymentService;

    /**
     * 查询物业缴费列表
     */
    @SaCheckPermission("system:payment:list")
    @GetMapping("/list")
    public TableDataInfo<TycPayment> list(TycPayment bo, PageQuery pageQuery) {
        return iTycPaymentService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("system:payment:list")
    @GetMapping("/list2")
    public TableDataInfo<TycPayment> list2(TycPayment bo, PageQuery pageQuery) {
        return iTycPaymentService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出物业缴费列表
     */
    @SaCheckPermission("system:payment:export")
    @Log(title = "物业缴费", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(TycPayment bo, HttpServletResponse response) {
        List<TycPayment> list = iTycPaymentService.queryList(bo);
        ExcelUtil.exportExcel(list, "物业缴费", TycPayment.class, response);
    }

    /**
     * 获取物业缴费详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("system:payment:query")
    @GetMapping("/{id}")
    public C<TycPayment> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return C.ok(iTycPaymentService.queryById(id));
    }



    /**
     * 修改物业缴费
     */
    @SaCheckPermission("system:payment:edit")
    @Log(title = "物业缴费", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public C<Void> edit(@Validated(EditGroup.class) @RequestBody TycPayment bo) {
        return toAjax(iTycPaymentService.updateByBo(bo));
    }

    /**
     * 删除物业缴费
     *
     * @param ids 主键串
     */
    @SaCheckPermission("system:payment:remove")
    @Log(title = "物业缴费", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public C<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iTycPaymentService.deleteWithValidByIds(Arrays.asList(ids), true));
    }


    @GetMapping("/select/{userId}")
    public C<TycPayment> byUserId(@PathVariable("userId") Long userId) {
        return C.ok(iTycPaymentService.byUserId(userId, LocalDateTime.now().getYear()));
    }
    @RepeatSubmit()
    @PostMapping("/record")
    public C<Void> addRecord(@RequestBody TycPayment bo) {
        if (bo.getUserId() == null || CollUtil.isEmpty(bo.getRecord())){
            return C.fail();
        }
        return toAjax(iTycPaymentService.addRecord(bo));
    }
    @GetMapping("/record/del/{id}")
    public C<Void> removeRecord(@PathVariable String id, Long userId) {
        if (id == null || userId == null){
            return C.fail();
        }
        return toAjax(iTycPaymentService.delRecords(userId,id,LocalDateTime.now().getYear()));
    }

}
