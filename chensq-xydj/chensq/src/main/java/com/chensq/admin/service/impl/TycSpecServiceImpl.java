package com.chensq.admin.service.impl;

import com.chensq.admin.domain.TycSpec;
import com.chensq.admin.domain.TycSpecValue;
import com.chensq.admin.mapper.TycSpecMapper;
import com.chensq.admin.mapper.TycSpecValueMapper;
import com.chensq.admin.service.ITycSpecService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class TycSpecServiceImpl implements ITycSpecService {
    private final TycSpecMapper baseMapper;
    private final TycSpecValueMapper specValueMapper;

    @Override
    public Boolean insertBatchSpecAndValue(List<TycSpec> specs){
        baseMapper.insertBatch(specs);
        specs.forEach(spec -> {
            List<TycSpecValue> specValues = spec.getSpecValues();
            specValues.forEach(specValue -> {
                specValue.setSpecId(spec.getSpecId());
            });
        });
        return true;
    }
}
