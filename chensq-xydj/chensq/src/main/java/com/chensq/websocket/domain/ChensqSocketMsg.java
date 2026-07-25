package com.chensq.websocket.domain;

import com.chensq.common.utils.JsonUtils;
import lombok.Data;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.socket.TextMessage;

import java.util.Objects;

@Data
public class ChensqSocketMsg {
    private String msg;
    private String orderId;
    private String type;

    @NotNull
    @Contract(" -> new")
    public static ChensqSocketMsg Build(){
        return new ChensqSocketMsg();
    }

    public TextMessage toTextMessage(){
        return new TextMessage(Objects.requireNonNull(JsonUtils.toJsonString(this)));
    }
}
