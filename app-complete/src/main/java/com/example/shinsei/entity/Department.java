package com.example.shinsei.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "departments")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private String name;

    private String extension;

    // JPA がインスタンスを作るために使う。アプリのコードからは使わない
    protected Department() {
    }

    public Department(String code, String name, String extension) {
        this.code = code;
        this.name = name;
        this.extension = extension;
    }

    public void update(String code, String name, String extension) {
        this.code = code;
        this.name = name;
        this.extension = extension;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getExtension() {
        return extension;
    }
}
