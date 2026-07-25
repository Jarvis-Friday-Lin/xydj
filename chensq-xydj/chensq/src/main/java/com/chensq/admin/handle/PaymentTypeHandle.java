package com.chensq.admin.handle;

import cn.hutool.core.collection.CollUtil;
import com.chensq.admin.domain.co.PaymentRecords;
import com.chensq.common.utils.JsonUtils;
import com.chensq.common.utils.StringUtils;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;
import org.apache.ibatis.type.TypeHandler;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@MappedJdbcTypes(JdbcType.VARCHAR)  // 数据库类型
@MappedTypes({List.class})          // java数据类型
public class PaymentTypeHandle implements TypeHandler<List<PaymentRecords>> {
    @Override
    public void setParameter(PreparedStatement ps, int i, List<PaymentRecords> paymentRecords, JdbcType jdbcType) throws SQLException {
        if (CollUtil.isNotEmpty(paymentRecords)){
            String jsonString = JsonUtils.toJsonString(paymentRecords);
            ps.setString(i, jsonString);
        }else {
            ps.setString(i, null);
        }
    }

    @Override
    public List<PaymentRecords> getResult(ResultSet rs, String columnName) throws SQLException {
        if (StringUtils.isBlank(rs.getString(columnName))) {
            return new ArrayList<>();
        }
        return JsonUtils.parseArray(rs.getString(columnName), PaymentRecords.class);
    }

    @Override
    public List<PaymentRecords> getResult(ResultSet rs, int columnIndex) throws SQLException {
        if (StringUtils.isBlank(rs.getString(columnIndex))) {
            return new ArrayList<>();
        }
        return JsonUtils.parseArray(rs.getString(columnIndex), PaymentRecords.class);
    }

    @Override
    public List<PaymentRecords> getResult(CallableStatement cs, int i) throws SQLException {
        if (StringUtils.isBlank(cs.getString(i))) {
            return new ArrayList<>();
        }
        return JsonUtils.parseArray(cs.getString(i), PaymentRecords.class);
    }
}
