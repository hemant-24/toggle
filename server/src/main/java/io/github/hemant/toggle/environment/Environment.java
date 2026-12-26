package io.github.hemant.toggle.environment;

import io.github.hemant.toggle.common.BaseEntity;
import io.github.hemant.toggle.project.Project;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "environment")
public class Environment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id")
    private Project project;

    @Column(nullable = false, length = 64)
    private String key;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 64)
    private String apiKey;

    protected Environment() {
        // required by JPA
    }

    public Environment(Project project, String key, String name, String apiKey) {
        this.project = project;
        this.key = key;
        this.name = name;
        this.apiKey = apiKey;
    }

    public Project getProject() {
        return project;
    }

    public String getKey() {
        return key;
    }

    public String getName() {
        return name;
    }

    public String getApiKey() {
        return apiKey;
    }
    public void rotateApiKey(String newApiKey) {
        this.apiKey = newApiKey;
    }
}