package dev.platanyan.poo_examen.controller;

import dev.platanyan.poo_examen.dao.OracleClienteDao;
import dev.platanyan.poo_examen.dao.OracleEquipoGamerDao;
import dev.platanyan.poo_examen.model.Cliente;
import dev.platanyan.poo_examen.model.EquipoGamer;
import dev.platanyan.poo_examen.repository.ClienteRepository;
import dev.platanyan.poo_examen.repository.TallerRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MainController {
    private final ClienteRepository clienteRepository = new ClienteRepository(new OracleClienteDao());
    private final TallerRepository tallerRepository = new TallerRepository(new OracleEquipoGamerDao());

    private final ObservableList<Cliente> clientesObs = FXCollections.observableArrayList();
    private final ObservableList<EquipoGamer> ordenesObs = FXCollections.observableArrayList();
    private FilteredList<EquipoGamer> ordenesFiltradas;

    @FXML
    public void initialize(){

    }

    private void cargarDatosIniciales(){

    }

    private void refrescarDatos() {

    }

    @FXML
    private void onGuardarCliente() {

    }

    @FXML
    private void onLimpiarCliente() {

    }

    @FXML
    private void onRegistrarOrden() {

    }

    @FXML
    private void onAvanzarEstado() {

    }

    @FXML
    private void onEliminarOrden() {

    }

    @FXML
    private void onLimpiarOrden() {

    }

    private void limpiarCamposOrden() {

    }

    private void mostrarOk(String msg) {

    }

    private void mostrarError(String msg) {


    }


}
