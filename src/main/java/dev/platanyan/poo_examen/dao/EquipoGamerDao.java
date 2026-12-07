package dev.platanyan.poo_examen.dao;

import dev.platanyan.poo_examen.model.Cliente;
import dev.platanyan.poo_examen.model.EquipoGamer;
import dev.platanyan.poo_examen.model.EstadoOrden;
import java.util.List;
import java.util.Optional;

public interface EquipoGamerDao {
    List<EquipoGamer> listarTodos(List<Cliente> clientesCargados);
    Optional<EquipoGamer> buscarPorCodigo(String codigoOrden, List<Cliente> clientesCargados);
    boolean insertar(EquipoGamer equipo);
    boolean actualizarEstado(String codigoOrden, EstadoOrden nuevoEstado);
    boolean eliminarPorCodigo(String codigoOrden);
}