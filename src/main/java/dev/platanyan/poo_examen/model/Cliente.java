package dev.platanyan.poo_examen.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Cliente {

    public static final int MAX_EQUIPOS_POR_CLIENTE = 4;

    private String rut;
    private String nombreCompleto;
    private String contacto;
    private final List<EquipoGamer> equipos = new ArrayList<>();

    public Cliente(String rut, String nombreCompleto, String contacto) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setContacto(contacto);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = validarYNormalizarRut(rut);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getContacto() {
        return contacto;
    }

    public void setContacto(String contacto) {
        if (contacto == null || contacto.isBlank()) {
            throw new IllegalArgumentException("El contacto es obligatorio.");
        }
        String limpio = contacto.trim();

        // Revisa si es un teléfono de exactamente 9 dígitos
        boolean esTelefono9 = limpio.matches("[0-9]{9}");

        // Busca la posición del '@' para validar un formato básico de correo
        int arroba = limpio.indexOf('@');

        // Es correo válido si no tiene espacios, tiene '@' después del primer carácter,
        // tiene un punto '.' después del '@' y no termina en punto
        boolean esCorreo = !limpio.contains(" ")
                && arroba > 0
                && limpio.indexOf('.', arroba) > arroba + 1
                && !limpio.endsWith(".");

        // Si no cumple ni como teléfono de 9 dígitos ni como correo, rechaza el dato
        if (!esTelefono9 && !esCorreo) {
            throw new IllegalArgumentException("Ingresa un correo válido o un teléfono de 9 dígitos.");
        }

        // Guarda el valor ya validado y limpio en el atributo
        this.contacto = limpio;
    }
    public List<EquipoGamer> getEquipos() {
        return Collections.unmodifiableList(equipos);
    }

    public void asociarEquipo(EquipoGamer equipo) {
        if (equipo == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo.");
        }
        if (equipos.contains(equipo)) {
            return;
        }
        if (equipos.size() >= MAX_EQUIPOS_POR_CLIENTE) {
            throw new IllegalStateException("Máximo de " + MAX_EQUIPOS_POR_CLIENTE + " equipos por cliente.");
        }
        equipos.add(equipo);
    }

    public void desasociarEquipo(EquipoGamer equipo) {
        equipos.remove(equipo);
    }

    public static String validarYNormalizarRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT es obligatorio.");
        }

        // Limpia el texto: quita puntos y espacios, recorta los bordes y pasa a mayúscula (por si viene 'k')
        String limpio = rut.replace(".", "").replace(" ", "").trim().toUpperCase();

        // Si viene sin guion (ej: 184567892), inserta el guion antes del último carácter
        if (!limpio.contains("-") && limpio.length() >= 8) {
            // Calcula la posición donde va el guion (justo antes del dígito verificador)
            int corte = limpio.length() - 1;
            // Une la parte numérica + "-" + el dígito verificador (ej: "18456789" + "-" + "2")
            limpio = limpio.substring(0, corte) + "-" + limpio.charAt(corte);
        }

        // Verifica que el formato final sea válido: 7 u 8 números, un guion y un número del 0 al 9 o la letra K
        if (!limpio.matches("^[0-9]{7,8}-[0-9K]$")) {
            throw new IllegalArgumentException("Formato de RUT inválido (ej: 12345678-9).");
        }

        return limpio;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}