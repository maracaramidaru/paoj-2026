package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.model;

public final class ISBN {
    private final String code;

    public ISBN(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Codul ISBN nu poate fi gol.");
        }
        this.code = code.trim();
    }

    public String getCode() {
        return code;
    }

    @Override
    public String toString() {
        return "ISBN{" + code + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ISBN)) return false;
        ISBN isbn = (ISBN) o;
        return code.equals(isbn.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }
}
