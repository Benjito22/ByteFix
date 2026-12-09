package com.example.serviciobytefix.Model;

public class Cliente {
    private String rut;
    private String dv;
    private String nombre_completo;
    private String correo;

    public Cliente() {
    }

    public Cliente(String rut, String dv, String nombre_completo, String correo) {
        setRut(rut);
        setDv(dv);
        setNombre_completo(nombre_completo);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getDv() {
        return dv;
    }

    public void setDv(String dv) {
        this.dv = dv;
    }

    public String getNombre_completo() {
        return nombre_completo;
    }

    public void setNombre_completo(String nombre_completo) {
        this.nombre_completo = nombre_completo;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }
}
