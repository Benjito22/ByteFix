package com.example.serviciobytefix.controller;

import com.example.serviciobytefix.dao.ClienteDAO;
import com.example.serviciobytefix.dao.ClienteDAOMySQL;
import com.example.serviciobytefix.dao.TicketDAO;
import com.example.serviciobytefix.dao.TicketDAOMySQL;
import com.example.serviciobytefix.model.Cliente;
import com.example.serviciobytefix.model.Computador;
import com.example.serviciobytefix.model.EstadoPantalla;
import com.example.serviciobytefix.model.EstadoTicket;
import com.example.serviciobytefix.model.Notebook;
import com.example.serviciobytefix.model.ReglaNegocioException;
import com.example.serviciobytefix.model.Smartphone;
import com.example.serviciobytefix.model.Tablet;
import com.example.serviciobytefix.model.Ticketdesoporte;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TicketFormController {

    private final TicketDAO ticketDAO = new TicketDAOMySQL();
    private final ClienteDAO clienteDAO = new ClienteDAOMySQL();

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtFalla;
    @FXML private ComboBox<EstadoTicket> cbEstado;
    @FXML private TextField txtMemoria;
    @FXML private ComboBox<String> cbRespaldo;
    @FXML private TextField txtAlmacenamiento;
    @FXML private ComboBox<EstadoPantalla> cbEstadoPantalla;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private CheckBox chkClienteNuevo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtCorreo;
    @FXML private Button btnGuardar;
    @FXML private Label lblMensaje;

    private Ticketdesoporte enEdicion;
    private Ticketdesoporte ticketGuardado;

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(
                Notebook.TIPO, Computador.TIPO, Smartphone.TIPO, Tablet.TIPO));
        cbTipo.valueProperty().addListener((obs, ant, act) -> actualizarCamposPorTipo());

        cbEstado.setItems(FXCollections.observableArrayList(EstadoTicket.INGRESADO));
        cbEstado.setValue(EstadoTicket.INGRESADO);
        cbEstado.setDisable(true);

        cbRespaldo.setItems(FXCollections.observableArrayList("Sí", "No"));
        cbEstadoPantalla.setItems(FXCollections.observableArrayList(EstadoPantalla.values()));

        chkClienteNuevo.selectedProperty().addListener((obs, ant, act) -> actualizarCamposCliente());

        cargarClientes();
        actualizarCamposPorTipo();
        actualizarCamposCliente();
        mostrarInfo("Completa los datos obligatorios y presiona Guardar.");
    }

    public void cargarParaEdicion(Ticketdesoporte ticket) {
        if (ticket == null) {
            return;
        }
        enEdicion = ticket;
        lblTitulo.setText("Editar ticket " + ticket.getCodigo());
        btnGuardar.setText("Guardar cambios");

        cbTipo.setValue(ticket.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(ticket.getCodigo());
        txtCodigo.setDisable(true);
        txtMarca.setText(ticket.getMarca());
        txtModelo.setText(ticket.getModelo());
        txtFalla.setText(ticket.getFallaReportada());

        // R1: solo puede mantenerse en su estado actual o avanzar al siguiente
        List<EstadoTicket> permitidos = new ArrayList<>();
        permitidos.add(ticket.getEstado());
        if (ticket.getEstado().siguiente() != null) {
            permitidos.add(ticket.getEstado().siguiente());
        }
        cbEstado.setItems(FXCollections.observableArrayList(permitidos));
        cbEstado.setValue(ticket.getEstado());
        cbEstado.setDisable(false);

        chkClienteNuevo.setSelected(false);
        actualizarCamposCliente();
        for (Cliente c : cbCliente.getItems()) {
            if (c.getId() == ticket.getCliente().getId()) {
                cbCliente.setValue(c);
                break;
            }
        }

        if (ticket instanceof Notebook n) {
            txtMemoria.setText(String.valueOf(n.getMemoria()));
            cbRespaldo.setValue(n.isRespaldoDatos() ? "Sí" : "No");
        } else if (ticket instanceof Computador c) {
            txtMemoria.setText(String.valueOf(c.getMemoria()));
            cbRespaldo.setValue(c.isRespaldoDatos() ? "Sí" : "No");
        } else if (ticket instanceof Smartphone s) {
            txtAlmacenamiento.setText(String.valueOf(s.getAlmacenamiento()));
            cbEstadoPantalla.setValue(s.getEstadoPantalla());
        } else if (ticket instanceof Tablet t) {
            txtAlmacenamiento.setText(String.valueOf(t.getAlmacenamiento()));
            cbEstadoPantalla.setValue(t.getEstadoPantalla());
        }

        mostrarInfo("Modifica los datos necesarios. El código no es editable y el estado solo avanza un paso.");
    }

    public Ticketdesoporte getTicketGuardado() {
        return ticketGuardado;
    }

    @FXML
    private void onGuardar() {
        try {
            Cliente cliente = obtenerCliente();
            Ticketdesoporte ticket = construirTicket(cliente);

            // Validar código único ANTES de insertar cliente nuevo
            if (enEdicion == null && ticketDAO.existeCodigo(ticket.getCodigo())) {
                throw new ReglaNegocioException(
                        "Error: El código " + ticket.getCodigo() + " ya existe. Ingresa uno distinto.");
            }

            if (cliente.getId() == 0 && !clienteDAO.insertar(cliente)) {
                mostrarError("No se pudo registrar el cliente nuevo en la base de datos.");
                return;
            }

            boolean ok;
            if (enEdicion == null) {
                ok = ticketDAO.insertar(ticket);
            } else {
                ticket.setId(enEdicion.getId());
                ok = ticketDAO.actualizar(ticket);
            }

            if (!ok) {
                mostrarError("No se guardaron cambios en la base de datos.");
                return;
            }

            ticketGuardado = ticket;
            cerrar();

        } catch (ReglaNegocioException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error en la base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        ticketGuardado = null;
        cerrar();
    }

    private Cliente obtenerCliente() throws SQLException, ReglaNegocioException {
        if (chkClienteNuevo.isSelected()) {
            Cliente nuevo = new Cliente(txtRut.getText(), txtNombreCliente.getText(), txtCorreo.getText());
            if (clienteDAO.existeRut(nuevo.getRut())) {
                throw new ReglaNegocioException(
                        "Error: Ya existe un cliente con el RUT " + nuevo.getRut() + ". Selecciónalo en la lista.");
            }
            return nuevo;
        }
        Cliente existente = cbCliente.getValue();
        if (existente == null) {
            throw new IllegalArgumentException("Error: Selecciona un cliente registrado o marca 'Registrar un cliente nuevo'.");
        }
        return existente;
    }

    private Ticketdesoporte construirTicket(Cliente cliente) {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Error: Debe seleccionar el tipo de equipo.");
        }

        String codigo = (enEdicion == null) ? txtCodigo.getText() : enEdicion.getCodigo();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        String falla = txtFalla.getText();

        Ticketdesoporte ticket;
        if (Notebook.TIPO.equals(tipo) || Computador.TIPO.equals(tipo)) {
            int ram = leerEntero(txtMemoria.getText(), "Error: La memoria RAM debe ser un número entero entre 4 y 128 GB.");
            boolean respaldo = leerRespaldo();
            ticket = Notebook.TIPO.equals(tipo)
                    ? new Notebook(codigo, marca, modelo, falla, cliente, ram, respaldo)
                    : new Computador(codigo, marca, modelo, falla, cliente, ram, respaldo);
        } else {
            int almacenamiento = leerEntero(txtAlmacenamiento.getText(),
                    "Error: El almacenamiento debe ser un número entero entre 32 y 1024 GB.");
            EstadoPantalla pantalla = cbEstadoPantalla.getValue();
            ticket = Smartphone.TIPO.equals(tipo)
                    ? new Smartphone(codigo, marca, modelo, falla, cliente, almacenamiento, pantalla)
                    : new Tablet(codigo, marca, modelo, falla, cliente, almacenamiento, pantalla);
        }

        if (enEdicion != null) {
            ticket.setEstado(cbEstado.getValue());
        }
        return ticket;
    }

    private int leerEntero(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private boolean leerRespaldo() {
        String opcion = cbRespaldo.getValue();
        if (opcion == null) {
            throw new IllegalArgumentException("Error: Debe indicar explícitamente si requiere respaldo (Sí o No).");
        }
        return "Sí".equals(opcion);
    }

    private void cargarClientes() {
        try {
            cbCliente.setItems(FXCollections.observableArrayList(clienteDAO.obtenerTodos()));
        } catch (SQLException e) {
            mostrarError("Error al cargar clientes: " + e.getMessage());
        }
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esPcONotebook = Notebook.TIPO.equals(tipo) || Computador.TIPO.equals(tipo);
        boolean esMovil = Smartphone.TIPO.equals(tipo) || Tablet.TIPO.equals(tipo);

        txtMemoria.setDisable(!esPcONotebook);
        cbRespaldo.setDisable(!esPcONotebook);
        txtAlmacenamiento.setDisable(!esMovil);
        cbEstadoPantalla.setDisable(!esMovil);

        if (!esPcONotebook) {
            txtMemoria.clear();
            cbRespaldo.setValue(null);
        }
        if (!esMovil) {
            txtAlmacenamiento.clear();
            cbEstadoPantalla.setValue(null);
        }

        if (Notebook.TIPO.equals(tipo)) {
            txtCodigo.setPromptText("Ej: NT-100234");
        } else if (Computador.TIPO.equals(tipo)) {
            txtCodigo.setPromptText("Ej: PC-589012");
        } else if (Smartphone.TIPO.equals(tipo)) {
            txtCodigo.setPromptText("Ej: SM-200456");
        } else if (Tablet.TIPO.equals(tipo)) {
            txtCodigo.setPromptText("Ej: TB-100234");
        }
    }

    private void actualizarCamposCliente() {
        boolean nuevo = chkClienteNuevo.isSelected();
        cbCliente.setDisable(nuevo);
        txtRut.setDisable(!nuevo);
        txtNombreCliente.setDisable(!nuevo);
        txtCorreo.setDisable(!nuevo);
    }

    private void cerrar() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }

    private void mostrarInfo(String msg) { mostrarMensaje(msg, "mensaje-info"); }
    private void mostrarError(String msg) { mostrarMensaje(msg, "mensaje-error"); }

    private void mostrarMensaje(String msg, String estilo) {
        lblMensaje.getStyleClass().setAll("label", "mensaje", estilo);
        lblMensaje.setText(msg);
    }
}