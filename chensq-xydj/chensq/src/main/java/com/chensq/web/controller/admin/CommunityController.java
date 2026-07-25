package com.chensq.web.controller.admin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Arrays;

import cn.hutool.core.collection.CollUtil;
import com.chensq.common.helper.LoginHelper;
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
import com.chensq.admin.domain.vo.CommunityVo;
import com.chensq.admin.domain.bo.CommunityBo;
import com.chensq.admin.service.ICommunityService;
import com.chensq.common.core.page.TableDataInfo;

/**
 * 小区
 *
 * @author zzx
 * @date 2023-04-25
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/community")
public class CommunityController extends BaseController {

    private final ICommunityService iCommunityService;

    /**
     * 查询小区列表
     */
//    @SaCheckPermission("admin:community:list")
    @GetMapping("/list")
    public TableDataInfo<CommunityVo> page(CommunityBo bo, PageQuery pageQuery) {
        return iCommunityService.queryPageList(bo, pageQuery);
    }

    @GetMapping("/listByDeptId")
    public C<List<CommunityVo>> list(){
        CommunityBo bo = new CommunityBo();
        bo.setCommunityState(0);
        List<CommunityVo> res = new ArrayList<>();
        if (LoginHelper.isAdmin()){
            res = iCommunityService.queryList(bo);
        }else {
            res = iCommunityService.queryByDeptId(LoginHelper.getDeptId(), false);
        }
        return C.ok(res);
    }

    /**
     * 导出小区列表
     */
    @SaCheckPermission("admin:community:export")
    @Log(title = "小区", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(CommunityBo bo, HttpServletResponse response) {
        List<CommunityVo> list = iCommunityService.queryList(bo);
        ExcelUtil.exportExcel(list, "小区", CommunityVo.class, response);
    }

    /**
     * 获取小区详细信息
     *
     * @param communityId 主键
     */
    @SaCheckPermission("admin:community:query")
    @GetMapping("/{communityId}")
    public C<CommunityVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long communityId) {
        return C.ok(iCommunityService.queryById(communityId));
    }

    /**
     * 新增小区
     */
    @SaCheckPermission("admin:community:add")
    @Log(title = "小区", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public C<Void> add(@Validated(AddGroup.class) @RequestBody CommunityBo bo) {
        return toAjax(iCommunityService.insertByBo(bo));
    }

    /**
     * 修改小区
     */
    @SaCheckPermission("admin:community:edit")
    @Log(title = "小区", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public C<Void> edit(@Validated(EditGroup.class) @RequestBody CommunityBo bo) {
        return toAjax(iCommunityService.updateByBo(bo));
    }

    /**
     * 删除小区
     *
     * @param communityIds 主键串
     */
    @SaCheckPermission("admin:community:remove")
    @Log(title = "小区", businessType = BusinessType.DELETE)
    @DeleteMapping("/{communityIds}")
    public C<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] communityIds) {
        return toAjax(iCommunityService.deleteWithValidByIds(Arrays.asList(communityIds), true));
    }


    @Log(title = "小区", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/lou")
    public C<Void> editLou(@RequestBody CommunityBo bo) {
        if (bo.getCommunityId() == null){
            return C.fail();
        }
        if (bo.getNumObjs() == null){
            bo.setNumObjs(new HashMap<>());
        }
        return toAjax(iCommunityService.updateByBo(bo));
    }

    @RepeatSubmit()
    @Log(title = "小区", businessType = BusinessType.UPDATE)
    @PutMapping("/pay")
    public C<Void> editPayImg(@RequestBody CommunityBo bo) {
        if (bo.getCommunityId() == null){
            return C.fail();
        }
        if (bo.getPayList() == null){
            bo.setPayList(new ArrayList<>());
        }
        return toAjax(iCommunityService.updateByBo(bo));
    }

    @RepeatSubmit()
    @PutMapping("/link")
    public C<Void> editLink(@RequestBody CommunityBo bo) {
        if (bo.getCommunityId() == null){
            return C.fail();
        }
        if (bo.getLinkList() == null){
            bo.setLinkList(new ArrayList<>());
        }
        return toAjax(iCommunityService.updateByBo(bo));
    }
}
