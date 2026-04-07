package com.mcr.framework;

import lombok.extern.slf4j.Slf4j;
import org.redisson.api.ObjectListener;
import org.redisson.api.listener.MapExpiredListener;
import org.redisson.api.listener.MapPutListener;
import org.redisson.api.listener.MapRemoveListener;
import org.redisson.api.listener.MessageListener;

@Slf4j
public class MyListener implements
        MapPutListener,
                MapRemoveListener,
                MapExpiredListener {

//    @Override
//    public void onMessage(CharSequence charSequence, String s) {
//        log.info("Received message from channel: {} {}", charSequence, s);
//    }

    @Override
    public void onPut(String key) {
        log.info("Key added: {}", key);
    }

    @Override
    public void onRemove(String key) {
        log.info("Key removed: {}", key);
    }

    @Override
    public void onExpired(String key) {
        log.info("Key expired: {}", key);
    }

}
