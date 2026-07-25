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
import com.chensq.admin.domain.vo.HouseRegisterVo;
import com.chensq.admin.domain.bo.HouseRegisterBo;
import com.chensq.admin.service.IHouseRegisterService;
import com.chensq.common.core.page.TableDataInfo;

/**
 * 房屋登记
 *
 * @author zzx
 * @date 2023-04-20
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/houseRegister")
public class HouseRegisterController extends BaseController {

    private final IHouseRegisterService iHouseRegisterService;

    /**
     * 查询房屋登记列表
     */
    @SaCheckPermission("admin:houseRegister:list")
    @GetMapping("/list")
    public TableDataInfo<HouseRegisterVo> list(HouseRegisterBo bo, PageQuery pageQuery) {
        return iHouseRegisterService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出房屋登记列表
     */
    @SaCheckPermission("admin:houseRegister:export")
    @Log(title = "房屋登记", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HouseRegisterBo bo, HttpServletResponse response) {
        List<HouseRegisterVo> list = iHouseRegisterService.queryList(bo);
        ExcelUtil.exportExcel(list, "房屋登记", HouseRegisterVo.class, response);
    }

    /**
     * 获取房屋登记详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("admin:houseRegister:query")
    @GetMapping("/{id}")
    public C<HouseRegisterVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return C.ok(iHouseRegisterService.queryById(id));
    }

    /**
     * 新增房屋登记
     */
    @SaCheckPermission("admin:houseRegister:add")
    @Log(title = "房屋登记", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public C<Void> add(@Validated(AddGroup.class) @RequestBody HouseRegisterBo bo) {
        return toAjax(iHouseRegisterService.insertByBo(bo));
    }

    /**
     * 修改房屋登记
     */
    @SaCheckPermission("admin:houseRegister:edit")
    @Log(title = "房屋登记", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public C<Void> edit(@Validated(EditGroup.class) @RequestBody HouseRegisterBo bo) {
        return toAjax(iHouseRegisterService.updateByBo(bo));
    }

    /**
     * 删除房屋登记
     *
     * @param ids 主键串
     */
    @SaCheckPermission("admin:houseRegister:remove")
    @Log(title = "房屋登记", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public C<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iHouseRegisterService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
