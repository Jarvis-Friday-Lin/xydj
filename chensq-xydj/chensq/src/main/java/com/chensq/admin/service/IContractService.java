package com.chensq.admin.service;

import com.chensq.admin.domain.Contract;
import com.chensq.admin.domain.vo.ContractVo;
import com.chensq.admin.domain.bo.ContractBo;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 合同管理Service接口
 *
 * @author zzx
 * @date 2023-05-18
 */
public interface IContractService {

    /**
     * 查询合同管理
     */
    ContractVo queryById(Long contractId);

    /**
     * 查询合同管理列表
     */
    TableDataInfo<ContractVo> queryPageList(ContractBo bo, PageQuery pageQuery);

    /**
     * 查询合同管理列表
     */
    List<ContractVo> queryList(ContractBo bo);

    /**
     * 新增合同管理
     */
    Boolean insertByBo(ContractBo bo);

    /**
     * 修改合同管理
     */
    Boolean updateByBo(ContractBo bo);

    /**
     * 校验并批量删除合同管理信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
