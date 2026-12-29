package com.hunters.guild.hunterGuild.strategy;

import com.hunters.guild.hunterGuild.entity.HunterEntity;
import com.hunters.guild.hunterGuild.entity.QuestEntity;

public interface AssignmentStrategy {

    boolean supports(HunterEntity hunter, QuestEntity quest);

    void check(HunterEntity hunter, QuestEntity quest);
}
