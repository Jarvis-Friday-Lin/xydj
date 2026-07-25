package com.chensq.admin.job;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.chensq.admin.service.ITycOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

@Component
public class TycOrderJob {

    @Resource
    private ITycOrderService orderService;

    @Scheduled(cron ="0 0 0/1 * * ?")
    public void overOrder() {
        System.out.println("订单完成");
        Date date = new Date();
        DateTime dateTime = DateUtil.offsetHour(date, -3);
        orderService.overOrder(dateTime);
    }
}
