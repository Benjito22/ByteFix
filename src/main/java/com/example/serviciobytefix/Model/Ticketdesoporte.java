package com.example.serviciobytefix.Model;

public abstract class Ticketdesoporte {
    private String marca;
    private String modelo;
    private boolean fallaReportada;

    public Ticketdesoporte() {
    }

    public Ticketdesoporte(String marca, String modelo, boolean fallaReportada) {
        setMarca(marca);
        setModelo(modelo);
        setFallaReportada(fallaReportada);
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()){
            throw new IllegalArgumentException("La marca no puede ser nulo ni vacio.");
        }
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()){
            throw new IllegalArgumentException("El modelo no puede ser nulo ni vacio.");
        }
        this.modelo = modelo;
    }

    public boolean isFallaReportada() {return fallaReportada;}

    public void setFallaReportada(boolean fallaReportada) {this.fallaReportada = fallaReportada;}

    public abstract double calcularCostoReparacion();

    public double getCostoReparacion() {return calcularCostoReparacion();}

}
