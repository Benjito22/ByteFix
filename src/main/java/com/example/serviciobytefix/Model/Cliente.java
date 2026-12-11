package com.example.serviciobytefix.model;

public class Cliente {
    private int id;
    private String rut;
    private String nombreCompleto;
    private String correo;

    public Cliente(String rut, String nombreCompleto, String correo) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setCorreo(correo);
    }

    public Cliente(int id, String rut, String nombreCompleto, String correo) {
        setId(id);
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setCorreo(correo);
    }

    public int getId() { return id; }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("Error: El ID del cliente no puede ser negativo.");
        }
        this.id = id;
    }

    public String getRut() { return rut; }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("Error: El campo 'RUT' es obligatorio y no puede quedar vacío.");
        }
        String limpio = rut.trim().replace(".", "").toUpperCase();
        if (!esRutValido(limpio)) {
            throw new IllegalArgumentException("Error: El RUT ingresado no es válido (ej. 12345678-5).");
        }
        this.rut = limpio;
    }

    public String getNombreCompleto() { return nombreCompleto; }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("Error: El campo 'Nombre completo' es obligatorio y no puede quedar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getCorreo() { return correo; }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("Error: El campo 'Correo electrónico' es obligatorio y no puede quedar vacío.");
        }
        String limpio = correo.trim();
        if (!limpio.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$")) {
            throw new IllegalArgumentException("Error: El correo electrónico debe contener '@' y un dominio válido.");
        }
        this.correo = limpio;
    }

    private static boolean esRutValido(String rut) {
        if (!rut.matches("^\\d{7,8}-[0-9K]$")) {
            return false;
        }
        String[] partes = rut.split("-");
        int cuerpo = Integer.parseInt(partes[0]);
        String dv = partes[1];

        int suma = 0;
        int mult = 2;
        while (cuerpo > 0) {
            suma += (cuerpo % 10) * mult;
            mult = (mult == 7) ? 2 : mult + 1;
            cuerpo /= 10;
        }
        int resto = 11 - (suma % 11);
        String dvEsperado = (resto == 11) ? "0" : (resto == 10 ? "K" : String.valueOf(resto));
        return dv.equals(dvEsperado);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}