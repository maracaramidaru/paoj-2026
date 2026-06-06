package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.model;

public class Librarian extends User {

    private String department;

    public Librarian(int id, String fullName, String department) {
        super(id, fullName);
        this.department = department;
    }

    @Override
    public String getRol() {
        return "Bibliotecar";
    }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    @Override
    public String toString() {
        return "Librarian{id=" + id + ", nume=" + fullName + ", departament=" + department + "}";
    }

    @Override
    public boolean equals(Object o) {
        return super.equals(o);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
