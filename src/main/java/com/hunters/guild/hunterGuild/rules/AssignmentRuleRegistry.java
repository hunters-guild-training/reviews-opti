package com.hunters.guild.hunterGuild.rules;

import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;

@Component
public class AssignmentRuleRegistry {

    private final Map<RuleType, AssignmentRule> rules = new EnumMap<>(RuleType.class);

    public AssignmentRuleRegistry(AssignmentRuleFactory factory) {
        for (RuleType type : RuleType.values()) {
            rules.put(type, factory.create(type));
        }
    }

    public Collection<AssignmentRule> all() {
        return rules.values();
    }
}
