package com.proyect.controller;

import com.proyect.dao.DAO;
import com.proyect.modules.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;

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
    @FXML private Spinner<?> spPeso;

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

    @FXML public void initialize() throws SQLException, IOException {
        cbModalidad.getItems().setAll(EModalidad.values());
        cbTservicio.getItems().setAll(ETipoServicio.values());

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

        listaServicios = FXCollections.observableArrayList();
        listaClientes = FXCollections.observableArrayList();

        tvOrdn.setItems(listaServicios);
        tvClientes.setItems(listaClientes);
        obtenerDatos();

        cbCliente.getItems().setAll(listaClientes);
    }

    public void obtenerDatos(){
        DAO dao = new DAO();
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
        sPeso = new SPeso(codigo, date, ETipoServicio.PESO, modalidad, EEstado.PENDIENTE, cliente, peso);
        dao.createPeso(sPeso);
        obtenerDatos();
    }


    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }



}
