package com.chensq.admin.domain.co;

import com.chensq.admin.domain.TycGoodsSku;
import com.chensq.admin.domain.TycSpec;
import lombok.Data;

import java.util.List;

@Data
public class SkuAndSpec {

    private List<TycGoodsSku> goodsSkus;
    private List<TycSpec> specs;
}
