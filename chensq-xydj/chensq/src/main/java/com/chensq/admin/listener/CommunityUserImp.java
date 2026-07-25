package com.chensq.admin.listener;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.chensq.admin.domain.Community;
import com.chensq.admin.domain.CommunityUser;
import com.chensq.admin.domain.vo.CommunityUserImportVo;
import com.chensq.admin.service.ICommunityService;
import com.chensq.admin.service.ICommunityUserService;
import com.chensq.common.core.domain.entity.SysUser;
import com.chensq.common.excel.ExcelListener;
import com.chensq.common.excel.ExcelResult;
import com.chensq.common.exception.ServiceException;
import com.chensq.common.utils.ValidatorUtils;
import com.chensq.common.utils.spring.SpringUtils;
import com.chensq.system.domain.vo.SysUserImportVo;
import com.chensq.system.service.ISysUserService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 小区用户字对应导入
 *
 * @author chenshiqi
 */
@Slf4j
public class CommunityUserImp extends AnalysisEventListener<CommunityUserImportVo> implements ExcelListener<CommunityUserImportVo> {

    private final ICommunityUserService userService;
    private final ICommunityService communityService;
    private int successNum = 0;
    private int failureNum = 0;
    private final StringBuilder successMsg = new StringBuilder();
    private final StringBuilder failureMsg = new StringBuilder();
    private final Boolean isUpdateSupport;
    private final Map<String,Community> communityMap;

    public CommunityUserImp(Boolean isUpdateSupport){
        this.userService = SpringUtils.getBean(ICommunityUserService.class);
        this.communityService = SpringUtils.getBean(ICommunityService.class);
        this.isUpdateSupport = isUpdateSupport;
        this.communityMap = new HashMap<>();
    }

    @Override
    public void invoke(CommunityUserImportVo userVo, AnalysisContext context) {
        String cmyName = userVo.getCmyName();
        Community community = communityMap.get(cmyName);
        if (community == null){
            community = communityService.queryByName(cmyName);
            if (community == null){
                communityMap.put(cmyName, new Community());
                failureNum++;
                String msg = "<br/>" + failureNum + "、客户 " + userVo.getName() + " 导入失败：";
                failureMsg.append(msg).append("小区不存在");
                return;
            }
            communityMap.put(cmyName, community);
        }
        if (Objects.isNull(community.getCommunityId())){
            failureNum++;
            String msg = "<br/>" + failureNum + "、客户 " + userVo.getName() + " 导入失败：";
            failureMsg.append(msg).append("小区不存在");
            return;
        }
        userVo.setCmyId(community.getCommunityId());
        CommunityUser user = this.userService.selectUser(userVo);
        try {
            // 验证是否存在这个用户
            if (ObjectUtil.isNull(user)) {
                user = BeanUtil.copyProperties(userVo, CommunityUser.class);
                userService.insert(user);
                successNum++;
                successMsg.append("<br/>").append(successNum).append("、客户 ").append(user.getName()).append(" 导入成功");
            } else if (isUpdateSupport) {
                Long userId = user.getId();
                user = BeanUtil.copyProperties(userVo, CommunityUser.class);
                user.setId(userId);
                userService.update(user);
                successNum++;
                successMsg.append("<br/>").append(successNum).append("、客户 ").append(user.getName()).append(" 更新成功");
            } else {
                failureNum++;
                failureMsg.append("<br/>").append(failureNum).append("、客户 ").append(user.getName()).append(" 已存在");
            }
        } catch (Exception e) {
            failureNum++;
            String msg = "<br/>" + failureNum + "、客户 " + user.getName() + " 导入失败：";
            failureMsg.append(msg).append(e.getMessage());
            log.error(msg, e);
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {

    }

    @Override
    public ExcelResult<CommunityUserImportVo> getExcelResult() {
        return new ExcelResult<CommunityUserImportVo>() {

            @Override
            public String getAnalysis() {
                if (failureNum > 0) {
                    failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
                    throw new ServiceException(failureMsg.toString());
                } else {
                    successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
                }
                return successMsg.toString();
            }

            @Override
            public List<CommunityUserImportVo> getList() {
                return null;
            }

            @Override
            public List<String> getErrorList() {
                return null;
            }
        };
    }
}
