package com.example.serviciobytefix.model;

public class Computador extends Ticketdesoporte {
    public static final String TIPO = "Computador";
    public static final String PREFIJO = "PC";
    private static final double COSTO_BASE = 25000;
    private static final double COSTO_RESPALDO = 15000;
    private static final int DIAS_GARANTIA = 90;

    private int memoria;
    private boolean respaldoDatos;

    public Computador(String codigo, String marca, String modelo, String fallaReportada,
                      Cliente cliente, int memoria, boolean respaldoDatos) {
        super(codigo, marca, modelo, fallaReportada, cliente);
        setMemoria(memoria);
        this.respaldoDatos = respaldoDatos;
    }

    public Computador(int id, String codigo, String marca, String modelo, String fallaReportada,
                      EstadoTicket estado, Cliente cliente, int memoria, boolean respaldoDatos) {
        super(id, codigo, marca, modelo, fallaReportada, estado, cliente);
        setMemoria(memoria);
        this.respaldoDatos = respaldoDatos;
    }

    public int getMemoria() { return memoria; }

    public void setMemoria(int memoria) {
        if (memoria < 4 || memoria > 128) {
            throw new IllegalArgumentException("Error: La memoria RAM debe estar entre 4 y 128 GB.");
        }
        this.memoria = memoria;
    }

    public boolean isRespaldoDatos() { return respaldoDatos; }
    public void setRespaldoDatos(boolean respaldoDatos) { this.respaldoDatos = respaldoDatos; }

    @Override public String getTipo() { return TIPO; }
    @Override public String getPrefijoCodigo() { return PREFIJO; }

    @Override
    public double calcularCostoReparacion() {
        return respaldoDatos ? COSTO_BASE + COSTO_RESPALDO : COSTO_BASE;
    }

    @Override
    public int calcularDiasGarantia() {
        return DIAS_GARANTIA;
    }
}