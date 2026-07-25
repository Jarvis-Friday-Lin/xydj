package com.chensq.admin.domain.co;

import lombok.Data;

import java.io.Serializable;

@Data
public class PaymentRecords implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String type;
    private Double price;
    private String payDate;
}
