package com.hunters.guild.hunterGuild.events;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

@Component
public class HunterEventBus {

    private final List<Consumer<HunterStatusChanged>> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(Consumer<HunterStatusChanged> listener) {
        listeners.add(listener);
    }

    public void publish(HunterStatusChanged event) {
        for (Consumer<HunterStatusChanged> listener : listeners) {
            listener.accept(event);
        }
    }
}
