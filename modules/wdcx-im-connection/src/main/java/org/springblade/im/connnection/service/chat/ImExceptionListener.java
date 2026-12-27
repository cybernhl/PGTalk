package org.springblade.im.connnection.service.chat;

import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.listener.ExceptionListener;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.Func;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class ImExceptionListener implements ExceptionListener {

    @Override
    public void onEventException(Exception e, List<Object> args, SocketIOClient client) {
        log.error("{}聊天事件处理异常：{}, 参数:{}", client.getSessionId(), e.getMessage(), Func.toJson(args), e);
    }

    @Override
    public void onDisconnectException(Exception e, SocketIOClient client) {
        log.error("{}连接断开处理异常：{}",  client.getSessionId(), e.getMessage(), e);
    }

    @Override
    public void onConnectException(Exception e, SocketIOClient client) {
        log.error("{}连接处理异常：{}",  client.getSessionId(), e.getMessage(), e);
    }

    @Override
    public void onPingException(Exception e, SocketIOClient client) {
        log.error("{}PING处理异常：{}",  client.getSessionId(), e.getMessage(), e);
    }

    @Override
    public boolean exceptionCaught(ChannelHandlerContext ctx, Throwable e) {
        return true;
    }
}
