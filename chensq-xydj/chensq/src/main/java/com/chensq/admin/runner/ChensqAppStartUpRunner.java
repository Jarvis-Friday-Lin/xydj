package com.chensq.admin.runner;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.chensq.admin.service.ITycOrderService;
import com.chensq.common.utils.redis.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class ChensqAppStartUpRunner implements CommandLineRunner {

    @Autowired
    private ITycOrderService orderService;

    @Override
    public void run(String... args) throws Exception {
        new Thread(() -> {
            long sleepTime = 900000L;
            RedissonClient client = RedisUtils.getClient();
            RScoredSortedSet<Long> set = client.getScoredSortedSet("order_set");
            while (true) {
                try {
                    long nowTime = new Date().getTime();
                    Collection<Long> ids = set.valueRange(0, false, nowTime, true);
                    log.debug("执行任务，获取订单ids====>{}", ids);
                    if (ObjectUtil.isNotNull(ids) && CollUtil.isNotEmpty(ids)) {
                        orderService.changeOrderStatusByIds((List<Long>) ids,"3");
                        set.removeRangeByScore(0, false, nowTime, true);
                        log.debug("睡眠1分钟,等待下次执行");
                        Thread.sleep(60000L);
                    } else {
                        long t = set.firstScore() != null ? set.firstScore().longValue() : 0L;
                        if (t > nowTime && t < nowTime + TimeUnit.MINUTES.toMillis(15L)) {
                            sleepTime = t - nowTime;
                        }
                        log.debug("睡眠{}毫秒，等待下次执行", sleepTime);
                        Thread.sleep(sleepTime);
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                    try {
                        log.debug("睡眠三分钟，等待下次执行");
                        Thread.sleep(180000L);
                    } catch (InterruptedException interruptedException) {
                        interruptedException.printStackTrace();
                    }
                }
            }
        }).start();
    }
}
