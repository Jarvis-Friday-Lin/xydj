package com.chensq.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.chensq.common.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.chensq.admin.domain.bo.ContractBo;
import com.chensq.admin.domain.vo.ContractVo;
import com.chensq.admin.domain.Contract;
import com.chensq.admin.mapper.ContractMapper;
import com.chensq.admin.service.IContractService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 合同管理Service业务层处理
 *
 * @author zzx
 * @date 2023-05-18
 */
@RequiredArgsConstructor
@Service
public class ContractServiceImpl implements IContractService {

    private final ContractMapper baseMapper;

    /**
     * 查询合同管理
     */
    @Override
    public ContractVo queryById(Long contractId){
        return baseMapper.selectVoById(contractId);
    }

    /**
     * 查询合同管理列表
     */
    @Override
    public TableDataInfo<ContractVo> queryPageList(ContractBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Contract> lqw = buildQueryWrapper(bo);
        lqw.orderByAsc(Contract::getSort);
        lqw.orderByDesc(Contract::getCreateTime);
        Page<ContractVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询合同管理列表
     */
    @Override
    public List<ContractVo> queryList(ContractBo bo) {
        LambdaQueryWrapper<Contract> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Contract> buildQueryWrapper(ContractBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Contract> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getContractName()), Contract::getContractName, bo.getContractName());
        lqw.eq(bo.getSort() != null, Contract::getSort, bo.getSort());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), Contract::getStatus, bo.getStatus());
        return lqw;
    }

    /**
     * 新增合同管理
     */
    @Override
    public Boolean insertByBo(ContractBo bo) {
        Contract add = BeanUtil.toBean(bo, Contract.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setContractId(add.getContractId());
        }
        return flag;
    }

    /**
     * 修改合同管理
     */
    @Override
    public Boolean updateByBo(ContractBo bo) {
        Contract update = BeanUtil.toBean(bo, Contract.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Contract entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除合同管理
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
