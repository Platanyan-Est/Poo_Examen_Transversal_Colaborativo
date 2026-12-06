package dev.platanyan.poo_examen.model;

import java.util.List;
import java.util.Objects;

public final class EstadoOrden {

    public static final EstadoOrden INGRESADO = new EstadoOrden("Ingresado", 0);
    public static final EstadoOrden EN_DIAGNOSTICO = new EstadoOrden("En diagnóstico", 1);
    public static final EstadoOrden LISTO_PARA_RETIRO = new EstadoOrden("Listo para retiro", 2);
    public static final EstadoOrden ENTREGADO = new EstadoOrden("Entregado", 3);

    public static final List<EstadoOrden> ORDEN_ESTADOS = List.of(
            INGRESADO,
            EN_DIAGNOSTICO,
            LISTO_PARA_RETIRO,
            ENTREGADO
    );

    private final String nombre;
    private final int indice;

    private EstadoOrden(String nombre, int indice) {
        this.nombre = nombre;
        this.indice = indice;
    }

    public String getNombre() {
        return nombre;
    }

    public int getIndice() {
        return indice;
    }

    public boolean esEstadoFinal() {
        return indice >= ORDEN_ESTADOS.size() - 1;
    }

    public EstadoOrden siguienteEstado() {
        if (esEstadoFinal()) {
            throw new IllegalStateException("La orden ya está en su estado final (" + nombre + ").");
        }
        return ORDEN_ESTADOS.get(indice + 1);
    }

    public static EstadoOrden desdeTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El estado no puede estar vacío.");
        }
        String limpio = texto.trim();
        for (EstadoOrden estado : ORDEN_ESTADOS) {
            if (estado.nombre.equalsIgnoreCase(limpio)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado no válido: " + texto);
    }

    ///Devuelve un texto legible en vez de direccion interna (hexa decimal)
    @Override
    public String toString() {
        return nombre;
    }
}