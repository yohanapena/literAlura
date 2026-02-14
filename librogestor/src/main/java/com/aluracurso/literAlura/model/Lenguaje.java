package com.aluracurso.literAlura.model;

public enum Lenguaje {

    EN("en", "Inglés"),
    ES("es", "Español"),
    FR("fr", "Francés"),
    PT("pt", "Portugués"),
    DE("de", "Alemán"),
    IT("it", "Italiano");

    private final String codigo;
    private final String descripcion;

    Lenguaje(String codigo, String descripcion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    // 🔑 Método CLAVE
    public static Lenguaje fromCodigo(String codigo) {
        for (Lenguaje l : Lenguaje.values()) {
            if (l.codigo.equalsIgnoreCase(codigo)) {
                return l;
            }
        }
        throw new IllegalArgumentException("Lenguaje no soportado: " + codigo);
    }
}
