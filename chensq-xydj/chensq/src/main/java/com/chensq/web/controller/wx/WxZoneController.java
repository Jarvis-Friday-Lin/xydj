package com.chensq.web.controller.wx;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.chensq.admin.domain.bo.CommunityBo;
import com.chensq.admin.domain.vo.CommunityVo;
import com.chensq.admin.service.ICommunityService;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.utils.redis.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.*;
import org.redisson.api.geo.GeoSearchArgs;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wx/zone")
public class WxZoneController {
    private final ICommunityService communityService;

    /**
     * 获取距离最近的小区信息
     *
     * @param bo
     */
    @SaIgnore
    @GetMapping("/closest")
    public C<List<CommunityVo>> getClosestZone(CommunityBo bo) {
        log.info("当前经度:{},纬度:{}", bo.getCommunityLng(), bo.getCommunityLat());
        return C.ok(getRangZoneDistance(Double.parseDouble(bo.getCommunityLng()), Double.parseDouble(bo.getCommunityLat()), 100, 1));
    }

    public List<CommunityVo> getRangZoneDistance(double lon,double lat,double rang,int num) {
        RedissonClient client = RedisUtils.getClient();
        RGeo<CommunityVo> zoneBucket = client.getGeo("zone");
        if (zoneBucket.isEmpty()){
            boolean delete = zoneBucket.delete();
            CommunityBo bo = new CommunityBo();
            bo.setCommunityState(0);
            List<CommunityVo> communityVos = communityService.queryList(bo);
            if (CollectionUtil.isNotEmpty(communityVos)) {
                for (CommunityVo item : communityVos) {
                    zoneBucket.add(new GeoEntry(Double.parseDouble(item.getCommunityLng()), Double.parseDouble(item.getCommunityLat()), item));
                }
            }
        }
        List<CommunityVo> result = new ArrayList<>();
        if (!zoneBucket.isEmpty()) {
            GeoSearchArgs search = GeoSearchArgs.from(lon, lat).radius(rang, GeoUnit.KILOMETERS).order(GeoOrder.ASC).count(num);
            Map<CommunityVo, Double> map = zoneBucket.searchWithDistance(search);
            map.forEach((key, value) -> {
                key.setDistance(value);
                result.add(key);
            });
        }
        return result;
    }
    @SaIgnore
    @GetMapping
    public C<Map<String,Object>> listZone(CommunityBo bo, PageQuery pageQuery) {
        List<CommunityVo> list = new ArrayList<>();
        Double lat = StrUtil.isBlank(bo.getCommunityLat()) ? null : Double.parseDouble(bo.getCommunityLat());
        Double lng = StrUtil.isBlank(bo.getCommunityLng()) ? null : Double.parseDouble(bo.getCommunityLng());
        if (StrUtil.isNotBlank(bo.getCommunityName()) || lat == null || lng == null){
            TableDataInfo<CommunityVo> res = communityService.wxQueryPageList(bo, pageQuery);
            list = res.getRows();
            list.forEach(item -> {
                if (lat == null && lng == null){
                    item.setDistance(0.00);
                }else {
                    try {
                        item.setDistance(getDistance(lng,lat, Double.parseDouble(item.getCommunityLng()), Double.parseDouble(item.getCommunityLat()))/1000);
                    }catch (Exception e){
                        item.setDistance(0.00);
                    }
                }
            });
            list = list.stream().sorted(Comparator.comparing(CommunityVo::getDistance)).collect(Collectors.toList());
            Map<String,Object> result = new HashMap<>();
            result.put("total",res.getTotal());
            result.put("rows",list);
            return C.ok(result);
        }else {
            log.info("当前经度:{},纬度:{}", lng, lat);
            list = getRangZoneDistance(lng, lat, 10000, 10000000);
            int var2 = (pageQuery.getPageNum()-1)* pageQuery.getPageSize();
            Map<String,Object> result = new HashMap<>();
            result.put("total",list.size());
            if (var2 >= list.size()){
                result.put("rows",new ArrayList<>());
            }else {
                list = list.subList(var2, list.size());
                if (list.size() > pageQuery.getPageSize()){
                    list = list.subList(0, pageQuery.getPageSize());
                }
                result.put("rows",list);
            }
            return C.ok(result);
        }
    }

    /**
     * 默认地球半径
     */
    private static double EARTH_RADIUS = 6371000;//赤道半径(单位m)

    /**
     * 转化为弧度(rad)
     * */
    private static double rad(double d)
    {
        return d * Math.PI / 180.0;
    }
    /**
     * @param lon1 第一点的精度
     * @param lat1 第一点的纬度
     * @param lon2 第二点的精度
     * @param lat2 第二点的纬度
     * @return 返回的距离，单位m
     * */
    public static double getDistance(double lon1,double lat1,double lon2, double lat2) {
        double radLat1 = rad(lat1);
        double radLat2 = rad(lat2);
        double a = radLat1 - radLat2;
        double b = rad(lon1) - rad(lon2);
        double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2) + Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b / 2), 2)));
        s = s * EARTH_RADIUS;
        s = Math.round(s * 10000) / 10000;
        return s;
    }
}
