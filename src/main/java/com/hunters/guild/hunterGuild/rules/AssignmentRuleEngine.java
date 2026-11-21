package com.hunters.guild.hunterGuild.rules;

import org.springframework.stereotype.Component;

@Component
public class AssignmentRuleEngine implements AssignmentRuleVisitor {

    private final AssignmentRuleRegistry registry;

    public AssignmentRuleEngine(AssignmentRuleRegistry registry) {
        this.registry = registry;
    }

    public void validate(AssignmentContext context) {
        for (AssignmentRule rule : registry.all()) {
            rule.accept(this, context);
        }
    }

    @Override
    public void visit(RankAssignmentRule rule, AssignmentContext context) {
        if (!rule.isSatisfied(context)) {
            throw new IllegalArgumentException("Chasseur trop faible !");
        }
    }
}
