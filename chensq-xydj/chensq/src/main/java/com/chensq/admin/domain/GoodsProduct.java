package com.chensq.admin.domain;

import com.chensq.common.utils.JsonUtils;
import lombok.Data;

import java.io.Serializable;

@Data
public class GoodsProduct implements Serializable {

    private static final long serialVersionUID=1L;
    private String name;
    private String id;
    private Integer price;

    @Override
    public String toString() {
        return JsonUtils.toJsonString(this);
    }
}
