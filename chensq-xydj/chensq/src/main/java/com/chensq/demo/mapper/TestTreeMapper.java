package com.chensq.demo.mapper;

import com.chensq.common.annotation.DataColumn;
import com.chensq.common.annotation.DataPermission;
import com.chensq.common.core.mapper.BaseMapperPlus;
import com.chensq.demo.domain.TestTree;
import com.chensq.demo.domain.vo.TestTreeVo;

/**
 * 测试树表Mapper接口
 *
 * @author Lion Li
 * @date 2021-07-26
 */
@DataPermission({
    @DataColumn(key = "deptName", value = "dept_id"),
    @DataColumn(key = "userName", value = "user_id")
})
public interface TestTreeMapper extends BaseMapperPlus<TestTreeMapper, TestTree, TestTreeVo> {

}
