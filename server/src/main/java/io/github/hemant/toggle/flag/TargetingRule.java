package io.github.hemant.toggle.flag;

import io.github.hemant.toggle.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Entity
@Table(name = "targeting_rule")
public class TargetingRule extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flag_config_id")
    private FlagConfig flagConfig;

    @Column(nullable = false)
    private int priority;

    @Column(nullable = false, length = 64)
    private String attribute;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Operator operator;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "rule_values", nullable = false, columnDefinition = "text[]")
    private List<String> values;

    @Column(nullable = false)
    private boolean serve;

    protected TargetingRule() {
        // required by JPA
    }

    TargetingRule(FlagConfig flagConfig, int priority, String attribute, Operator operator,
                  List<String> values, boolean serve) {
        this.flagConfig = flagConfig;
        this.priority = priority;
        this.attribute = attribute;
        this.operator = operator;
        this.values = List.copyOf(values);
        this.serve = serve;
    }

    public FlagConfig getFlagConfig() {
        return flagConfig;
    }

    public int getPriority() {
        return priority;
    }

    public String getAttribute() {
        return attribute;
    }

    public Operator getOperator() {
        return operator;
    }

    public List<String> getValues() {
        return values;
    }

    public boolean getServe() {
        return serve;
    }
}