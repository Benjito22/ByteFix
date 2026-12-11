package com.example.serviciobytefix.model;

public class Smartphone extends Ticketdesoporte {
    public static final String TIPO = "Smartphone";
    public static final String PREFIJO = "SM";
    private static final double COSTO_BASE = 18000;
    private static final double COSTO_PANTALLA = 35000;
    private static final int DIAS_GARANTIA = 60;

    private int almacenamiento;
    private EstadoPantalla estadoPantalla;

    public Smartphone(String codigo, String marca, String modelo, String fallaReportada,
                      Cliente cliente, int almacenamiento, EstadoPantalla estadoPantalla) {
        super(codigo, marca, modelo, fallaReportada, cliente);
        setAlmacenamiento(almacenamiento);
        setEstadoPantalla(estadoPantalla);
    }

    public Smartphone(int id, String codigo, String marca, String modelo, String fallaReportada,
                      EstadoTicket estado, Cliente cliente, int almacenamiento, EstadoPantalla estadoPantalla) {
        super(id, codigo, marca, modelo, fallaReportada, estado, cliente);
        setAlmacenamiento(almacenamiento);
        setEstadoPantalla(estadoPantalla);
    }

    public int getAlmacenamiento() { return almacenamiento; }

    public void setAlmacenamiento(int almacenamiento) {
        if (almacenamiento < 32 || almacenamiento > 1024) {
            throw new IllegalArgumentException("Error: El almacenamiento debe estar entre 32 y 1024 GB.");
        }
        this.almacenamiento = almacenamiento;
    }

    public EstadoPantalla getEstadoPantalla() { return estadoPantalla; }

    public void setEstadoPantalla(EstadoPantalla estadoPantalla) {
        if (estadoPantalla == null) {
            throw new IllegalArgumentException("Error: Debe seleccionar un estado de pantalla válido.");
        }
        this.estadoPantalla = estadoPantalla;
    }

    @Override public String getTipo() { return TIPO; }
    @Override public String getPrefijoCodigo() { return PREFIJO; }

    @Override
    public double calcularCostoReparacion() {
        return estadoPantalla.requiereCambio() ? COSTO_BASE + COSTO_PANTALLA : COSTO_BASE;
    }

    @Override
    public int calcularDiasGarantia() {
        return DIAS_GARANTIA;
    }
}