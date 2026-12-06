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
        if (contacto == null) {
            throw new IllegalArgumentException("El contacto es obligatorio.");
        }
        String limpio = contacto.trim();
        boolean esTelefono9 = limpio.matches("^[0-9]{9}$");
        boolean esCorreo = limpio.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
        if (!esTelefono9 && !esCorreo) {
            throw new IllegalArgumentException("Ingresa un correo válido o un teléfono de 9 dígitos.");
        }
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

        String limpio = rut.replace(".", "").replace(" ", "").trim().toUpperCase();

        // Si viene sin guion (ej: 184567892), inserta el guion antes del último carácter
        if (!limpio.contains("-") && limpio.length() >= 8) {
            int corte = limpio.length() - 1;
            limpio = limpio.substring(0, corte) + "-" + limpio.charAt(corte);
        }

        if (!limpio.matches("^[0-9]{7,8}-[0-9K]$")) {
            throw new IllegalArgumentException("Formato de RUT inválido (ej: 18456789-2).");
        }

        return limpio;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}