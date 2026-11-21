package com.hunters.guild.hunterGuild.index;

import com.hunters.guild.hunterGuild.domain.dto.HunterStatus;
import com.hunters.guild.hunterGuild.entity.HunterEntity;
import com.hunters.guild.hunterGuild.repository.HunterRepository;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class HunterIndex {

    private final HunterRepository hunterRepository;

    private Map<String, List<HunterEntity>> byClass;

    public HunterIndex(HunterRepository hunterRepository) {
        this.hunterRepository = hunterRepository;
    }

    public synchronized Map<String, List<HunterEntity>> get() {
        if (byClass == null) {
            rebuild();
        }
        return byClass;
    }

    public synchronized void invalidate() {
        byClass = null;
    }

    private void rebuild() {
        Map<String, List<HunterEntity>> grouped = hunterRepository.findAll().stream()
                .filter(hunter -> HunterStatus.AVAILABLE.name().equals(hunter.getStatus()))
                .collect(Collectors.groupingBy(HunterEntity::getHunterClass));
        grouped.values().forEach(list -> list.sort(Comparator.comparingInt(HunterEntity::getRank).reversed()));
        byClass = grouped;
    }
}
