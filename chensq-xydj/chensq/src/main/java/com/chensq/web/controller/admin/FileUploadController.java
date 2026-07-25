package com.chensq.web.controller.admin;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.chensq.common.config.ChenSqConfig;
import com.chensq.common.core.domain.C;
import com.chensq.common.utils.StringUtils;
import com.chensq.common.utils.file.FileUploadUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Validated
@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/admin")
public class FileUploadController {

    /**
     * 系统基础配置
     */
    private final ChenSqConfig chenSqConfig;

    /**
     * 上传请求
     * 必须使用 @RequestPart 注解标注为文件
     *
     * @param file 文件
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public C<Map<String,String>> upload(@RequestPart("file") MultipartFile file) throws IOException {
        log.debug("config:{}",chenSqConfig);
        String url = FileUploadUtils.upload(file);
        if (StringUtils.isEmpty(url)){
            return C.fail("文件上传失败，请重试");
        }
        Map<String, String > result = new HashMap<>();
        result.put("fileName",file.getOriginalFilename());
        result.put("url",url);
        return C.ok(result);
    }

    @PostMapping(value = "/uploads", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public C<Map<String,String>> uploads(@RequestPart("file") List<MultipartFile> files) throws IOException {
        Map<String,String> result = new HashMap<>();
        int repetition = 0;
        if (CollUtil.isNotEmpty(files)) {
            for (MultipartFile file : files) {
                String filePath = FileUploadUtils.upload(file);
                if (ObjectUtil.isNotNull(result.get(file.getOriginalFilename()))){
                    repetition++;
                    result.put(file.getOriginalFilename()+"-"+repetition,filePath);
                }
                result.put(file.getOriginalFilename(),filePath);
            }
        }
        return C.ok(result);
//        return C.ok("操作成功", file.getOriginalFilename());
    }

    /**
     * 上传请求
     * 必须使用 @RequestPart 注解标注为文件
     */
    @PostMapping(value = "/delete")
    public C<Map<String,String>> delete(@RequestBody Map<String, String> params) throws IOException {
        String id=params.get("id");
        if(StringUtils.isNotEmpty(id)){
            //根据id删除，数据需要保存进数据库
        }else {
            String url=params.get("url");
            if(StringUtils.isNotEmpty(url)){
                try {
                    FileUploadUtils.deleteFile(url);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return C.ok();
    }
}
