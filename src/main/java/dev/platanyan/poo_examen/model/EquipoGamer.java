package dev.platanyan.poo_examen.model;

import java.util.List;
import java.util.Objects;

public abstract class EquipoGamer {

    public static final int PRECIO_REVISION_MIN = 5_000;
    public static final int PRECIO_REVISION_MAX = 150_000;
    public static final List<String> MARCAS_PERMITIDAS = List.of(
            "Sony", "Microsoft", "Nintendo", "Logitech", "Razer", "Asus", "Otro"
    );

    private final String codigoOrden;
    private String marca;
    private String modelo;
    private int precioBaseRevision;
    private EstadoOrden estado;
    private Cliente cliente;

    protected EquipoGamer(String codigoOrden, String prefijoEsperado, String marca, String modelo,
                          int precioBaseRevision, Cliente cliente) {
        this.codigoOrden = validarCodigoOrden(codigoOrden, prefijoEsperado);
        setMarca(marca);
        setModelo(modelo);
        setPrecioBaseRevision(precioBaseRevision);
        setCliente(cliente);
        this.estado = EstadoOrden.INGRESADO;
    }

    protected EquipoGamer(String codigoOrden, String prefijoEsperado, String marca, String modelo,
                          int precioBaseRevision, EstadoOrden estado, Cliente cliente) {
        this(codigoOrden, prefijoEsperado, marca, modelo, precioBaseRevision, cliente);
        setEstado(estado);
    }

    public String getCodigoOrden() {
        return codigoOrden;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || !MARCAS_PERMITIDAS.contains(marca.trim())) {
            throw new IllegalArgumentException(
                    "Marca inválida. Permitidas: " + String.join(", ", MARCAS_PERMITIDAS) + "."
            );
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public int getPrecioBaseRevision() {
        return precioBaseRevision;
    }

    public void setPrecioBaseRevision(int precioBaseRevision) {
        if (precioBaseRevision < PRECIO_REVISION_MIN || precioBaseRevision > PRECIO_REVISION_MAX) {
            throw new IllegalArgumentException(
                    "El precio base de revisión debe estar entre $" + PRECIO_REVISION_MIN + " y $" + PRECIO_REVISION_MAX + "."
            );
        }
        this.precioBaseRevision = precioBaseRevision;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrden estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }

    public boolean estaActivoEnTaller() {
        return !EstadoOrden.ENTREGADO.equals(this.estado);
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El equipo debe tener un cliente asociado.");
        }
        this.cliente = cliente;
    }

    public abstract String getTipo();

    public abstract String getDetalleEspecifico();

    public abstract int calcularCostoServicio();

    // Sobrecarga funcional
    public int calcularCostoServicio(int descuentoPesos) {
        if (descuentoPesos < 0) {
            throw new IllegalArgumentException("El descuento no puede ser negativo.");
        }
        return Math.max(0, calcularCostoServicio() - descuentoPesos);
    }

    private static String validarCodigoOrden(String codigo, String prefijoEsperado) {
        if (codigo == null) {
            throw new IllegalArgumentException("El código de orden no puede ser nulo.");
        }
        String limpio = codigo.trim();
        if (!limpio.matches("^GF-[A-Z]{2}-[0-9]{4}$")) {
            throw new IllegalArgumentException("El código debe tener el formato GF-XX-0000 (ej. GF-CO-1042).");
        }
        String prefijoReal = limpio.substring(3, 5);
        if (!prefijoReal.equals(prefijoEsperado)) {
            throw new IllegalArgumentException("El código debe usar el prefijo GF-" + prefijoEsperado + "-XXXX.");
        }
        return limpio;
    }

    ///Devuelve un texto legible en vez de direccion interna (hexa decimal)

    @Override
    public String toString() {
        return codigoOrden + " | " + getTipo() + " | " + marca + " " + modelo + " | " + estado.getNombre();
    }
}