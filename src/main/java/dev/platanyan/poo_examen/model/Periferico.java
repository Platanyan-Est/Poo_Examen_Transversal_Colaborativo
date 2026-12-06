package dev.platanyan.poo_examen.model;

import java.util.List;

public class Periferico extends EquipoGamer implements Garantizable {

    public static final String PREFIJO_CODIGO = "PE";
    public static final int COSTO_BASE_SERVICIO = 12_000;
    public static final int RECARGO_INALAMBRICO = 4_000;
    public static final int RECARGO_CONTROL_MANDO = 3_000;
    public static final int DIAS_GARANTIA = 30;

    public static final List<String> CATEGORIAS_PERMITIDAS = List.of(
            "Control / Mando", "Audífonos", "Teclado", "Mouse"
    );
    public static final List<String> CONEXIONES_PERMITIDAS = List.of(
            "Cableado", "Inalámbrico"
    );

    private String categoria;
    private String tipoConexion;

    public Periferico(String codigoOrden, String marca, String modelo, int precioBaseRevision,
                      Cliente cliente, String categoria, String tipoConexion) {
        super(codigoOrden, PREFIJO_CODIGO, marca, modelo, precioBaseRevision, cliente);
        setCategoria(categoria);
        setTipoConexion(tipoConexion);
    }

    public Periferico(String codigoOrden, String marca, String modelo, int precioBaseRevision,
                      EstadoOrden estado, Cliente cliente, String categoria, String tipoConexion) {
        super(codigoOrden, PREFIJO_CODIGO, marca, modelo, precioBaseRevision, estado, cliente);
        setCategoria(categoria);
        setTipoConexion(tipoConexion);
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (categoria == null || !CATEGORIAS_PERMITIDAS.contains(categoria.trim())) {
            throw new IllegalArgumentException(
                    "Categoría inválida. Opciones: " + String.join(", ", CATEGORIAS_PERMITIDAS) + "."
            );
        }
        this.categoria = categoria.trim();
    }

    public String getTipoConexion() {
        return tipoConexion;
    }

    public void setTipoConexion(String tipoConexion) {
        if (tipoConexion == null || !CONEXIONES_PERMITIDAS.contains(tipoConexion.trim())) {
            throw new IllegalArgumentException(
                    "Conexión inválida. Opciones: " + String.join(", ", CONEXIONES_PERMITIDAS) + "."
            );
        }
        this.tipoConexion = tipoConexion.trim();
    }

    @Override
    public String getTipo() {
        return "Periferico";
    }

    @Override
    public String getDetalleEspecifico() {
        return categoria + " | " + tipoConexion;
    }

    @Override
    public int calcularCostoServicio() {
        int total = COSTO_BASE_SERVICIO;
        if ("Inalámbrico".equals(tipoConexion)) {
            total += RECARGO_INALAMBRICO;
        }
        if ("Control / Mando".equals(categoria)) {
            total += RECARGO_CONTROL_MANDO;
        }
        return total;
    }

    @Override
    public int obtenerDiasGarantia() {
        return DIAS_GARANTIA;
    }

    @Override
    public String generarDetalleGarantia() {
        return DIAS_GARANTIA + " días de garantía por cambio de componentes en periférico.";
    }
}
