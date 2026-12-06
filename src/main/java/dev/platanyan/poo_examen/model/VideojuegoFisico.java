package dev.platanyan.poo_examen.model;

import java.util.List;

public class VideojuegoFisico extends EquipoGamer {

    public static final String PREFIJO_CODIGO = "VJ";
    public static final int ANIO_MIN = 1985;
    public static final int ANIO_MAX = 2026;
    public static final int ANIO_CORTE_RETRO = 2010;
    public static final int COSTO_BASE_SERVICIO = 6_000;
    public static final int RECARGO_RETRO = 4_000;

    public static final List<String> PLATAFORMAS_PERMITIDAS = List.of(
            "PlayStation", "Xbox", "Nintendo"
    );

    private String plataforma;
    private int anioLanzamiento;

    public VideojuegoFisico(String codigoOrden, String marca, String modelo, int precioBaseRevision,
                            Cliente cliente, String plataforma, int anioLanzamiento) {
        super(codigoOrden, PREFIJO_CODIGO, marca, modelo, precioBaseRevision, cliente);
        setPlataforma(plataforma);
        setAnioLanzamiento(anioLanzamiento);
    }

    public VideojuegoFisico(String codigoOrden, String marca, String modelo, int precioBaseRevision,
                            EstadoOrden estado, Cliente cliente, String plataforma, int anioLanzamiento) {
        super(codigoOrden, PREFIJO_CODIGO, marca, modelo, precioBaseRevision, estado, cliente);
        setPlataforma(plataforma);
        setAnioLanzamiento(anioLanzamiento);
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        if (plataforma == null || !PLATAFORMAS_PERMITIDAS.contains(plataforma.trim())) {
            throw new IllegalArgumentException(
                    "Plataforma inválida. Opciones: " + String.join(", ", PLATAFORMAS_PERMITIDAS) + "."
            );
        }
        this.plataforma = plataforma.trim();
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    public void setAnioLanzamiento(int anioLanzamiento) {
        if (anioLanzamiento < ANIO_MIN || anioLanzamiento > ANIO_MAX) {
            throw new IllegalArgumentException(
                    "El año debe estar entre " + ANIO_MIN + " y " + ANIO_MAX + "."
            );
        }
        this.anioLanzamiento = anioLanzamiento;
    }

    public boolean esRetro() {
        return anioLanzamiento < ANIO_CORTE_RETRO;
    }

    @Override
    public String getTipo() {
        return "VideojuegoFisico";
    }

    @Override
    public String getDetalleEspecifico() {
        return plataforma + " | Año " + anioLanzamiento + (esRetro() ? " (Retro)" : "");
    }

    @Override
    public int calcularCostoServicio() {
        int total = COSTO_BASE_SERVICIO;
        if (esRetro()) {
            total += RECARGO_RETRO;
        }
        return total;
    }
}