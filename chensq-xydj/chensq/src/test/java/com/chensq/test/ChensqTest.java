package com.chensq.test;

import com.chensq.admin.mapper.TycOrderMapper;
import com.chensq.common.utils.redis.RedisUtils;
import com.chensq.wxapp.util.WxUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.redisson.Redisson;
import org.redisson.api.*;
import org.redisson.api.geo.GeoSearchArgs;
import org.redisson.api.geo.OptionalGeoSearch;
import org.redisson.config.Config;
import org.redisson.config.TransportMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Mono;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

@SpringBootTest // 此注解只能在 springboot 主包下使用 需包含 main 方法与 yml 配置文件
@DisplayName("单元测试案例")
@Slf4j
public class ChensqTest {

//    @Autowired
//    private TycOrderMapper orderMapper;

    @Resource
    private WxUtil wxUtil;

    @Test
    public void test1(){
        List<Long> ids= new ArrayList<>();
        ids.add(1654750929440006146L);
        ids.add(1654404464104550401L);
//        int i = orderMapper.changeOrderStatusByIds(ids);
//        System.out.println("结果====》 "+i);
    }

    @Test
    public void test2(){
        RedissonClient client = RedisUtils.getClient();
        RScoredSortedSet<Long> set = client.getScoredSortedSet("order_set");
        for (int i = 0; i < 10; i++) {
            set.add(new Date().getTime()+TimeUnit.MINUTES.toMillis(3L),Long.valueOf(i));
        }
    }

    @Test
    public void test3() throws InterruptedException {
//        long time = new Date().getTime();
//        System.out.println(DateUtil.newSimpleFormat("yyyy-MM-dd HH:mm:ss").format(time));
//
//        Thread.sleep(1000L);
//        time = time + TimeUnit.MINUTES.toMillis(1);
//        String format = DateUtil.newSimpleFormat("yyyy-MM-dd HH:mm:ss").format(new Date(time));
//        System.out.println(format);
//
//        long time2 = new Date().getTime();
//        System.out.println(DateUtil.newSimpleFormat("yyyy-MM-dd HH:mm:ss").format(time2));
        RedissonClient client = RedisUtils.getClient();
        RScoredSortedSet<Long> set = client.getScoredSortedSet("order_set");
//        long time = new Date().getTime();
//        System.out.println(time);
//        Collection<Long> longs = set.valueRange(0, false, 1683529818099L, true);
        set.removeRangeByScore(0, false, 1683531204742L, true);
//        System.out.println(longs.toString());
//        boolean b = set.addIfAbsent(new Date().getTime() + TimeUnit.MILLISECONDS.toMillis(3L), 1654750929440006146L);
//        System.out.println(b);


    }

//    private static ModbusTcpMaster topModbus;
//
//    @BeforeEach
//    public void test4(){
//        if (topModbus == null) {
//            ModbusTcpMasterConfig config = new ModbusTcpMasterConfig.Builder("localhost").setPort(502).build();
//            topModbus = new ModbusTcpMaster(config);
//        }
//    }
//
//
//    @AfterEach
//    public void release(){
//        if (topModbus != null) {
//            topModbus.disconnect();
//        }
//        Modbus.releaseSharedResources();
//    }

//    public static Number readHoldingRegisters(int address, int quantity, short unitId)
//        throws InterruptedException, ExecutionException {
//        Number result = null;
//        CompletableFuture<ReadHoldingRegistersResponse> future = topModbus.sendRequest(new ReadHoldingRegistersRequest(address, quantity), unitId);
//        // 同步返回
//        ReadHoldingRegistersResponse readHoldingRegistersResponse = future.get();
//        if (readHoldingRegistersResponse != null) {
//            ByteBuf buf = readHoldingRegistersResponse.getRegisters();
//            result = buf.readFloat();
//            ReferenceCountUtil.release(readHoldingRegistersResponse);
//        }
        // 异步返回
//        future.whenComplete((readHoldingRegistersResponse, ex) -> {
//            if (readHoldingRegistersResponse != null) {
//                ByteBuf buf = readHoldingRegistersResponse.getRegisters();
//                Number num = buf.readFloat();
//                ReferenceCountUtil.release(readHoldingRegistersResponse);
//                System.out.println("num:"+num);
//            } else {
//                // 任务异常结束
//                future.completeExceptionally(ex);
//            }
//        });
//        return result;
//    }

//    @Test
//    public void ttt(){
//        try {
//            // 初始化资源
//
//            // 读取模拟量
//            log.info("readHoldingRegisters1:"+readHoldingRegisters(0, 2, (short)1));
//            log.info("readHoldingRegisters2:"+readHoldingRegisters(2, 2, (short)1));
//            log.info("readHoldingRegisters3:"+readHoldingRegisters(4, 2, (short)1));
//            // 释放资源
//            release();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    @Test
    public void addGeo(){
        RedissonClient client = RedisUtils.getClient();
        RGeo<Object> zoneBucket = client.getGeo("zone");
        zoneBucket.add(
            new GeoEntry(119.316944,25.994185,"科正企业"),
            new GeoEntry(119.318651,25.997632,"仓山区福州市尚保小学(义序路南)"),
            new GeoEntry(119.311062,25.997377,"福建省福州市仓山区义序路"),
            new GeoEntry(119.327797,25.995272,"仓山区福州市义序中心小学"),
            new GeoEntry(119.319172,25.984653,"仓山区世茂帝封江营销中心"),
            new GeoEntry(119.369162,25.994203,"福州城门中学(闽江师范高等专科学校仓山校区西)"),
            new GeoEntry(119.385102,25.986997,"仓山区南站·阳光天地购物中心"));
    }
    @Test
    public void testGeo() throws InterruptedException {
        RedissonClient client = RedisUtils.getClient();
        RGeo<Object> zoneBucket = client.getGeo("zone");
        GeoSearchArgs search = GeoSearchArgs.from(119.316944, 25.994185).radius(10, GeoUnit.KILOMETERS).order(GeoOrder.ASC);
        Map<Object, Double> map = zoneBucket.searchWithDistance(search);
        map.forEach((key,value)->{
            log.debug("key:{} ,value:{}",key,value);
        });
    }

    @Test
    public void testQrcode(){
        wxUtil.getQrCode("1663095354670600193",0);
        wxUtil.getQrCode("1663095354670600193",1);
        wxUtil.getQrCode("1663095354670600193",2);
        wxUtil.getQrCode("1663095354670600193",3);
        wxUtil.getQrCode("1663095354670600193",5);
        wxUtil.getQrCode("1663095354670600193",6);
        wxUtil.getQrCode("1663095354670600193",7);
        wxUtil.getQrCode("1663095354670600193",8);
        wxUtil.getQrCode("1663095354670600193",9);
        wxUtil.getQrCode("1663095354670600193",10);
        wxUtil.getQrCode("1663095354670600193",11);
        wxUtil.getQrCode("1663095354670600193",12);
        wxUtil.getQrCode("1663095354670600193",13);
        wxUtil.getQrCode("1663095354670600193",14);
        wxUtil.getQrCode("1663095354670600193",15);
        wxUtil.getQrCode("1663095354670600193",101);
        wxUtil.getQrCode("1663095354670600193",102);
    }

    @Test
    public void testQrcode2(){
        String id = "1780882919362150402";
        for (int i = 0; i < 50; i++) {
            wxUtil.getQrCode(id,i);
        }
    }

}
