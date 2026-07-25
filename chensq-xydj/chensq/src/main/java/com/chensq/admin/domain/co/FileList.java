package com.chensq.admin.domain.co;

import lombok.Data;

import java.io.Serializable;

@Data
public class FileList implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private String url;
}
