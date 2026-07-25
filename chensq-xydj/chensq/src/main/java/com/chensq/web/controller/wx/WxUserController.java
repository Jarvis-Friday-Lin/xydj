package com.chensq.web.controller.wx;

import com.chensq.admin.domain.WxUser;
import com.chensq.admin.service.IWxUserService;
import com.chensq.common.core.controller.BaseController;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.domain.model.LoginUser;
import com.chensq.common.core.domain.model.XcxLoginUser;
import com.chensq.common.utils.StringUtils;
import com.chensq.common.utils.file.FileUploadUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wx/user")
public class WxUserController extends BaseController {

    private final IWxUserService wxUserService;

    @GetMapping("/phone")
    public C<String> getUserPhone(){
        WxUser wxUser = getWxUser();
        if (wxUser != null ){
            return C.ok("",wxUser.getPhonenumber());
        }else {
            return C.fail();
        }
    }

    @PutMapping("/name")
    public C<Void> updateName(@RequestBody String name){
        if (StringUtils.isBlank(name)){
            return C.fail("名称不能为空");
        }
        WxUser wxUser = getWxUser();
        if (wxUser != null ){
            wxUser.setNickName(name);
            return toAjax(wxUserService.updateByBo(wxUser));
        }else {
            return C.fail("用户未登录");
        }
    }

    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public C<String> updateAvatar(@RequestPart("avatar") MultipartFile avatar) throws IOException {
        String url = FileUploadUtils.upload(avatar);
        if (StringUtils.isEmpty(url)){
            return C.fail("文件上传失败，请重试");
        }
        WxUser wxUser = getWxUser();
        if (wxUser != null ){
            wxUser.setAvatarUrl(url);
            int i = wxUserService.updateByBo(wxUser);
            if (i > 0){
                return C.ok("",url);
            }

        }
        return C.fail();
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public C<Map<String,String>> wxUpload(@RequestPart("file") MultipartFile file) throws IOException {
        String url = FileUploadUtils.upload(file);
        if (StringUtils.isEmpty(url)){
            return C.fail("文件上传失败，请重试");
        }
        Map<String, String > result = new HashMap<>();
        result.put("fileName",file.getOriginalFilename());
        result.put("url",url);
        return C.ok(result);
    }

    private WxUser getWxUser(){
        XcxLoginUser loginUser = (XcxLoginUser)getLoginUser();
        if (loginUser!= null && StringUtils.isNotBlank(loginUser.getOpenid())){
            return wxUserService.selectByOpenId(loginUser.getOpenid());
        }else {
            return null;
        }
    }
}
