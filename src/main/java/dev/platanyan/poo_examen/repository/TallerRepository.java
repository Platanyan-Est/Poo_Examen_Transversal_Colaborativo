package dev.platanyan.poo_examen.repository;

import dev.platanyan.poo_examen.dao.EquipoGamerDao;
import dev.platanyan.poo_examen.model.Cliente;
import dev.platanyan.poo_examen.model.Consola;
import dev.platanyan.poo_examen.model.EquipoGamer;
import dev.platanyan.poo_examen.model.EstadoOrden;
import dev.platanyan.poo_examen.model.Periferico;
import dev.platanyan.poo_examen.model.VideojuegoFisico;
import java.util.ArrayList;
import java.util.List;

public class TallerRepository {

    public static final int MAX_CONSOLAS_ACTIVAS = 8;
    public static final int MAX_PERIFERICOS_ACTIVOS = 15;
    public static final int MAX_VIDEOJUEGOS_ACTIVOS = 20;

    private final EquipoGamerDao equipoDao;
    private final List<EquipoGamer> equipos = new ArrayList<>();

    public TallerRepository(EquipoGamerDao equipoDao) {
        if (equipoDao == null) {
            throw new IllegalArgumentException("EquipoGamerDao no puede ser nulo.");
        }
        this.equipoDao = equipoDao;
    }

    public void cargar(List<Cliente> clientesCargados) {
        if (clientesCargados == null) {
            throw new IllegalArgumentException("La lista de clientes no puede ser nula.");
        }
        for (Cliente c : clientesCargados) {
            for (EquipoGamer eq : new ArrayList<>(c.getEquipos())) {
                c.desasociarEquipo(eq);
            }
        }
        equipos.clear();
        equipos.addAll(equipoDao.listarTodos(clientesCargados));
    }

    public List<EquipoGamer> listar() {
        return new ArrayList<>(equipos);
    }

    public EquipoGamer buscarPorCodigo(String codigoOrden) {
        if (codigoOrden == null) {
            return null;
        }
        String limpio = codigoOrden.trim();
        for (EquipoGamer eq : equipos) {
            if (eq.getCodigoOrden().equalsIgnoreCase(limpio)) {
                return eq;
            }
        }
        return null;
    }

    public int contarActivosPorTipo(Class<? extends EquipoGamer> subclase) {
        if (subclase == null) {
            throw new IllegalArgumentException("La clase del equipo no puede ser nula.");
        }
        int contador = 0;
        for (EquipoGamer eq : equipos) {
            if (subclase.isInstance(eq) && eq.estaActivoEnTaller()) {
                contador++;
            }
        }
        return contador;
    }

    public void registrar(EquipoGamer equipo) {
        if (equipo == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo.");
        }
        if (buscarPorCodigo(equipo.getCodigoOrden()) != null) {
            throw new IllegalArgumentException("El código " + equipo.getCodigoOrden() + " ya existe.");
        }

        Cliente dueno = equipo.getCliente();
        if (dueno == null) {
            throw new IllegalArgumentException("El equipo debe tener un cliente asignado.");
        }
        if (dueno.getEquipos().size() >= Cliente.MAX_EQUIPOS_POR_CLIENTE) {
            throw new IllegalStateException(
                    "El cliente ya tiene el máximo de " + Cliente.MAX_EQUIPOS_POR_CLIENTE + " equipos."
            );
        }

        if (equipo.estaActivoEnTaller()) {
            validarCupoActivo(equipo);
        }

        if (equipoDao.insertar(equipo)) {
            equipos.add(equipo);
            dueno.asociarEquipo(equipo);
        }
    }

    public void avanzarEstado(EquipoGamer equipo) {
        if (equipo == null) {
            throw new IllegalArgumentException("Debes seleccionar una orden.");
        }
        if (equipo.getEstado().esEstadoFinal()) {
            throw new IllegalStateException("La orden " + equipo.getCodigoOrden() + " está Entregada y no se puede editar.");
        }

        EstadoOrden siguiente = equipo.getEstado().siguienteEstado();
        if (equipoDao.actualizarEstado(equipo.getCodigoOrden(), siguiente)) {
            equipo.setEstado(siguiente);
        }
    }

    public boolean eliminar(EquipoGamer equipo) {
        if (equipo == null) {
            return false;
        }
        if (equipo.getEstado().esEstadoFinal()) {
            throw new IllegalStateException("No se puede eliminar una orden en estado " + equipo.getEstado().getNombre() + ".");
        }

        if (equipoDao.eliminarPorCodigo(equipo.getCodigoOrden())) {
            equipo.getCliente().desasociarEquipo(equipo);
            return equipos.remove(equipo);
        }
        return false;
    }

    private void validarCupoActivo(EquipoGamer equipo) {
        if (equipo instanceof Consola && contarActivosPorTipo(Consola.class) >= MAX_CONSOLAS_ACTIVAS) {
            throw new IllegalStateException("Máximo de " + MAX_CONSOLAS_ACTIVAS + " Consolas activas alcanzado.");
        } else if (equipo instanceof Periferico && contarActivosPorTipo(Periferico.class) >= MAX_PERIFERICOS_ACTIVOS) {
            throw new IllegalStateException("Máximo de " + MAX_PERIFERICOS_ACTIVOS + " Periféricos activos alcanzado.");
        } else if (equipo instanceof VideojuegoFisico && contarActivosPorTipo(VideojuegoFisico.class) >= MAX_VIDEOJUEGOS_ACTIVOS) {
            throw new IllegalStateException("Máximo de " + MAX_VIDEOJUEGOS_ACTIVOS + " Videojuegos Físicos activos alcanzado.");
        }
    }
}