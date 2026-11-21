package com.hunters.guild.hunterGuild.rules;

public interface AssignmentRule {

    RuleType type();

    void accept(AssignmentRuleVisitor visitor, AssignmentContext context);
}
