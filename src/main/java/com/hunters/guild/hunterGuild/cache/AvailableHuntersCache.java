package com.hunters.guild.hunterGuild.cache;

import com.hunters.guild.hunterGuild.domain.dto.HunterStatus;
import com.hunters.guild.hunterGuild.entity.HunterEntity;
import com.hunters.guild.hunterGuild.events.HunterEventBus;
import com.hunters.guild.hunterGuild.repository.HunterRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AvailableHuntersCache {

    private final HunterRepository hunterRepository;

    private volatile List<HunterEntity> cached;

    public AvailableHuntersCache(HunterRepository hunterRepository, HunterEventBus eventBus) {
        this.hunterRepository = hunterRepository;
        eventBus.subscribe(event -> invalidate());
    }

    public List<HunterEntity> get() {
        List<HunterEntity> snapshot = cached;
        if (snapshot == null) {
            snapshot = hunterRepository.findAll().stream()
                    .filter(hunter -> HunterStatus.AVAILABLE.name().equals(hunter.getStatus()))
                    .toList();
            cached = snapshot;
        }
        return snapshot;
    }

    public void invalidate() {
        cached = null;
    }
}
