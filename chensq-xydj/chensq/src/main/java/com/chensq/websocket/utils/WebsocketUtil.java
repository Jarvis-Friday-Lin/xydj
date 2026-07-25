package com.chensq.websocket.utils;

import com.chensq.admin.domain.TycMessage;
import com.chensq.admin.mapper.TycMessageMapper;
import com.chensq.common.utils.StringUtils;
import com.chensq.websocket.handler.MyWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Date;
import java.util.Iterator;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class WebsocketUtil {

    private final TycMessageMapper messageMapper;

    public void sendMessage(TextMessage message){
        TycMessage tycMessage = new TycMessage();
        tycMessage.setCreateTime(new Date());
        tycMessage.setMsgData(message.getPayload());
        messageMapper.insert(tycMessage);
        for (WebSocketSession session : MyWebSocketHandler.sessionMap.values()) {
            try {
                session.sendMessage(message);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 根据用户id发送给某一个用户
     * **/
    public void sendMessageByUserId(String userId,TextMessage message) {
        if (!StringUtils.isEmpty(userId)) {
            TycMessage tycMessage = new TycMessage();
            tycMessage.setCreateTime(new Date());
            tycMessage.setUserId(Long.valueOf(userId));
            tycMessage.setMsgData(message.getPayload());
            messageMapper.insert(tycMessage);
            Set<String> clientSet = MyWebSocketHandler.userSession.get(userId);
            if (clientSet != null) {
                Iterator<String> iterator = clientSet.iterator();
                while (iterator.hasNext()) {
                    String sid = iterator.next();
                    WebSocketSession session = MyWebSocketHandler.sessionMap.get(sid);
                    if (session != null) {
                        try {
                            session.sendMessage(message);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        }
    }

}
