package com.chensq.admin.service;

import com.chensq.admin.domain.HouseRegister;
import com.chensq.admin.domain.vo.HouseRegisterVo;
import com.chensq.admin.domain.bo.HouseRegisterBo;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 房屋登记Service接口
 *
 * @author zzx
 * @date 2023-04-20
 */
public interface IHouseRegisterService {

    /**
     * 查询房屋登记
     */
    HouseRegisterVo queryById(Long id);

    /**
     * 查询房屋登记列表
     */
    TableDataInfo<HouseRegisterVo> queryPageList(HouseRegisterBo bo, PageQuery pageQuery);
    TableDataInfo<HouseRegisterVo> queryPageList2(HouseRegisterBo bo, PageQuery pageQuery);

    /**
     * 查询房屋登记列表
     */
    List<HouseRegisterVo> queryList(HouseRegisterBo bo);

    /**
     * 新增房屋登记
     */
    Boolean insertByBo(HouseRegisterBo bo);

    /**
     * 修改房屋登记
     */
    Boolean updateByBo(HouseRegisterBo bo);

    /**
     * 校验并批量删除房屋登记信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
