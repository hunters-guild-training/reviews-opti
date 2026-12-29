package com.hunters.guild.hunterGuild.strategy;

import com.hunters.guild.hunterGuild.entity.HunterEntity;
import com.hunters.guild.hunterGuild.entity.QuestEntity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class EliteQuestStrategy implements AssignmentStrategy {

    @Override
    public boolean supports(HunterEntity hunter, QuestEntity quest) {
        return quest.getDangerLevel() >= 10;
    }

    @Override
    public void check(HunterEntity hunter, QuestEntity quest) {
        if (hunter.getRank() < 5 || hunter.getExperience() < 20) {
            throw new IllegalArgumentException("Quête d'élite : chasseur insuffisant");
        }
    }
}
