package com.example.serviciobytefix.model;

public enum EstadoPantalla {
    INTACTA("Intacta"),
    TRIZADA("Trizada"),
    SIN_IMAGEN("Sin imagen");

    private final String descripcion;

    EstadoPantalla(String descripcion) {
        this.descripcion = descripcion;
    }

    public boolean requiereCambio() {
        return this == TRIZADA || this == SIN_IMAGEN;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}