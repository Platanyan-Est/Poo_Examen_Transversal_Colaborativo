package dev.platanyan.poo_examen.dao;

import dev.platanyan.poo_examen.conexion.ConexionBD;
import dev.platanyan.poo_examen.model.Cliente;
import dev.platanyan.poo_examen.repository.PersistenciaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OracleClienteDao implements ClienteDao {

    private static final String SQL_SELECT_ALL =
            "SELECT rut, nombre_completo, contacto FROM cliente ORDER BY nombre_completo";
    private static final String SQL_SELECT_BY_RUT =
            "SELECT rut, nombre_completo, contacto FROM cliente WHERE rut = ?";
    private static final String SQL_INSERT =
            "INSERT INTO cliente (rut, nombre_completo, contacto) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE cliente SET nombre_completo = ?, contacto = ? WHERE rut = ?";
    private static final String SQL_DELETE =
            "DELETE FROM cliente WHERE rut = ?";

    @Override
    public List<Cliente> listarTodos() {
        List<Cliente> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("contacto")
                ));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar clientes.", e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_RUT)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("contacto")
                    ));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar cliente.", e);
        }
    }

    @Override
    public boolean insertar(Cliente cliente) {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getContacto());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar cliente.", e);
        }
    }

    @Override
    public boolean actualizar(Cliente cliente) {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getContacto());
            ps.setString(3, cliente.getRut());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar cliente.", e);
        }
    }

    @Override
    public boolean eliminarPorRut(String rut) {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setString(1, rut);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar cliente.", e);
        }
    }
}
