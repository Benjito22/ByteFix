package com.example.serviciobytefix.model;

public enum EstadoTicket {
    INGRESADO("Ingresado"),
    EN_DIAGNOSTICO("En diagnóstico"),
    EN_REPARACION("En reparación"),
    PRUEBAS_FINALES("Pruebas finales"),
    ENTREGADO("Entregado");

    private final String descripcion;

    EstadoTicket(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean esFinal() {
        return this == ENTREGADO;
    }

    public EstadoTicket siguiente() {
        EstadoTicket[] valores = values();
        return (this.ordinal() + 1 < valores.length) ? valores[this.ordinal() + 1] : null;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}