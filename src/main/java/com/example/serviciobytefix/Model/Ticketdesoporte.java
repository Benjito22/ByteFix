package com.example.serviciobytefix.model;

public abstract class Ticketdesoporte implements Garantizable {
    private int id;
    private String codigo;
    private String marca;
    private String modelo;
    private String fallaReportada;
    private EstadoTicket estado;
    private Cliente cliente;

    protected Ticketdesoporte(String codigo, String marca, String modelo, String fallaReportada, Cliente cliente) {
        setCodigo(codigo);
        setMarca(marca);
        setModelo(modelo);
        setFallaReportada(fallaReportada);
        setCliente(cliente);
        this.estado = EstadoTicket.INGRESADO;
    }

    protected Ticketdesoporte(int id, String codigo, String marca, String modelo,
                              String fallaReportada, EstadoTicket estado, Cliente cliente) {
        this(codigo, marca, modelo, fallaReportada, cliente);
        setId(id);
        setEstado(estado);
    }

    public abstract String getTipo();
    public abstract String getPrefijoCodigo();
    public abstract double calcularCostoReparacion();

    public int getId() { return id; }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("Error: El ID del ticket no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() { return codigo; }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Error: El campo 'Código' es obligatorio y no puede quedar vacío.");
        }
        String limpio = codigo.trim().toUpperCase();
        String prefijo = getPrefijoCodigo();
        if (!limpio.matches("^" + prefijo + "-\\d{6}$")) {
            throw new IllegalArgumentException(
                    "Error: El código de " + getTipo() + " debe tener formato " + prefijo + "-NNNNNN (ej. " + prefijo + "-100234).");
        }
        this.codigo = limpio;
    }

    public String getMarca() { return marca; }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("Error: El campo 'Marca' es obligatorio y no puede quedar vacío.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() { return modelo; }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("Error: El campo 'Modelo' es obligatorio y no puede quedar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public String getFallaReportada() { return fallaReportada; }

    public void setFallaReportada(String fallaReportada) {
        if (fallaReportada == null || fallaReportada.isBlank()) {
            throw new IllegalArgumentException("Error: El campo 'Falla reportada' es obligatorio y no puede quedar vacío.");
        }
        this.fallaReportada = fallaReportada.trim();
    }

    public EstadoTicket getEstado() { return estado; }

    public void setEstado(EstadoTicket estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Error: Debe seleccionar un estado válido.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() { return cliente; }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Error: Debe asociar un cliente al ticket.");
        }
        this.cliente = cliente;
    }
}