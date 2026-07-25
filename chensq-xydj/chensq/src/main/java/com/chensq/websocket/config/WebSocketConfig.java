package com.chensq.websocket.config;

import com.chensq.websocket.handler.MyWebSocketHandler;
import com.chensq.websocket.interceptor.AuthHandshakeInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import javax.annotation.Resource;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    /**
     * 注入拦截器
     */
    @Resource
    private AuthHandshakeInterceptor authHandshakeInterceptor;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry webSocketHandlerRegistry) {

        webSocketHandlerRegistry
            //添加myHandler消息处理对象，和websocket访问地址
            .addHandler(myHandler(), "/ws")
            //设置允许跨域访问
            .setAllowedOrigins("*")
            //添加拦截器可实现用户链接前进行权限校验等操作
            .addInterceptors(authHandshakeInterceptor);
    }

    @Bean
    public WebSocketHandler myHandler() {
        return new MyWebSocketHandler();
    }
}
