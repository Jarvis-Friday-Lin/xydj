package com.chensq.web.vo;

import com.chensq.admin.domain.vo.TycOrderVo;
import com.chensq.admin.domain.vo.StoreVo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderWxRspVo {
    private TycOrderVo order;
    private StoreVo store;
    private List<CartQueryVo> cartList;

}
