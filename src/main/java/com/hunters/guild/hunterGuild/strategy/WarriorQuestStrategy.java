package com.hunters.guild.hunterGuild.strategy;

import com.hunters.guild.hunterGuild.entity.HunterEntity;
import com.hunters.guild.hunterGuild.entity.QuestEntity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(3)
public class WarriorQuestStrategy implements AssignmentStrategy {

    @Override
    public boolean supports(HunterEntity hunter, QuestEntity quest) {
        return quest.getDangerLevel() >= 6 && "Warrior".equals(hunter.getHunterClass());
    }

    @Override
    public void check(HunterEntity hunter, QuestEntity quest) {
        if (hunter.getStrength() == null || hunter.getStrength() < 5) {
            throw new IllegalArgumentException("Pas assez de force");
        }
    }
}
