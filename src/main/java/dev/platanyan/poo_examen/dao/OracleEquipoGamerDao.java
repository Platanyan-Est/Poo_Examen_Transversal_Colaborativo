package dev.platanyan.poo_examen.dao;

import dev.platanyan.poo_examen.conexion.ConexionBD;
import dev.platanyan.poo_examen.model.Cliente;
import dev.platanyan.poo_examen.model.Consola;
import dev.platanyan.poo_examen.model.EquipoGamer;
import dev.platanyan.poo_examen.model.EstadoOrden;
import dev.platanyan.poo_examen.model.Periferico;
import dev.platanyan.poo_examen.model.VideojuegoFisico;
import dev.platanyan.poo_examen.repository.PersistenciaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OracleEquipoGamerDao implements EquipoGamerDao {

    private static final String SQL_SELECT_ALL =
            "SELECT e.codigo_orden, e.tipo_equipo, e.marca, e.modelo, e.precio_base_revision, " +
                    "       e.estado, e.rut_cliente, " +
                    "       c.tipo_almacenamiento, c.capacidad_gb, " +
                    "       p.categoria, p.tipo_conexion, " +
                    "       v.plataforma, v.anio_lanzamiento " +
                    "FROM equipo_gamer e " +
                    "LEFT JOIN consola c ON e.codigo_orden = c.codigo_orden " +
                    "LEFT JOIN periferico p ON e.codigo_orden = p.codigo_orden " +
                    "LEFT JOIN videojuego_fisico v ON e.codigo_orden = v.codigo_orden " +
                    "ORDER BY e.codigo_orden";

    private static final String SQL_SELECT_BY_CODIGO = SQL_SELECT_ALL.replace(
            "ORDER BY e.codigo_orden", "WHERE e.codigo_orden = ?"
    );

    private static final String SQL_INSERT_BASE =
            "INSERT INTO equipo_gamer (codigo_orden, tipo_equipo, marca, modelo, precio_base_revision, " +
                    "estado, costo_estimado, rut_cliente) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_INSERT_CONSOLA =
            "INSERT INTO consola (codigo_orden, tipo_almacenamiento, capacidad_gb) VALUES (?, ?, ?)";

    private static final String SQL_INSERT_PERIFERICO =
            "INSERT INTO periferico (codigo_orden, categoria, tipo_conexion) VALUES (?, ?, ?)";

    private static final String SQL_INSERT_VIDEOJUEGO =
            "INSERT INTO videojuego_fisico (codigo_orden, plataforma, anio_lanzamiento) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE_ESTADO =
            "UPDATE equipo_gamer SET estado = ? WHERE codigo_orden = ?";

    private static final String SQL_DELETE_EQUIPO =
            "DELETE FROM equipo_gamer WHERE codigo_orden = ?";

    @Override
    public List<EquipoGamer> listarTodos(List<Cliente> clientesCargados) {
        List<EquipoGamer> equipos = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                EquipoGamer eq = mapearEquipo(rs, clientesCargados);
                equipos.add(eq);
                eq.getCliente().asociarEquipo(eq);
            }
            return equipos;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar equipos.", e);
        }
    }

    @Override
    public Optional<EquipoGamer> buscarPorCodigo(String codigoOrden, List<Cliente> clientesCargados) {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_CODIGO)) {
            ps.setString(1, codigoOrden);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearEquipo(rs, clientesCargados));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar equipo por código.", e);
        }
    }

    @Override
    public boolean insertar(EquipoGamer equipo) {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement psBase = conn.prepareStatement(SQL_INSERT_BASE)) {
            psBase.setString(1, equipo.getCodigoOrden());
            psBase.setString(2, equipo.getTipo());
            psBase.setString(3, equipo.getMarca());
            psBase.setString(4, equipo.getModelo());
            psBase.setInt(5, equipo.getPrecioBaseRevision());
            psBase.setString(6, equipo.getEstado().getNombre());
            psBase.setInt(7, equipo.calcularCostoServicio());
            psBase.setString(8, equipo.getCliente().getRut());
            if (psBase.executeUpdate() == 0) {
                return false;
            }

            if (equipo instanceof Consola consola) {
                try (PreparedStatement psSub = conn.prepareStatement(SQL_INSERT_CONSOLA)) {
                    psSub.setString(1, consola.getCodigoOrden());
                    psSub.setString(2, consola.getTipoAlmacenamiento());
                    psSub.setInt(3, consola.getCapacidadGb());
                    psSub.executeUpdate();
                }
            } else if (equipo instanceof Periferico periferico) {
                try (PreparedStatement psSub = conn.prepareStatement(SQL_INSERT_PERIFERICO)) {
                    psSub.setString(1, periferico.getCodigoOrden());
                    psSub.setString(2, periferico.getCategoria());
                    psSub.setString(3, periferico.getTipoConexion());
                    psSub.executeUpdate();
                }
            } else if (equipo instanceof VideojuegoFisico juego) {
                try (PreparedStatement psSub = conn.prepareStatement(SQL_INSERT_VIDEOJUEGO)) {
                    psSub.setString(1, juego.getCodigoOrden());
                    psSub.setString(2, juego.getPlataforma());
                    psSub.setInt(3, juego.getAnioLanzamiento());
                    psSub.executeUpdate();
                }
            } else {
                throw new IllegalArgumentException("Tipo de equipo no soportado: " + equipo.getTipo());
            }

            return true;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar orden en Oracle.", e);
        }
    }

    @Override
    public boolean actualizarEstado(String codigoOrden, EstadoOrden nuevoEstado) {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_ESTADO)) {
            ps.setString(1, nuevoEstado.getNombre());
            ps.setString(2, codigoOrden);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar estado.", e);
        }
    }

    @Override
    public boolean eliminarPorCodigo(String codigoOrden) {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE_EQUIPO)) {
            ps.setString(1, codigoOrden);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar orden.", e);
        }
    }

    private Cliente buscarCliente(List<Cliente> clientesCargados, String rutCliente) {
        for (Cliente c : clientesCargados) {
            if (c.getRut().equalsIgnoreCase(rutCliente)) {
                return c;
            }
        }
        throw new IllegalStateException("No se encontró el cliente con RUT " + rutCliente + " para la orden.");
    }

    private EquipoGamer mapearEquipo(ResultSet rs, List<Cliente> clientesCargados) throws SQLException {
        String codigo = rs.getString("codigo_orden");
        String tipo = rs.getString("tipo_equipo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int precioBase = rs.getInt("precio_base_revision");
        EstadoOrden estado = EstadoOrden.desdeTexto(rs.getString("estado"));
        Cliente cliente = buscarCliente(clientesCargados, rs.getString("rut_cliente"));

        if ("Consola".equals(tipo)) {
            return new Consola(
                    codigo, marca, modelo, precioBase, estado, cliente,
                    rs.getString("tipo_almacenamiento"),
                    rs.getInt("capacidad_gb")
            );
        } else if ("Periferico".equals(tipo)) {
            return new Periferico(
                    codigo, marca, modelo, precioBase, estado, cliente,
                    rs.getString("categoria"),
                    rs.getString("tipo_conexion")
            );
        } else if ("VideojuegoFisico".equals(tipo)) {
            return new VideojuegoFisico(
                    codigo, marca, modelo, precioBase, estado, cliente,
                    rs.getString("plataforma"),
                    rs.getInt("anio_lanzamiento")
            );
        } else {
            throw new IllegalArgumentException("Tipo de equipo no válido en base de datos: " + tipo);
        }
    }
}