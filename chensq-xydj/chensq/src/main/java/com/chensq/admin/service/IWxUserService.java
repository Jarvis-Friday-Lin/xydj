package com.chensq.admin.service;

import com.chensq.admin.domain.WxUser;
import com.chensq.admin.domain.vo.WxUserVo;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.page.TableDataInfo;

public interface IWxUserService {
    WxUser selectByOpenId(String openid);

    int creatUser(WxUser user);

    int updatePhone(WxUser user);

    TableDataInfo<WxUserVo> queryPage(WxUser bo, PageQuery pageQuery);

    int updateByBo(WxUser bo);
}
