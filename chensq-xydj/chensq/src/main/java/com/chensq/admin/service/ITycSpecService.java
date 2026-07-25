package com.chensq.admin.service;

import com.chensq.admin.domain.TycSpec;

import java.util.List;

public interface ITycSpecService {
    Boolean insertBatchSpecAndValue(List<TycSpec> specs);
}
