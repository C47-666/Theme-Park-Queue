package com.cjlu.park.policy;

import com.cjlu.park.domain.Ride;
import com.cjlu.park.domain.Visitor;

import java.util.ArrayList;
import java.util.List;

/**
 * Composite rule: satisfied only when every contained rule is satisfied. Being
 * an AdmissionRule itself, it composes with other composite rules.
 */
public class AllOfRule implements AdmissionRule {

    private final List<AdmissionRule> rules = new ArrayList<>();

    public AllOfRule(AdmissionRule... rules) {
        for (AdmissionRule rule : rules) {
            this.rules.add(rule);
        }
    }

    public AllOfRule add(AdmissionRule rule) {
        rules.add(rule);
        return this;
    }

    @Override
    public boolean isSatisfiedBy(Visitor visitor, Ride ride) {
        for (AdmissionRule rule : rules) {
            if (!rule.isSatisfiedBy(visitor, ride)) {
                return false;
            }
        }
        return true;
    }

    /** The first rule that rejects the visitor, for use in user feedback. */
    public String firstFailure(Visitor visitor, Ride ride) {
        for (AdmissionRule rule : rules) {
            if (!rule.isSatisfiedBy(visitor, ride)) {
                return rule.describe();
            }
        }
        return "";
    }

    @Override
    public String describe() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < rules.size(); i++) {
            if (i > 0) {
                text.append(" and ");
            }
            text.append(rules.get(i).describe());
        }
        return text.toString();
    }
}
