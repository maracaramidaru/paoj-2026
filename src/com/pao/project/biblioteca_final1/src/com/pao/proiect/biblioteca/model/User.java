package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.model;

public abstract class User {
    protected int id;
    protected String fullName;

    public User(int id, String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Numele nu poate fi gol.");
        }
        this.id = id;
        this.fullName = fullName;
    }

    public int getId() { return id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public abstract String getRol();

    @Override
    public String toString() {
        return getRol() + " [ID=" + id + ", Nume=" + fullName + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User user = (User) o;
        return id == user.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
