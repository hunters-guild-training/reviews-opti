package com.hunters.guild.hunterGuild.rules;

import com.hunters.guild.hunterGuild.entity.HunterEntity;
import com.hunters.guild.hunterGuild.entity.QuestEntity;

public record AssignmentContext(HunterEntity hunter, QuestEntity quest) {
}
