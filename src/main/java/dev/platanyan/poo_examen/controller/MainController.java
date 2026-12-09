package dev.platanyan.poo_examen.controller;

import dev.platanyan.poo_examen.dao.OracleClienteDao;
import dev.platanyan.poo_examen.dao.OracleEquipoGamerDao;
import dev.platanyan.poo_examen.model.*;
import dev.platanyan.poo_examen.repository.ClienteRepository;
import dev.platanyan.poo_examen.repository.PersistenciaException;
import dev.platanyan.poo_examen.repository.TallerRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.util.Locale;

public class MainController {

    @FXML private Label lblMensaje;
    @FXML private Label lblCupos;

    // Contenedores que permiten alternar entre la vista principal y la vista secundaria de registro
    @FXML private VBox panelVistaPrincipal;
    @FXML private VBox panelRegistroOrden;

    // Campos de seleccion o registro inmediato de cliente dentro de la vista de registro
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private CheckBox chkNuevoCliente;
    @FXML private GridPane panelNuevoCliente;
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtContactoCliente;

    // Campos comunes del equipo gamer
    @FXML private ComboBox<String> cmbTipoEquipo;
    @FXML private TextField txtCodigoOrden;
    @FXML private ComboBox<String> cmbMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtPrecioBase;

    // Subpaneles específicos segun el tipo concreto de EquipoGamer
    @FXML private GridPane panelConsola;
    @FXML private ComboBox<String> cmbAlmacenamiento;
    @FXML private TextField txtCapacidadGb;

    @FXML private GridPane panelPeriferico;
    @FXML private ComboBox<String> cmbCategoria;
    @FXML private ComboBox<String> cmbConexion;

    @FXML private GridPane panelVideojuego;
    @FXML private ComboBox<String> cmbPlataforma;
    @FXML private TextField txtAnioLanzamiento;

    // Búsqueda, tabla de ordenes y botones de accion sobre la fila seleccionada
    @FXML private TextField txtBuscar;
    @FXML private TableView<EquipoGamer> tblOrdenes;
    @FXML private TableColumn<EquipoGamer, String> colCodigo;
    @FXML private TableColumn<EquipoGamer, String> colTipo;
    @FXML private TableColumn<EquipoGamer, String> colCliente;
    @FXML private TableColumn<EquipoGamer, String> colEquipo;
    @FXML private TableColumn<EquipoGamer, String> colDetalle;
    @FXML private TableColumn<EquipoGamer, String> colCosto;
    @FXML private TableColumn<EquipoGamer, String> colGarantia;
    @FXML private TableColumn<EquipoGamer, String> colEstado;

    @FXML private Button btnAvanzarEstado;
    @FXML private Button btnEliminarOrden;

    private final ClienteRepository clienteRepository = new ClienteRepository(new OracleClienteDao());
    private final TallerRepository tallerRepository = new TallerRepository(new OracleEquipoGamerDao());

    // ObservableList notifica automaticamente a ComboBox y TableView cuando cambian los datos.
    private final ObservableList<Cliente> clientesObs = FXCollections.observableArrayList();
    private final ObservableList<EquipoGamer> ordenesObs = FXCollections.observableArrayList();

    // FilteredList filtra ordenesObs en tiempo real sin destruir ni alterar los registros originales.
    private FilteredList<EquipoGamer> ordenesFiltradas;

    // Configuración regional chilena (es-CL) y formateador numerico (separador de miles con punto)
    // sin usar formato de moneda automatico

    private static final Locale LOCALE_CL = Locale.of("es", "CL");
    private static final NumberFormat NUMERO_CL = NumberFormat.getNumberInstance(LOCALE_CL);

    @FXML
    public void initialize() {
        configurarCombos();
        configurarTabla();
        configurarSeleccionTabla();
        cargarDatosIniciales();
        actualizarModoCliente(false);
        actualizarPanelTipo(cmbTipoEquipo.getValue());
        cambiarVista(false);
    }

