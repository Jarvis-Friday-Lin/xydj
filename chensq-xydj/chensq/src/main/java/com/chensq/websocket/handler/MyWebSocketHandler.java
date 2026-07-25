package com.chensq.websocket.handler;

import cn.hutool.core.util.IdUtil;
import com.chensq.common.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;


public class MyWebSocketHandler extends TextWebSocketHandler {

    private final static Logger log = LoggerFactory.getLogger(MyWebSocketHandler.class);

    //记录连接的客户端
    public static ConcurrentHashMap<String, WebSocketSession> sessionMap = new ConcurrentHashMap<>();

    /**
     * userId关联sid（解决同一用户id，在多个web端连接的问题）
     */
    public static ConcurrentHashMap<String, Set<String>> userSession = new ConcurrentHashMap<>();

    private String sid = null;

    private String userId;

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        System.out.println("获取到消息 >> " + message.getPayload());
        if(StringUtils.isNotBlank(message.getPayload()) && "ping".equals(message.getPayload())){
            session.sendMessage(new TextMessage("pong"));
        }
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String  userId = (String) session.getAttributes().get("userId");
        log.info("获取到拦截器中用户ID :{} ,String:{}", session.getAttributes().get("userId"),userId);
        //TODO: 重复链接没有进行处理
        this.userId = userId;
        this.sid = IdUtil.fastUUID();
        sessionMap.put(this.sid, session);

        Set<String> clientSet = userSession.computeIfAbsent(userId, k -> new HashSet<>());
        clientSet.add(this.sid);
        log.info(this.sid + "连接开启！");
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        log.info(this.sid + "连接断开！");
        sessionMap.remove(this.sid);
    }



}
