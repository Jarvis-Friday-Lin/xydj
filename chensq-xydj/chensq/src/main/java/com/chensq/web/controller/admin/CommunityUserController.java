package com.chensq.web.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.chensq.admin.domain.CommunityUser;
import com.chensq.admin.domain.bo.CommunityBo;
import com.chensq.admin.domain.vo.CommunityUserImportVo;
import com.chensq.admin.domain.vo.CommunityUserVo;
import com.chensq.admin.domain.vo.CommunityVo;
import com.chensq.admin.listener.CommunityUserImp;
import com.chensq.admin.service.ICommunityUserService;
import com.chensq.common.annotation.Log;
import com.chensq.common.annotation.RepeatSubmit;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.enums.BusinessType;
import com.chensq.common.excel.ExcelResult;
import com.chensq.common.utils.poi.ExcelUtil;
import com.chensq.system.domain.vo.SysUserImportVo;
import com.chensq.system.listener.SysUserImportListener;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/community/user")
public class CommunityUserController {

    private final ICommunityUserService iCommunityUserService;
    @GetMapping("/list")
    public TableDataInfo<CommunityUserVo> list(CommunityUser bo, PageQuery pageQuery) {
        return iCommunityUserService.queryPageList(bo, pageQuery);
    }
    @GetMapping("/{id}")
    public C<CommunityUser> get(@NotNull(message = "id不能为空") @PathVariable("id") Long id) {
        return C.ok(iCommunityUserService.getById(id));
    }

    @RepeatSubmit()
    @PostMapping
    public C<Void> add(@RequestBody CommunityUser bo){
        return iCommunityUserService.insert(bo) ? C.ok() :C.fail();
    }

    @RepeatSubmit()
    @PutMapping
    public C<Void> update(@RequestBody CommunityUser bo){
        return iCommunityUserService.update(bo) ? C.ok() :C.fail();
    }

    @DeleteMapping("/{ids}")
    public C<Void> deleteById(@NotNull(message = "id不能为空") @PathVariable("ids") Long[] ids){
        return iCommunityUserService.deleteBatchIds(Arrays.asList(ids)) ? C.ok() :C.fail();
    }

    /**
     * 获取导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil.exportExcel(new ArrayList<>(), "用户数据", CommunityUserImportVo.class, response);
    }

    /**
     * 导入数据
     *
     * @param file          导入文件
     * @param updateSupport 是否更新已存在数据
     */
    @Log(title = "小区用户导入", businessType = BusinessType.IMPORT)
    @PostMapping(value = "/importData", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public C<Void> importData(@RequestPart("file") MultipartFile file, boolean updateSupport) throws Exception {
        ExcelResult<CommunityUserImportVo> result = ExcelUtil.importExcel(file.getInputStream(), CommunityUserImportVo.class, new CommunityUserImp(updateSupport));
        return C.ok(result.getAnalysis());
    }

    /**
     * 导出小区列表
     */
    @Log(title = "小区", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(CommunityUser bo, HttpServletResponse response) {
        List<CommunityUserVo> list = iCommunityUserService.queryList(bo);
        ExcelUtil.exportExcel(list, "小区用户数据", CommunityUserVo.class, response);
    }
}
