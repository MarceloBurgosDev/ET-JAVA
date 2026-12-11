package com.proyect.controller;

import com.proyect.dao.DAO;
import com.proyect.modules.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class Controller {
    // ---------- Tabs ----------
    @FXML private TabPane tabPane;
    @FXML private Tab tab1;
    @FXML private Tab tab2;
    @FXML private StackPane stackDatoVariable;

    // ---------- Botones: Órdenes ----------
    @FXML private Button btnRegistrar;
    @FXML private Button btnModificar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnBuscar;
    @FXML private Button btnLimpiarfiltro;
    @FXML private Button btnRestablecer;
    @FXML private Button btnMarcarEntrega;

    // ---------- Botones: Clientes ----------
    @FXML private Button btnRegistrarCliente;
    @FXML private Button btnModificarCliente;
    @FXML private Button btnEliminarCliente;
    @FXML private Button btnLimpiarCliente;
    @FXML private Button btnBuscarCliente;
    @FXML private Button btnLimpiarFiltroCliente;

    // ---------- ComboBox ----------
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private ComboBox<?> cbCategoria;
    @FXML private ComboBox<ETipoServicio> cbTservicio;
    @FXML private ComboBox<EModalidad> cbModalidad;
    @FXML private ComboBox<?> cbFiltro;

    // ---------- Spinner ----------
    @FXML private Spinner<?> spCantidad;
    @FXML private Spinner<Double> spPeso;

    // ---------- TextField: Órdenes ----------
    @FXML private TextField txtCodigo;
    @FXML private TextField txtFecha;
    @FXML private TextField txtEstado;
    @FXML private TextField txtBusqueda;

    // ---------- TextField: Clientes ----------
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtBusquedaCliente;

    // ---------- Labels ----------
    @FXML private Label lblValoBase;
    @FXML private Label lblExpress;
    @FXML private Label lblDescuento;
    @FXML private Label lblTotal;
    @FXML private Label lblFinal;
    @FXML private Label lblOrdenesVisibles;

    // ---------- VBox ----------
    @FXML private VBox vbDatosPeso;
    @FXML private VBox vbDatosSeco;

    // ---------- Tabla 1: Órdenes ----------
    @FXML private TableView<Servicio> tvOrdn;
    @FXML private TableColumn<?, ?> columCodigo;
    @FXML private TableColumn<?, ?> columCliente;
    @FXML private TableColumn<?, ?> columServicio;
    @FXML private TableColumn<?, ?> columModalidad;
    @FXML private TableColumn<?, ?> columFecha;
    @FXML private TableColumn<?, ?> columEstado;
    @FXML private TableColumn<?, ?> columValor;

    // ---------- Tabla 2: Clientes ----------
    @FXML private TableView<Cliente> tvClientes;
    @FXML private TableColumn<?, ?> columRut;
    @FXML private TableColumn<?, ?> columNombre;
    @FXML private TableColumn<?, ?> columApellido;
    @FXML private TableColumn<?, ?> columTelefono;
    @FXML private TableColumn<?, ?> columCorreo;


    public ObservableList<Servicio> listaServicios;
    public ObservableList<Cliente> listaClientes;

    DAO dao = new DAO();

    Cliente cliente = new Cliente();
    SPeso sPeso = new SPeso();
    SSeco sSeco = new SSeco();

    LocalDate date = LocalDate.now();

    @FXML public void initialize() throws SQLException, IOException {
        cbModalidad.getItems().setAll(EModalidad.values());
        cbTservicio.getItems().setAll(ETipoServicio.values());

        // Evento para cambio de VBOX
        cbTservicio.valueProperty().addListener((obs, anterior, nuevo) ->{
           if (nuevo != null){
               cambiarVistaServicio(nuevo);
           }
        });

        cbTservicio.getSelectionModel().selectFirst();

        //Columnas tabla 1: Ordenes
        columCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        columCliente.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
        columFecha.setCellValueFactory(new PropertyValueFactory<>("fechaIngreso"));
        columServicio.setCellValueFactory(new PropertyValueFactory<>("servicio"));
        columModalidad.setCellValueFactory(new PropertyValueFactory<>("modalidad"));
        columEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        columValor.setCellValueFactory(new PropertyValueFactory<>("total"));

        // Columnas tabla 2: Clientes
        columRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        columNombre.setCellValueFactory(new PropertyValueFactory<>("nombres"));
        columApellido.setCellValueFactory(new PropertyValueFactory<>("apellidos"));
        columTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        columCorreo.setCellValueFactory(new PropertyValueFactory<>("email"));

        // Spinner
        spPeso.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(0, 100, 0, 1));

        listaServicios = FXCollections.observableArrayList();
        listaClientes = FXCollections.observableArrayList();

        tvOrdn.setItems(listaServicios);
        tvClientes.setItems(listaClientes);
        obtenerDatos();

        cbCliente.getItems().setAll(listaClientes);

        txtEstado.setText("PENDIENTE");
        txtEstado.setEditable(false);

        txtFecha.setText(toString());
        txtFecha.setEditable(false);
        
    }

    private void cambiarVistaServicio(ETipoServicio nuevo) {
        boolean esSeco = (nuevo == ETipoServicio.SECO);

        vbDatosSeco.setVisible(esSeco);
        vbDatosSeco.setManaged(esSeco);
        vbDatosSeco.setDisable(!esSeco);

        vbDatosPeso.setVisible(!esSeco);
        vbDatosPeso.setManaged(!esSeco);
        vbDatosPeso.setDisable(esSeco);
    }

    public void obtenerDatos(){
        List<Servicio> dataS = dao.obtenerTodosServicios();
        List<Cliente> dataC = dao.obtenerDataCliente();
        listaServicios.setAll(dataS);
        listaClientes.setAll(dataC);
    }

    public void crearUsuario(){
        for (Cliente cl : listaClientes){
            if (cl.getRut().equals(txtRut.getText())){
                mostrarAlerta(Alert.AlertType.ERROR, "ERROR: El run ya existe", "Run ingresado ya existe en la base de datos.\nIntente con otro run.");
            } else if (cl.getEmail().equals(txtCorreo.getText())) {
                mostrarAlerta(Alert.AlertType.ERROR, "ERROR: Email ya existente", "El email ingresado ya existe en la base de datos.\nIntente con otro email.");
            }
        }

        try {
            cliente = new Cliente(txtRut.getText(),txtNombre.getText(),txtApellido.getText(), txtCorreo.getText(), txtTelefono.getText());
            dao.insertCliente(cliente);
            mostrarAlerta(Alert.AlertType.CONFIRMATION, "EXITO", "Se ha creado corerctamente el cliente");
            listaClientes.add(cliente);
            obtenerDatos();
            cbCliente.getItems().setAll(listaClientes);
        }
        catch (IllegalArgumentException e){
            mostrarAlerta(Alert.AlertType.ERROR, "ERROR AL CREAR CLIENTE", e.getMessage());
        }
    }



    public void crearSPeso() throws SQLException, IOException {
        String codigo = txtCodigo.getText();
        LocalDate date = LocalDate.now();
        double peso = (double) spPeso.getValue();
        EModalidad modalidad = cbModalidad.getValue();
        Cliente cliente = cbCliente.getValue();
        try{
            sPeso = new SPeso(codigo, date, ETipoServicio.PESO, modalidad, EEstado.PENDIENTE, cliente, peso);
            dao.createPeso(sPeso);
            obtenerDatos();
        }
        catch (IllegalArgumentException e){
            mostrarAlerta(Alert.AlertType.ERROR, "ERROR", e.getMessage());
        }

    }


    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }


    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("");
        sb.append(date);
        return sb.toString();
    }
}
