package dev.platanyan.poo_examen.model;

public class Cliente {

    private String rut;
    private String nombreCompleto;
    private String contacto;

    public Cliente(String rut, String nombreCompleto, String contacto) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setContacto(contacto);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getContacto() {
        return contacto;
    }

    public void setContacto(String contacto) {
        this.contacto = contacto;
    }
}
