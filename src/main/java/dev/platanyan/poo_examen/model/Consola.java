package dev.platanyan.poo_examen.model;

import java.util.List;

public class Consola extends EquipoGamer implements Garantizable {

    public static final String PREFIJO_CODIGO = "CO";
    public static final int CAPACIDAD_MIN_GB = 32;
    public static final int CAPACIDAD_MAX_GB = 4096;
    public static final int COSTO_BASE_SERVICIO = 25_000;
    public static final int RECARGO_LECTOR_DISCOS = 8_000;
    public static final int RECARGO_CAPACIDAD_SUPERIOR = 5_000;
    public static final int UMBRAL_CAPACIDAD_GB = 1000;
    public static final int DIAS_GARANTIA = 90;

    public static final List<String> ALMACENAMIENTOS_PERMITIDOS = List.of(
            "Lector de discos", "Solo digital", "Híbrida"
    );

    private String tipoAlmacenamiento;
    private int capacidadGb;

    public Consola(String codigoOrden, String marca, String modelo, int precioBaseRevision,
                   Cliente cliente, String tipoAlmacenamiento, int capacidadGb) {
        super(codigoOrden, PREFIJO_CODIGO, marca, modelo, precioBaseRevision, cliente);
        setTipoAlmacenamiento(tipoAlmacenamiento);
        setCapacidadGb(capacidadGb);
    }

    public Consola(String codigoOrden, String marca, String modelo, int precioBaseRevision,
                   EstadoOrden estado, Cliente cliente, String tipoAlmacenamiento, int capacidadGb) {
        super(codigoOrden, PREFIJO_CODIGO, marca, modelo, precioBaseRevision, estado, cliente);
        setTipoAlmacenamiento(tipoAlmacenamiento);
        setCapacidadGb(capacidadGb);
    }

    public String getTipoAlmacenamiento() {
        return tipoAlmacenamiento;
    }

    public void setTipoAlmacenamiento(String tipoAlmacenamiento) {
        if (tipoAlmacenamiento == null || !ALMACENAMIENTOS_PERMITIDOS.contains(tipoAlmacenamiento.trim())) {
            throw new IllegalArgumentException(
                    "Almacenamiento inválido. Opciones: " + String.join(", ", ALMACENAMIENTOS_PERMITIDOS) + "."
            );
        }
        this.tipoAlmacenamiento = tipoAlmacenamiento.trim();
    }

    public int getCapacidadGb() {
        return capacidadGb;
    }

    public void setCapacidadGb(int capacidadGb) {
        if (capacidadGb < CAPACIDAD_MIN_GB || capacidadGb > CAPACIDAD_MAX_GB) {
            throw new IllegalArgumentException(
                    "La capacidad debe estar entre " + CAPACIDAD_MIN_GB + " y " + CAPACIDAD_MAX_GB + " GB."
            );
        }
        this.capacidadGb = capacidadGb;
    }

    @Override
    public String getTipo() {
        return "Consola";
    }

    @Override
    public String getDetalleEspecifico() {
        return tipoAlmacenamiento + " | " + capacidadGb + " GB";
    }

    @Override
    public int calcularCostoServicio() {
        int total = COSTO_BASE_SERVICIO;
        if ("Lector de discos".equals(tipoAlmacenamiento)) {
            total += RECARGO_LECTOR_DISCOS;
        }
        if (capacidadGb > UMBRAL_CAPACIDAD_GB) {
            total += RECARGO_CAPACIDAD_SUPERIOR;
        }
        return total;
    }

    @Override
    public int obtenerDiasGarantia() {
        return DIAS_GARANTIA;
    }

    @Override
    public String generarDetalleGarantia() {
        return DIAS_GARANTIA + " días de garantía por reparación de hardware en consola.";
    }
}
