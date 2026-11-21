package com.hunters.guild.hunterGuild.rules;

public interface AssignmentRuleVisitor {

    void visit(RankAssignmentRule rule, AssignmentContext context);
}
