package com.chensq.admin.runner;

import com.chensq.websocket.handler.MyWebSocketHandler;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

@Component
public class ChensqAppStopRunner implements DisposableBean {
    @Override
    public void destroy() throws Exception {
        System.out.println("程序关闭");
        for (WebSocketSession session : MyWebSocketHandler.sessionMap.values()) {
            session.close();
        }
    }
}
