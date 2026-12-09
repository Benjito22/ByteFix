package com.example.serviciobytefix.Model;

public class Computador extends Ticketdesoporte implements Garantizable{

    private static final double COSTO_BASE = 25000;
    private static final double COSTO_RESPALDO = 15000;

    private int memoria;
    private boolean respaldoDatos;

    //CONSTRUCTORES, GETTER & SETTER
    public Computador() {
    }

    public Computador(String marca, String modelo, boolean fallaReportada, boolean respaldoDatos, int memoria) {
        super(marca, modelo, fallaReportada);
        setMemoria(memoria);
        setRespaldoDatos(respaldoDatos);
    }

    public int getMemoria() {
        return memoria;
    }

    public void setMemoria(int memoria) {
        if (memoria < 4 || memoria > 128)
            throw new IllegalArgumentException("Error: La memoria RAM debe estar entre 4 y 128 GB");

        this.memoria = memoria;
    }

    public boolean isRespaldoDatos() {
        return respaldoDatos;
    }

    public void setRespaldoDatos(boolean respaldoDatos) {
        this.respaldoDatos = respaldoDatos;
    }

    //METODOS
    @Override
    public double calcularCostoReparacion() {
        if (respaldoDatos) {
            return COSTO_BASE + COSTO_RESPALDO;
        }
        return COSTO_BASE;
    }

    @Override
    public void calculoGarantiaPostReparacion() {

    }
}

