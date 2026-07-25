package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.chensq.common.utils.JsonUtils;
import lombok.Data;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.socket.TextMessage;

import java.util.Date;
import java.util.Objects;

/**
 * 消息对象 tyc_message
 *
 * @author chensq
 * @date 2023-06-03
 */
@Data
@TableName("tyc_message")
public class TycMessage {
    private static final long serialVersionUID=1L;

    /**
     * Id
     */
    @TableId(value = "id")
    private Long id;

    private Long userId;

    private String msgData;

    private Date createTime;
}
