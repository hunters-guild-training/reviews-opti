package com.hunters.guild.hunterGuild.rules;

public class RankAssignmentRule implements AssignmentRule {

    @Override
    public RuleType type() {
        return RuleType.RANK;
    }

    @Override
    public void accept(AssignmentRuleVisitor visitor, AssignmentContext context) {
        visitor.visit(this, context);
    }

    public boolean isSatisfied(AssignmentContext context) {
        return context.hunter().getRank() + 2 >= context.quest().getDangerLevel();
    }
}
