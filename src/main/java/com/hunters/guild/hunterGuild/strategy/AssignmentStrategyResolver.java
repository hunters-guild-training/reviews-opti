package com.hunters.guild.hunterGuild.strategy;

import com.hunters.guild.hunterGuild.entity.HunterEntity;
import com.hunters.guild.hunterGuild.entity.QuestEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AssignmentStrategyResolver {

    private final List<AssignmentStrategy> strategies;

    public AssignmentStrategyResolver(List<AssignmentStrategy> strategies) {
        this.strategies = strategies;
    }

    public AssignmentStrategy resolve(HunterEntity hunter, QuestEntity quest) {
        return strategies.stream()
                .filter(strategy -> strategy.supports(hunter, quest))
                .findFirst()
                .orElseThrow();
    }
}
