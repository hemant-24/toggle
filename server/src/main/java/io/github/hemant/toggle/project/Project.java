package io.github.hemant.toggle.project;

import io.github.hemant.toggle.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "project")
public class Project extends BaseEntity {

    @Column(nullable = false, unique = true, length = 64)
    private String key;

    @Column(nullable = false, length = 100)
    private String name;

    protected Project() {
        // required by JPA
    }

    public Project(String key, String name) {
        this.key = key;
        this.name = name;
    }

    public String getKey() {
        return key;
    }

    public String getName() {
        return name;
    }

    public void rename(String name) {
        this.name = name;
    }
}