package io.github.hemant.toggle.flag;

import io.github.hemant.toggle.common.BaseEntity;
import io.github.hemant.toggle.project.Project;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "flag")
public class Flag extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id")
    private Project project;

    @Column(nullable = false, length = 64)
    private String key;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    protected Flag() {
        // required by JPA
    }

    public Flag(Project project, String key, String name, String description) {
        this.project = project;
        this.key = key;
        this.name = name;
        this.description = description;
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

    public String getDescription() {
        return description;
    }

    public void updateDetails(String name, String description) {
        this.name = name;
        this.description = description;
    }
}