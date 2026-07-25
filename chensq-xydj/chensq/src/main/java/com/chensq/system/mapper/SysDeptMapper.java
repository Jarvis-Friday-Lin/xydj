package com.chensq.system.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.chensq.common.annotation.DataColumn;
import com.chensq.common.annotation.DataPermission;
import com.chensq.common.core.domain.entity.SysDept;
import com.chensq.common.core.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 部门管理 数据层
 *
 * @author Lion Li
 */
public interface SysDeptMapper extends BaseMapperPlus<SysDeptMapper, SysDept, SysDept> {

    /**
     * 查询部门管理数据
     *
     * @param queryWrapper 查询条件
     * @return 部门信息集合
     */
    @DataPermission({
        @DataColumn(key = "deptName", value = "dept_id")
    })
    List<SysDept> selectDeptList(@Param(Constants.WRAPPER) Wrapper<SysDept> queryWrapper);

    /**
     * 根据角色ID查询部门树信息
     *
     * @param roleId            角色ID
     * @param deptCheckStrictly 部门树选择项是否关联显示
     * @return 选中部门列表
     */
    List<Long> selectDeptListByRoleId(@Param("roleId") Long roleId, @Param("deptCheckStrictly") boolean deptCheckStrictly);


    default List<SysDept> selectDeptListByDeptId(Long deptId){
        return selectDeptList(new LambdaQueryWrapper<SysDept>()
            .eq(SysDept::getDelFlag, 0)
            .eq(SysDept::getStatus, 0)
            .apply("FIND_IN_SET({0},ancestors)",deptId));
    }

    default List<SysDept> selectDeptListByDeptIdNoP(Long deptId){
        return selectList(new LambdaQueryWrapper<SysDept>()
            .eq(SysDept::getDelFlag, 0)
            .eq(SysDept::getStatus, 0)
            .apply("FIND_IN_SET({0},ancestors)",deptId));
    }
}
