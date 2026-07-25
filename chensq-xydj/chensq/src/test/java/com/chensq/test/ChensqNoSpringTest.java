package com.chensq.test;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@DisplayName("单元测试案例")
@Slf4j
public class ChensqNoSpringTest {

    @Test
    public void test1(){
        String format = DateUtil.newSimpleFormat("yyyy/MM/dd").format(new Date());
        String s = IdUtil.simpleUUID();
        System.out.println(format);
        System.out.println(s);
    }
}
