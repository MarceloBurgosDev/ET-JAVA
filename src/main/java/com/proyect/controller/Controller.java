package com.proyect.controller;

import com.proyect.dao.DAO;
import com.proyect.modules.*;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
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

    // =====================================================================
    //  COMPONENTES FXML - GENERALES
    // =====================================================================

    // ---------- Tabs ----------
    @FXML private TabPane tabPane;
    @FXML private Tab tab1;
    @FXML private Tab tab2;
    @FXML private StackPane stackDatoVariable;

    // ---------- Boton: Restablecer ----------
    @FXML private Button btnRestablecer;


    // =====================================================================
    //  COMPONENTES FXML - CLIENTES
    // =====================================================================

    // ---------- Botones: Clientes ----------
    @FXML private Button btnRegistrarCliente;
    @FXML private Button btnModificarCliente;
    @FXML private Button btnEliminarCliente;
    @FXML private Button btnLimpiarCliente;
    @FXML private Button btnBuscarCliente;
    @FXML private Button btnLimpiarFiltroCliente;

    // ---------- TextField: Clientes ----------
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtBusquedaCliente;

    // ---------- ComboBox: Clientes ----------
    @FXML private ComboBox<String> cbFiltroCliente;

    // ---------- Tabla: Clientes ----------
    @FXML private TableView<Cliente> tvClientes;
    @FXML private TableColumn<?, ?> columRut;
    @FXML private TableColumn<?, ?> columNombre;
    @FXML private TableColumn<?, ?> columApellido;
    @FXML private TableColumn<?, ?> columTelefono;
    @FXML private TableColumn<?, ?> columCorreo;


    // =====================================================================
    //  COMPONENTES FXML - SERVICIOS (ÓRDENES)
    // =====================================================================

    // ---------- Botones: Órdenes ----------
    @FXML private Button btnRegistrar;
    @FXML private Button btnModificar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnBuscar;
    @FXML private Button btnLimpiarfiltro;
    @FXML private Button btnMarcarEntrega;

    // ---------- ComboBox: Órdenes ----------
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private ComboBox<String> cbCategoria;
    @FXML private ComboBox<ETipoServicio> cbTservicio;
    @FXML private ComboBox<EModalidad> cbModalidad;
    @FXML private ComboBox<String> cbFiltro;

    // ---------- Spinner ----------
    @FXML private Spinner<Integer> spCantidad;
    @FXML private Spinner<Double> spPeso;

    // ---------- TextField: Órdenes ----------
    @FXML private TextField txtCodigo;
    @FXML private TextField txtFecha;
    @FXML private TextField txtEstado;
    @FXML private TextField txtBusqueda;

    // ---------- Labels ----------
    @FXML private Label lblValoBase;
    @FXML private Label lblExpress;
    @FXML private Label lblDescuento;
    @FXML private Label lblTotal;
    @FXML private Label lblFinal;
    @FXML private Label lblOrdenesVisibles;
    @FXML private Label clientesEnTabla;
    @FXML private Label lbltotalServicios;

    // ---------- VBox ----------
    @FXML private VBox vbDatosPeso;
    @FXML private VBox vbDatosSeco;

    // ---------- Tabla: Órdenes ----------
    @FXML private TableView<Servicio> tvOrdn;
    @FXML private TableColumn<Servicio, String> columCodigo;
    @FXML private TableColumn<Servicio, String> columCliente;
    @FXML private TableColumn<Servicio, ETipoServicio> columServicio;
    @FXML private TableColumn<Servicio, EModalidad> columModalidad;
    @FXML private TableColumn<Servicio, LocalDate> columFecha;
    @FXML private TableColumn<Servicio, EEstado> columEstado;
    @FXML private TableColumn<Servicio, Double> columValor;


    // =====================================================================
    //  ATRIBUTOS
    // =====================================================================

    public ObservableList<Servicio> listaServicios;
    public ObservableList<Cliente> listaClientes;
    public ObservableList<String> listaCategoria;
    public ObservableList<String> listaFiltro;
    public ObservableList<String> listaFiltroCliente;

    DAO dao = new DAO();

    Cliente cliente = new Cliente();
    SPeso sPeso = new SPeso();
    SSeco sSeco = new SSeco();

    LocalDate date = LocalDate.now();


    // =====================================================================
    //  INICIALIZACIÓN
    // =====================================================================

    @FXML public void initialize() throws SQLException, IOException {
        cbModalidad.getItems().setAll(EModalidad.values());
        cbTservicio.getItems().setAll(ETipoServicio.values());

        // Evento para cambio de VBOX
            cbTservicio.valueProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null) {
                cambiarVistaServicio(nuevo);
            }
        });
        // Combobox Tipo de servicio seteo
        cbTservicio.getSelectionModel().selectFirst();

        // Columnas tabla 1: Órdenes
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
        spPeso.valueProperty().addListener((obs, antiguo, nuevo) -> {
            actualizarTotalSPeso();
        });
        spCantidad.setEditable(false);
        spPeso.setEditable(false);

        cbModalidad.valueProperty().addListener((obs, antiguo, nuevo)->{
            if (nuevo != null) {
                if (cbTservicio.getValue() == ETipoServicio.SECO) {
                    actualizarTotalSSeco();
                } else {
                    actualizarTotalSPeso();
                }
            }
        });
        spCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100, 0, 1));
        spCantidad.valueProperty().addListener((obs, antiguo, nuevo)->{
            actualizarTotalSSeco();
        });
        // Listas
        listaServicios = FXCollections.observableArrayList();
        listaServicios.addListener((ListChangeListener<Servicio>) cambio -> actualizarTotalTabla());
        listaClientes = FXCollections.observableArrayList();
        listaClientes.addListener((ListChangeListener<Cliente>) cambio -> mostrarClientes());
        listaCategoria = FXCollections.observableArrayList();
        listaCategoria.add("Camiseta - $2.500");
        listaCategoria.add("Pantalon - $3.000");
        listaCategoria.add("Chaqueta - $5.000");
        listaCategoria.add("Abrigo - $7.000");

        listaFiltro = FXCollections.observableArrayList();
        listaFiltro.add("Todos");
        listaFiltro.add("Pendientes");
        listaFiltro.add("Entregados");

        listaFiltroCliente = FXCollections.observableArrayList();
        listaFiltroCliente.add("Run");
        listaFiltroCliente.add("Nombre");
        listaFiltroCliente.add("Apellido");

        // TableView
        tvOrdn.setItems(listaServicios);
        tvClientes.setItems(listaClientes);

        obtenerDatos();

        // Combobox
        cbCliente.getItems().setAll(listaClientes);
        cbCategoria.getItems().setAll(listaCategoria);
        cbFiltro.getItems().setAll(listaFiltro);
        cbFiltroCliente.getItems().setAll(listaFiltroCliente);

        // Fijos en datos a ingresar
        txtEstado.setText("PENDIENTE");
        txtEstado.setEditable(false);

        txtFecha.setText(toString());
        txtFecha.setEditable(false);

        // Seleccionar cliente en tabla
        tvClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                seleccionarCliente();
            }
        });

        // Seleccionar servicio en tabla
        tvOrdn.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                seleccionarServicio();
            }
        });

        // Cambio de precios automaticos cuando se cambia el valor del combobox categoria en seccion SSeco.
        cbCategoria.valueProperty().addListener((obs, anterior, nuevo)->{
            actualizarTotalSSeco();
        });
    }


    // =====================================================================
    //  CLIENTES
    // =====================================================================

    // Crear cliente
    public void crearUsuario() {

        // Validar campos vacíos
        if (txtRut.getText().isEmpty() || txtNombre.getText().isEmpty()
                || txtApellido.getText().isEmpty() || txtCorreo.getText().isEmpty()
                || txtTelefono.getText().isEmpty()) {

            mostrarAlerta(Alert.AlertType.WARNING, "ATENCIÓN", "Todos los campos son obligatorios.");
            return;
        }

        // Validar nombre y apellido
        if (!txtNombre.getText().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")
                || !txtApellido.getText().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")) {

            mostrarAlerta(Alert.AlertType.ERROR, "ERROR", "El nombre y apellido solo deben contener letras.");
            return;
        }

        // Validar teléfono
        if (!txtTelefono.getText().matches("[+]+[0-9]+")) {
            mostrarAlerta(Alert.AlertType.ERROR, "ERROR", "El teléfono solo debe contener números.");
            return;
        }

        // Validar duplicados
        for (Cliente cl : listaClientes) {

            if (cl.getRut().equalsIgnoreCase(txtRut.getText())) {
                mostrarAlerta(Alert.AlertType.ERROR, "ERROR", "El RUT ya existe.");
                return;
            }

            if (cl.getEmail().equalsIgnoreCase(txtCorreo.getText())) {
                mostrarAlerta(Alert.AlertType.ERROR, "ERROR", "El correo ya existe.");
                return;
            }

            if (cl.getTelefono().equals(txtTelefono.getText())) {
                mostrarAlerta(Alert.AlertType.ERROR, "ERROR", "El teléfono ya existe.");
                return;
            }
        }

        // Crear cliente
        try {
            cliente = new Cliente(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtApellido.getText(),
                    txtCorreo.getText(),
                    txtTelefono.getText()
            );

            dao.insertCliente(cliente);

            mostrarAlerta(Alert.AlertType.INFORMATION, "ÉXITO", "Cliente creado correctamente.");

            obtenerDatos();

            cbCliente.setItems(listaClientes);

        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "ERROR AL CREAR CLIENTE", e.getMessage());
        }
    }


    // Cargar cliente seleccionado en el formulario
    public void seleccionarCliente() {

        Cliente seleccionado = tvClientes.getSelectionModel().getSelectedItem();

        if (seleccionado != null) {

            txtRut.setText(seleccionado.getRut());
            txtNombre.setText(seleccionado.getNombres());
            txtApellido.setText(seleccionado.getApellidos());
            txtCorreo.setText(seleccionado.getEmail());
            txtTelefono.setText(seleccionado.getTelefono());

            // Bloquear RUT al modificar
            txtRut.setEditable(false);
        }
    }

    // Modificar cliente
    public void guardarModificacionCliente() {
        Cliente seleccionado = tvClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "ATENCIÓN",
                    "Debe seleccionar un cliente."
            );
            return;
        }
        try {
            Cliente clienteModificado = new Cliente(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtApellido.getText(),
                    txtCorreo.getText(),
                    txtTelefono.getText()
            );
            boolean modificado = dao.modificarCliente(clienteModificado);
            if (modificado) {
                mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "ÉXITO",
                        "Cliente modificado correctamente."
                );

                obtenerDatos();
                cbCliente.getItems().setAll(listaClientes);
                limpiarDatos();
            } else {
                mostrarAlerta(
                        Alert.AlertType.WARNING,
                        "ATENCIÓN",
                        "No se pudo encontrar el cliente."
                );
            }

        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "ERROR", e.getMessage());

        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "ERROR", e.getMessage());
        }
    }

    // Eliminar cliente
    public void eliminarCliente() {
        Cliente seleccionado = tvClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "ATENCIÓN",
                    "Debe seleccionar un cliente para eliminar."
            );
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar cliente");
        alerta.setHeaderText("¿Está seguro de eliminar este cliente?");
        alerta.setContentText("RUT: " + seleccionado.getRut());

        if (alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                boolean eliminado = dao.eliminarCliente(seleccionado.getRut());
                if (eliminado) {
                    listaClientes.remove(seleccionado);

                    cbCliente.getItems().setAll(listaClientes);

                    mostrarAlerta(
                            Alert.AlertType.INFORMATION,
                            "ÉXITO",
                            "Cliente eliminado correctamente."
                    );
                }
            } catch (SQLException e) {
                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "ERROR",
                        "No se pudo eliminar el cliente. Puede tener servicios asociados."
                );
            }
        }
    }

    // Filtrar clientes
    public void filtrarClientes() {
        String buscar = txtBusquedaCliente.getText();
        String filtro = cbFiltroCliente.getValue();

        if (buscar.isEmpty()) {
            listaClientes.setAll(dao.obtenerDataCliente());
            return;
        }
        if (filtro == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "ATENCION",
                    "Debe seleccionar una categoria de busqueda."
            );
            return;
        }

        int categoria;
        switch (filtro) {
            case "Run" -> categoria = 1;
            case "Nombre" -> categoria = 2;
            case "Apellido" -> categoria = 3;
            default -> {
                return;
            }
        }

        listaClientes.setAll(
                dao.filtrarCliente(buscar, categoria)
        );
    }

    // Limpiar filtro de clientes
    public void limpiarFiltroCliente() {
        txtBusquedaCliente.clear();
        cbFiltroCliente.getSelectionModel().clearSelection();
        listaClientes.setAll(dao.obtenerDataCliente());
    }


    // =====================================================================
    //  SERVICIOS
    // =====================================================================

    // Botón registrar: elige según el tipo de servicio
    public void selectServicio() throws SQLException, IOException {
        if (cbTservicio.getValue() == ETipoServicio.PESO) {
            crearSPeso();
        } else {
            crearSSeco();
        }
    }

    // Crear servicio por PESO
    public void crearSPeso() throws SQLException, IOException {
        String codigo = txtCodigo.getText();
        LocalDate date = LocalDate.now();
        double peso = (double) spPeso.getValue();
        EModalidad modalidad = cbModalidad.getValue();
        Cliente cliente = cbCliente.getValue();
        try {
            sPeso = new SPeso(codigo, date, ETipoServicio.PESO, modalidad, EEstado.PENDIENTE, cliente, peso);
            dao.createPeso(sPeso);
            obtenerDatos();
        } catch (IllegalArgumentException | IllegalAccessException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "ERROR", e.getMessage());
        }
    }

    // Crear servicio SECO
    public void crearSSeco() {
        String codigo = txtCodigo.getText();
        LocalDate date = LocalDate.now();
        EModalidad modalidad = cbModalidad.getValue();
        int cantidad = spCantidad.getValue();

        String categoria = cbCategoria.getValue();
        if(categoria == null){
            mostrarAlerta(Alert.AlertType.ERROR, "ERROR PARA CREAR SERVICIO", "La categoria no puede ser nula, debes seleccionar una.");
            return;
        }
        Cliente cliente = cbCliente.getValue();

        int valorCat = valorCategoria(categoria);
        try {
            sSeco = new SSeco(codigo, date, ETipoServicio.SECO, modalidad, EEstado.PENDIENTE, cliente, cantidad, valorCat);
            dao.createSeco(sSeco);
            listaServicios.add(sSeco);
            obtenerDatos();
        } catch (IllegalArgumentException | SQLException | IllegalAccessException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "ERROR", e.getMessage());
        }
    }

    // Valor numérico de una categoría
    private int valorCategoria(String categoria) {
        if (categoria.contains("$2.500")) {
            return 2500;
        } else if (categoria.contains("$3.000")) {
            return 3000;
        } else if (categoria.contains("$5.000")) {
            return 5000;
        } else if (categoria.contains("$7.000")){
            return 7000;
        } else{
            return 0;
        }
    }

    // Cambio de vista dependiente del tipo de servicio
    private void cambiarVistaServicio(ETipoServicio nuevo) {
        boolean esSeco = (nuevo == ETipoServicio.SECO);

        vbDatosSeco.setVisible(esSeco);
        vbDatosSeco.setManaged(esSeco);
        vbDatosSeco.setDisable(!esSeco);

        vbDatosPeso.setVisible(!esSeco);
        vbDatosPeso.setManaged(!esSeco);
        vbDatosPeso.setDisable(esSeco);

        if (esSeco){
            //Reiniciar datos de peso
            spPeso.getValueFactory().setValue(0.0);
        }else {
            //Reiniciar datos de seco
            spCantidad.getValueFactory().setValue(0);
            cbCategoria.getSelectionModel().clearSelection();
        }
        //reiniciar los labels de los precios
        lblValoBase.setText("$0");
        lblExpress.setText("$0");
        lblDescuento.setText("$0");
        lblTotal.setText("$0");
        lblFinal.setText("$0");

    }

    // Cargar servicio seleccionado en el formulario
    public void seleccionarServicio() {
        Servicio seleccionado = tvOrdn.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }

        // Datos generales
        txtCodigo.setText(seleccionado.getCodigo());
        txtFecha.setText(seleccionado.getFechaIngreso().toString());
        txtEstado.setText(seleccionado.getEstado().toString());
        // Cliente
        for (Cliente c : listaClientes) {
            if (c.getRut().equals(seleccionado.getCliente().getRut())) {
                cbCliente.getSelectionModel().select(c);
                break;
            }
        }

        // Modalidad
        cbModalidad.setValue(seleccionado.getModalidad());

        // Tipo de servicio
        cbTservicio.setValue(seleccionado.getServicio());

        // Datos específicos según el tipo
        if (seleccionado instanceof SPeso) {
            SPeso peso = (SPeso) seleccionado;
            spPeso.getValueFactory().setValue(peso.getPeso());

        } else if (seleccionado instanceof SSeco) {
            SSeco seco = (SSeco) seleccionado;
            spCantidad.getValueFactory().setValue(seco.getCantidad());

            for (String categoria : listaCategoria) {
                if (categoria.contains("$" + String.format("%,d", seco.getValorCategoria()).replace(",", "."))) {
                    cbCategoria.setValue(categoria);
                    break;
                }
            }
        }
        cbCliente.setDisable(true);
    }

    // Modificar servicio
    public void guardarModificacionServicio() {
        if(txtEstado.getText().equals("ENTREGADO")){
            mostrarAlerta(Alert.AlertType.ERROR, "ERROR AL MODIFICAR", "No se puede modificar los datos de un pedido ya entregado.");
            return;
        }
        Servicio seleccionado = tvOrdn.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING,"ATENCIÓN","Debe seleccionar un servicio para modificar.");
            return;
        }

        try {
            if (seleccionado instanceof SPeso) {
                SPeso peso = new SPeso(
                        seleccionado.getCodigo(),
                        seleccionado.getFechaIngreso(),
                        seleccionado.getServicio(),
                        cbModalidad.getValue(),
                        seleccionado.getEstado(),
                        seleccionado.getCliente(),
                        spPeso.getValue()
                );
                dao.modificarPeso(peso);
            } else if (seleccionado instanceof SSeco) {
                String categoria = cbCategoria.getValue();

                if (categoria == null) {
                    mostrarAlerta(
                            Alert.AlertType.WARNING,
                            "ATENCIÓN",
                            "Debe seleccionar una categoría."
                    );
                    return;
                }

                SSeco seco = new SSeco(
                        seleccionado.getCodigo(),
                        seleccionado.getFechaIngreso(),
                        seleccionado.getServicio(),
                        cbModalidad.getValue(),
                        seleccionado.getEstado(),
                        seleccionado.getCliente(),
                        spCantidad.getValue(),
                        valorCategoria(categoria)
                );
                dao.modificarSeco(seco);
            }

            mostrarAlerta(Alert.AlertType.INFORMATION,"ÉXITO","Servicio modificado correctamente.");

            obtenerDatos();
            limpiarDatos();

        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "ERROR", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR,"ERROR","No se pudo modificar el servicio: " + e.getMessage());
        } catch (IllegalAccessException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    // Eliminar servicio
    public void eliminarServicio() {
        // Obtener la fila seleccionada
        Servicio seleccionado = tvOrdn.getSelectionModel().getSelectedItem();

        // Verificar que exista una selección
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING,"ATENCIÓN","Debe seleccionar un servicio en la tabla para eliminar.");
            return;
        }

        // Confirmación
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar servicio");
        alerta.setHeaderText("¿Está seguro de eliminar esta orden?");
        alerta.setContentText("Código: " + seleccionado.getCodigo());

        if (alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            if(seleccionado.confirmEliminar()){
                try {
                    boolean eliminado = dao.eliminarServicio(seleccionado.getCodigo());
                    if (eliminado) {
                        listaServicios.remove(seleccionado);
                        mostrarAlerta(Alert.AlertType.INFORMATION,"ÉXITO","Servicio eliminado correctamente.");
                    } else {
                        mostrarAlerta(Alert.AlertType.WARNING,"ATENCIÓN","No se encontró el servicio en la base de datos.");
                    }
                } catch (SQLException e) {
                    mostrarAlerta(Alert.AlertType.ERROR,"ERROR","No se pudo eliminar el servicio: " + e.getMessage());
                }
            }
            else {
                mostrarAlerta(Alert.AlertType.ERROR,"ERROR","No se pudo eliminar el servicio: Este servicio esta catalogado como 'Entregado'");
            }
        }
    }

    // Marcar servicio como entregado
    @FXML
    private void cambioEstadoServicio() {
        for (Servicio s : listaServicios) {
            if (s.getCodigo().equals(txtCodigo.getText())) {
                Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
                alerta.setTitle("ENTREGA");
                alerta.setHeaderText("¿Está seguro de marcar este servicio como entregado?");
                alerta.setContentText(
                        "Se asignará el servicio como entregado.\n" +
                        "Esta acción no se puede deshacer."
                );
                if (alerta.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                    return;
                }
                try {
                    s.cambioEstado();
                    dao.cambioEstadoServicio(s);
                    obtenerDatos();
                    mostrarAlerta(Alert.AlertType.INFORMATION, "EXITO", "El servicio " + s.getCodigo() + " ha sido registrado como entregado.");
                } catch (IllegalArgumentException e) {
                    mostrarAlerta(Alert.AlertType.ERROR, "ERROR", e.getMessage());
                }
                return;
            }
        }
        mostrarAlerta(Alert.AlertType.ERROR, "ERROR", "El servicio no existe.");
    }

    // Filtrar servicios
    public void filtrar() throws SQLException {

        String buscar = txtBusqueda.getText();
        String valor = cbFiltro.getValue();

        if (buscar.isEmpty()) {
            listaServicios.setAll(dao.obtenerTodosServicios());
            return;
        }
        if (valor == null) {
            mostrarAlerta(Alert.AlertType.WARNING,"ATENCIÓN","Debe seleccionar una categoría de búsqueda.");
            return;
        }

        int categoria;
        switch (valor) {
            case "Todos" -> categoria = 1;
            case "Pendientes" -> categoria = 2;
            case "Entregados" -> categoria = 3;
            default -> { return; }
        }

        listaServicios.setAll(
                dao.filtrarServicio(buscar, categoria)
        );
    }

    // Limpiar filtro de servicios
    public void limpiarFiltroServicio() {
        txtBusqueda.clear();
        cbFiltro.getSelectionModel().clearSelection();
        listaServicios.setAll(dao.obtenerTodosServicios());
    }





    // =====================================================================
    //  EXTRAS (DATOS, RESTABLECER, LIMPIAR, AUXILIARES)
    // =====================================================================

    // Carga de datos en las tablas
    public void obtenerDatos() {
        List<Servicio> dataS = dao.obtenerTodosServicios();
        List<Cliente> dataC = dao.obtenerDataCliente();
        listaServicios.setAll(dataS);
        listaClientes.setAll(dataC);
    }

    // Restablecer todo
    public void restablecerTodo() {

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("RESTABLECER TODO");
        alerta.setHeaderText("¿Está seguro de eliminar todos los datos?");
        alerta.setContentText(
                "Se eliminarán TODOS los clientes y servicios de la base de datos.\n" +
                        "Esta acción no se puede deshacer."
        );

        if (alerta.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            // ELIMINAR DATOS DE MYSQL
            dao.eliminarTodosLosDatos();

            // LIMPIAR TEXTFIELD
            txtCodigo.clear();
            txtRut.clear();
            txtNombre.clear();
            txtApellido.clear();
            txtTelefono.clear();
            txtCorreo.clear();
            txtBusqueda.clear();
            txtBusquedaCliente.clear();

            // RESTABLECER FECHA Y ESTADO
            txtFecha.setText(LocalDate.now().toString());
            txtEstado.setText("PENDIENTE");

            // RESTABLECER SPINNER
            spPeso.getValueFactory().setValue(0.0);
            spCantidad.getValueFactory().setValue(0);

            // LIMPIAR COMBOBOX
            cbCliente.getItems().clear();
            cbCategoria.getSelectionModel().clearSelection();
            cbModalidad.getSelectionModel().clearSelection();
            cbFiltro.getSelectionModel().clearSelection();

            // RESTABLECER TIPO DE SERVICIO
            cbTservicio.getSelectionModel().selectFirst();

            // LIMPIAR TABLAS
            listaServicios.clear();
            listaClientes.clear();

            tvOrdn.getSelectionModel().clearSelection();
            tvClientes.getSelectionModel().clearSelection();

            // RESTABLECER LABELS
            lblValoBase.setText("0");
            lblExpress.setText("0");
            lblDescuento.setText("0");
            lblTotal.setText("0");
            lblFinal.setText("0");
            lblOrdenesVisibles.setText("Órdenes visibles: 0");

            // RESTABLECER CAMPOS BLOQUEADOS
            txtFecha.setEditable(false);
            txtEstado.setEditable(false);

            // RESTABLECER VISTA
            cambiarVistaServicio(cbTservicio.getValue());

            mostrarAlerta(Alert.AlertType.INFORMATION,"ÉXITO","Todos los datos fueron eliminados correctamente.");

        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR,"ERROR","No se pudieron eliminar los datos: " + e.getMessage());
        }
    }

    // Limpiar datos del formulario
    public void limpiarDatos() {
        txtCodigo.setText("");
        txtRut.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        spPeso.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(0, 100, 0, 1));
        spCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100, 0, 1));
        cbCliente.getSelectionModel().clearSelection();
        cbCategoria.getSelectionModel().clearSelection();
        cbModalidad.getSelectionModel().clearSelection();

        cbCliente.setDisable(false);
    }

    // Alertas
    public void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // ToString (se usa para mostrar la fecha de hoy)
    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("");
        sb.append(date);
        return sb.toString();
    }


    // Mostrar precio actualizado de SPeso
    public void actualizarTotalSPeso(){
        double peso = spPeso.getValue();
        EModalidad modalidad = cbModalidad.getValue();
        double totalParcial = peso * 3500;

        lblFinal.setText(String.valueOf("$"+ sPeso.calculoValorFinal(totalParcial, modalidad)));
        lblValoBase.setText("$3500");
        lblDescuento.setText(String.valueOf("-$" + sPeso.calculoDescuento(totalParcial)));
        lblExpress.setText(String.valueOf("+$" + sPeso.calculoRecargo(modalidad, totalParcial)));
    }

    // Mostrar precio actualizado de SSeco
    public void actualizarTotalSSeco(){
        String categoria = cbCategoria.getValue();
        EModalidad modalidad = cbModalidad.getValue();
        int cantidad = spCantidad.getValue();

        if (categoria == null){
            return;
        }

        if (categoria.contains("$2.500")) {
            double totalParcial = cantidad * 2500;
            lblValoBase.setText("$2500");
            calculoSeco(totalParcial,modalidad);

        } else if (categoria.contains("$3.000")) {
            double totalParcial = cantidad * 3000;
            lblValoBase.setText("$3000");
            calculoSeco(totalParcial,modalidad);

        } else if (categoria.contains("$5.000")) {
            double totalParcial = cantidad * 5000;
            lblValoBase.setText("$5000");
            calculoSeco(totalParcial,modalidad);

        } else if (categoria.contains("$7.000")){
            double totalParcial = cantidad * 7000;
            lblValoBase.setText("$7000");
            calculoSeco(totalParcial,modalidad);

        } else{
            lblValoBase.setText("$0");
            calculoSeco(0,modalidad);
        }
    }
    public void calculoSeco(double totalParcial, EModalidad modalidad){

        lblDescuento.setText(String.valueOf("-$" + sSeco.calculoDescuento(totalParcial)));
        lblExpress.setText(String.valueOf("+$" + sSeco.calculoRecargo(modalidad, totalParcial)));
        lblFinal.setText(String.valueOf("$" + sSeco.calculoValorFinal(totalParcial, modalidad)));
    }

    public void actualizarTotalTabla(){
        double total = 0;
        for (Servicio s : listaServicios){
            total += s.getTotal();
        }
        lbltotalServicios.setText(String.valueOf(total));
        lblOrdenesVisibles.setText(String.valueOf(listaServicios.size()));
    }

    public void mostrarClientes() {
        clientesEnTabla.setText(String.valueOf(listaClientes.size()) + " Clientes registrados.");
    }
}