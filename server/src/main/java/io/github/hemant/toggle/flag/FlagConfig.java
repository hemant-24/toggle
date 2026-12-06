package io.github.hemant.toggle.flag;

import io.github.hemant.toggle.common.BaseEntity;
import io.github.hemant.toggle.environment.Environment;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "flag_config")
public class FlagConfig extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flag_id")
    private Flag flag;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "environment_id")
    private Environment environment;

    @Column(nullable = false)
    private boolean enabled;

    @Column(nullable = false)
    private short rolloutPercentage;

    @OneToMany(mappedBy = "flagConfig", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("priority ASC")
    private List<TargetingRule> rules = new ArrayList<>();

    protected FlagConfig() {
        // required by JPA
    }

    public FlagConfig(Flag flag, Environment environment) {
        this.flag = flag;
        this.environment = environment;
        this.enabled = false;
        this.rolloutPercentage = 100;
    }

    public Flag getFlag() {
        return flag;
    }

    public Environment getEnvironment() {
        return environment;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getRolloutPercentage() {
        return rolloutPercentage;
    }

    public List<TargetingRule> getRules() {
        return Collections.unmodifiableList(rules);
    }

    public void enable() {
        this.enabled = true;
    }

    public void disable() {
        this.enabled = false;
    }

    public void changeRolloutPercentage(int percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Rollout percentage must be between 0 and 100, got " + percentage);
        }
        this.rolloutPercentage = (short) percentage;
    }

    public TargetingRule addRule(int priority, String attribute, Operator operator, List<String> values, boolean serve) {
        TargetingRule rule = new TargetingRule(this, priority, attribute, operator, values, serve);
        rules.add(rule);
        return rule;
    }

    public void removeRule(TargetingRule rule) {
        rules.remove(rule);
    }
}