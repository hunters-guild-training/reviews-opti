package com.hunters.guild.hunterGuild.strategy;

import com.hunters.guild.hunterGuild.entity.HunterEntity;
import com.hunters.guild.hunterGuild.entity.QuestEntity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(Integer.MAX_VALUE)
public class NoRequirementStrategy implements AssignmentStrategy {

    @Override
    public boolean supports(HunterEntity hunter, QuestEntity quest) {
        return true;
    }

    @Override
    public void check(HunterEntity hunter, QuestEntity quest) {
        // aucune exigence particulière
    }
}