    private void configurarCombos() {
        cmbCliente.setItems(clientesObs);
        chkNuevoCliente.selectedProperty().addListener((obs, oldVal, seleccionado) -> actualizarModoCliente(seleccionado));

        cmbTipoEquipo.setItems(FXCollections.observableArrayList("Consola", "Periferico", "VideojuegoFisico"));
        cmbTipoEquipo.getSelectionModel().selectFirst();
        cmbTipoEquipo.valueProperty().addListener((obs, oldVal, tipo) -> actualizarPanelTipo(tipo));

        cmbMarca.setItems(FXCollections.observableArrayList(EquipoGamer.MARCAS_PERMITIDAS));
        cmbMarca.getSelectionModel().selectFirst();

        cmbAlmacenamiento.setItems(FXCollections.observableArrayList(Consola.ALMACENAMIENTOS_PERMITIDOS));
        cmbAlmacenamiento.getSelectionModel().selectFirst();

        cmbCategoria.setItems(FXCollections.observableArrayList(Periferico.CATEGORIAS_PERMITIDAS));
        cmbCategoria.getSelectionModel().selectFirst();

        cmbConexion.setItems(FXCollections.observableArrayList(Periferico.CONEXIONES_PERMITIDAS));
        cmbConexion.getSelectionModel().selectFirst();

        cmbPlataforma.setItems(FXCollections.observableArrayList(VideojuegoFisico.PLATAFORMAS_PERMITIDAS));
        cmbPlataforma.getSelectionModel().selectFirst();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoOrden()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombreCompleto()));
        colEquipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca() + " " + c.getValue().getModelo()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalleEspecifico()));

        // Polimorfismo, cada subtipo calcula su propio costo de servicio; se formatea con es-CL
        colCosto.setCellValueFactory(c -> new SimpleStringProperty("$" + NUMERO_CL.format(c.getValue().calcularCostoServicio())));

        // Verificación de interfaz Garantizable para mostrar días de garantía solo en tipos que aplican
        colGarantia.setCellValueFactory(c -> {
            if (c.getValue() instanceof Garantizable g) {
                return new SimpleStringProperty(g.obtenerDiasGarantia() + " días");
            }
            return new SimpleStringProperty("Sin garantía");
        });
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getNombre()));

        // Se envuelve ordenesObs en FilteredList para filtrar según txtBuscar usando Locale es-CL
        ordenesFiltradas = new FilteredList<>(ordenesObs, p -> true);
        txtBuscar.textProperty().addListener((obs, oldVal, texto) -> {
            String filtro = texto == null ? "" : texto.trim().toLowerCase(LOCALE_CL);
            ordenesFiltradas.setPredicate(eq -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                return eq.getCodigoOrden().toLowerCase(LOCALE_CL).contains(filtro)
                        || eq.getTipo().toLowerCase(LOCALE_CL).contains(filtro)
                        || eq.getCliente().getNombreCompleto().toLowerCase(LOCALE_CL).contains(filtro)
                        || eq.getMarca().toLowerCase(LOCALE_CL).contains(filtro)
                        || eq.getModelo().toLowerCase(LOCALE_CL).contains(filtro)
                        || eq.getEstado().getNombre().toLowerCase(LOCALE_CL).contains(filtro);
            });
        });

        tblOrdenes.setItems(ordenesFiltradas);
    }

    private void configurarSeleccionTabla() {
        tblOrdenes.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, sel) -> {

            //Bloquea avanzar estado y eliminar cuando no hay selección o cuando la orden está en estado final
            boolean bloqueada = sel != null && sel.getEstado().esEstadoFinal();
            btnAvanzarEstado.setDisable(sel == null || bloqueada);
            btnEliminarOrden.setDisable(sel == null || bloqueada);
        });
        btnAvanzarEstado.setDisable(true);
        btnEliminarOrden.setDisable(true);
    }

    // Carga clientes y órdenes desde Oracle a través de los repositorios al iniciar la vista
    private void cargarDatosIniciales() {
        try {
            clienteRepository.cargar();
            tallerRepository.cargar(clienteRepository.listar());
            refrescarDatos();
            mostrarOk("Conexión exitosa con Oracle.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // Sincroniza las ObservableList con el estado actual de los repositorios y refresca la UI
    private void refrescarDatos() {
        clientesObs.setAll(clienteRepository.listar());
        ordenesObs.setAll(tallerRepository.listar());
        tblOrdenes.refresh();
        actualizarEtiquetaCupos();
    }

    // Consulta los cupos activos por tipo de equipo en TallerRepository usando formato es-CL
    private void actualizarEtiquetaCupos() {
        lblCupos.setText(String.format(
                LOCALE_CL,
                "Activos: CO %d/%d | PE %d/%d | VJ %d/%d",
                tallerRepository.contarActivosPorTipo(Consola.class), TallerRepository.MAX_CONSOLAS_ACTIVAS,
                tallerRepository.contarActivosPorTipo(Periferico.class), TallerRepository.MAX_PERIFERICOS_ACTIVOS,
                tallerRepository.contarActivosPorTipo(VideojuegoFisico.class), TallerRepository.MAX_VIDEOJUEGOS_ACTIVOS
        ));
    }

    private void actualizarModoCliente(boolean crearNuevo) {
        panelNuevoCliente.setDisable(!crearNuevo);
        cmbCliente.setDisable(crearNuevo);
    }

    private void actualizarPanelTipo(String tipo) {
        panelConsola.setDisable(!"Consola".equals(tipo));
        panelPeriferico.setDisable(!"Periferico".equals(tipo));
        panelVideojuego.setDisable(!"VideojuegoFisico".equals(tipo));
    }

    // Alterna entre la vista principal de órdenes y la vista secundaria de registro
    // modificando visible y managed para que el layout no reserve espacio oculto
    private void cambiarVista(boolean mostrarRegistro) {
        panelRegistroOrden.setVisible(mostrarRegistro);
        panelRegistroOrden.setManaged(mostrarRegistro);
        panelVistaPrincipal.setVisible(!mostrarRegistro);
        panelVistaPrincipal.setManaged(!mostrarRegistro);
    }

    @FXML
    private void onMostrarVistaRegistro() {
        chkNuevoCliente.setSelected(false);
        actualizarModoCliente(false);
        if (!clientesObs.isEmpty() && cmbCliente.getValue() == null) {
            cmbCliente.getSelectionModel().selectFirst();
        }
        cambiarVista(true);
    }

    @FXML
    private void onVolverVistaPrincipal() {
        limpiarCamposRegistro();
        cambiarVista(false);
    }

    // Valida y registra una orden asociada a un cliente ya existente o registrado en el acto
    @FXML
    private void onRegistrarOrden() {
        try {
            Cliente cliente = resolverCliente();

            String tipo = cmbTipoEquipo.getValue();
            String codigo = txtCodigoOrden.getText();
            String marca = cmbMarca.getValue();
            String modelo = txtModelo.getText();
            int precioBase = Integer.parseInt(txtPrecioBase.getText().trim());

            EquipoGamer equipo;
            if ("Consola".equals(tipo)) {
                int gb = Integer.parseInt(txtCapacidadGb.getText().trim());
                equipo = new Consola(codigo, marca, modelo, precioBase, cliente, cmbAlmacenamiento.getValue(), gb);
            } else if ("Periferico".equals(tipo)) {
                equipo = new Periferico(codigo, marca, modelo, precioBase, cliente, cmbCategoria.getValue(), cmbConexion.getValue());
            } else if ("VideojuegoFisico".equals(tipo)) {
                int anio = Integer.parseInt(txtAnioLanzamiento.getText().trim());
                equipo = new VideojuegoFisico(codigo, marca, modelo, precioBase, cliente, cmbPlataforma.getValue(), anio);
            } else {
                throw new IllegalArgumentException("Tipo de equipo no válido.");
            }

            tallerRepository.registrar(equipo);
            refrescarDatos();
            limpiarCamposRegistro();
            cambiarVista(false);
            mostrarOk("Orden " + equipo.getCodigoOrden() + " registrada ($" + NUMERO_CL.format(equipo.calcularCostoServicio()) + ").");
        } catch (NumberFormatException e) {
            mostrarError("Los campos numéricos (precio base, capacidad o año) deben ser enteros válidos.");
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }


    // Obtiene el cliente ya registrado o crea y registra uno nuevo en clienteRepository
    // si el usuario activó la opción de registro inmediato

    private Cliente resolverCliente() throws PersistenciaException {
        if (chkNuevoCliente.isSelected()) {
            Cliente nuevo = new Cliente(
                    txtRutCliente.getText(),
                    txtNombreCliente.getText(),
                    txtContactoCliente.getText()
            );
            clienteRepository.registrar(nuevo);
            return nuevo;
        }
        Cliente seleccionado = cmbCliente.getValue();
        if (seleccionado == null) {
            throw new IllegalArgumentException("Selecciona un cliente registrado o marca registrar cliente nuevo.");
        }
        return seleccionado;
    }

    // Avanza la orden seleccionada al siguiente estado secuencial en TallerRepository

    @FXML
    private void onAvanzarEstado() {
        EquipoGamer seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        try {
            tallerRepository.avanzarEstado(seleccionada);
            refrescarDatos();
            tblOrdenes.getSelectionModel().select(seleccionada);
            mostrarOk("Estado actualizado a: " + seleccionada.getEstado().getNombre());
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // Elimina la orden seleccionada si no se encuentra en estado final

    @FXML
    private void onEliminarOrden() {
        EquipoGamer seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una orden para eliminar.");
            return;
        }
        try {
            if (tallerRepository.eliminar(seleccionada)) {
                refrescarDatos();
                mostrarOk("Orden " + seleccionada.getCodigoOrden() + " eliminada.");
            }
        } catch (IllegalStateException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }


    private void limpiarCamposRegistro() {
        chkNuevoCliente.setSelected(false);
        txtRutCliente.clear();
        txtNombreCliente.clear();
        txtContactoCliente.clear();
        txtCodigoOrden.clear();
        txtModelo.clear();
        txtPrecioBase.clear();
        txtCapacidadGb.clear();
        txtAnioLanzamiento.clear();
    }

    private void mostrarOk(String msg) {
        lblMensaje.getStyleClass().removeAll("alerta-error");
        if (!lblMensaje.getStyleClass().contains("alerta-ok")) {
            lblMensaje.getStyleClass().add("alerta-ok");
        }
        lblMensaje.setText(msg);
    }

    private void mostrarError(String msg) {
        lblMensaje.getStyleClass().removeAll("alerta-ok");
        if (!lblMensaje.getStyleClass().contains("alerta-error")) {
            lblMensaje.getStyleClass().add("alerta-error");
        }
        lblMensaje.setText(msg);
    }
}
