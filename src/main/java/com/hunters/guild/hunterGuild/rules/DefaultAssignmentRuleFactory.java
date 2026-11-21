package com.hunters.guild.hunterGuild.rules;

import org.springframework.stereotype.Component;

@Component
public class DefaultAssignmentRuleFactory implements AssignmentRuleFactory {

    @Override
    public AssignmentRule create(RuleType type) {
        return switch (type) {
            case RANK -> new RankAssignmentRule();
        };
    }
}
