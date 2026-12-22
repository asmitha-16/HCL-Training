package com.campus.library.books.model;

public class AuthorEntity {
    private final String id;
    private String name;
    private String department;

    public AuthorEntity(String id, String name, String department) {
        this.id = id;
        this.name = name;
        this.department = department;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}
