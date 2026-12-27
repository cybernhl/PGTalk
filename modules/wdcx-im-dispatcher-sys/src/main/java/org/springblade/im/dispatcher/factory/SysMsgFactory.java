package org.springblade.im.dispatcher.factory;

import org.springblade.im.dispatcher.handler.base.SysMsgHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 系统消息处理工厂类
 *
 * @author Tyd
 * @date 2020/11/19 14:54
 */
@Component
public class SysMsgFactory {

    @Autowired
    private List<SysMsgHandler> strategies;

    @Autowired
    private SysMsgHandler otherSysMsgHandler;

    public SysMsgHandler getSysMsgService(Integer messageType) {
        for (SysMsgHandler strategy : strategies) {
            if (strategy.isMessageStrategy(messageType)) {
                return strategy;
            }
        }
        return otherSysMsgHandler;
    }
}
