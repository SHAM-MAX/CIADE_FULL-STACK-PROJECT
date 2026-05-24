package com.cms.model;

import jakarta.persistence.*;

@Entity
@Table(name = "roles", schema = "monitoring")
public class Role extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name; // ADMIN, ENGINEER, OPERATOR (NO ROLE_ prefix in DB)

    public Role() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

