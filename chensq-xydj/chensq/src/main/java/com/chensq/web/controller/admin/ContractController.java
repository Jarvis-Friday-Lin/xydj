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
import com.chensq.admin.domain.vo.ContractVo;
import com.chensq.admin.domain.bo.ContractBo;
import com.chensq.admin.service.IContractService;
import com.chensq.common.core.page.TableDataInfo;

/**
 * 合同管理
 *
 * @author zzx
 * @date 2023-05-18
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/contract")
public class ContractController extends BaseController {

    private final IContractService iContractService;

    /**
     * 查询合同管理列表
     */
    @SaCheckPermission("admin:contract:list")
    @GetMapping("/list")
    public TableDataInfo<ContractVo> list(ContractBo bo, PageQuery pageQuery) {
        return iContractService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出合同管理列表
     */
    @SaCheckPermission("admin:contract:export")
    @Log(title = "合同管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ContractBo bo, HttpServletResponse response) {
        List<ContractVo> list = iContractService.queryList(bo);
        ExcelUtil.exportExcel(list, "合同管理", ContractVo.class, response);
    }

    /**
     * 获取合同管理详细信息
     *
     * @param contractId 主键
     */
    @SaCheckPermission("admin:contract:query")
    @GetMapping("/{contractId}")
    public C<ContractVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long contractId) {
        return C.ok(iContractService.queryById(contractId));
    }

    /**
     * 新增合同管理
     */
    @SaCheckPermission("admin:contract:add")
    @Log(title = "合同管理", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public C<Void> add(@Validated(AddGroup.class) @RequestBody ContractBo bo) {
        return toAjax(iContractService.insertByBo(bo));
    }

    /**
     * 修改合同管理
     */
    @SaCheckPermission("admin:contract:edit")
    @Log(title = "合同管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public C<Void> edit(@Validated(EditGroup.class) @RequestBody ContractBo bo) {
        return toAjax(iContractService.updateByBo(bo));
    }

    /**
     * 删除合同管理
     *
     * @param contractIds 主键串
     */
    @SaCheckPermission("admin:contract:remove")
    @Log(title = "合同管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{contractIds}")
    public C<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] contractIds) {
        return toAjax(iContractService.deleteWithValidByIds(Arrays.asList(contractIds), true));
    }
}
