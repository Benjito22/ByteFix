package com.example.serviciobytefix.Model;

public class Tablet extends Ticketdesoporte implements Garantizable{

    private static final double COSTO_BASE = 18000;
    private static final double COSTO_PANTALLA = 35000;

    private int almacenamiento;
    private String estadoPantalla;

    //CONSTRUCTORES, GETTER & SETTER
    public Tablet() {
    }

    public Tablet(String marca, String modelo, boolean fallaReportada, int almacenamiento, String estadoPantalla) {
        super(marca, modelo, fallaReportada);
        setAlmacenamiento(almacenamiento);
        setEstadoPantalla(estadoPantalla);
    }

    public int getAlmacenamiento() {
        return almacenamiento;
    }

    public void setAlmacenamiento(int almacenamiento) {
        this.almacenamiento = almacenamiento;
    }

    public String getEstadoPantalla() {
        return estadoPantalla;
    }

    public void setEstadoPantalla(String estadoPantalla) {
        this.estadoPantalla = estadoPantalla;
    }

    //METODOS
    @Override
    public double calcularCostoReparacion() {
        if (estadoPantalla == "trizado" || estadoPantalla == "sin imagen") {
            return COSTO_BASE + COSTO_PANTALLA;
        }
        return COSTO_BASE;
    }

    @Override
    public void calculoGarantiaPostReparacion() {

    }
}
