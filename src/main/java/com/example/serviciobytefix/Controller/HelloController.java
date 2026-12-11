package com.example.serviciobytefix.controller;

import com.example.serviciobytefix.dao.TicketDAO;
import com.example.serviciobytefix.dao.TicketDAOMySQL;
import com.example.serviciobytefix.model.Computador;
import com.example.serviciobytefix.model.EstadoTicket;
import com.example.serviciobytefix.model.Notebook;
import com.example.serviciobytefix.model.Smartphone;
import com.example.serviciobytefix.model.Tablet;
import com.example.serviciobytefix.model.Ticketdesoporte;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class HelloController {

    private static final String OPCION_TODOS = "Todos";
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String RUTA_FORMULARIO = "/com/example/serviciobytefix/ticket-form-view.fxml";
    private static final String RUTA_ESTILOS = "/com/example/serviciobytefix/estilos.css";
    private static final List<String> ESTILOS_FILA = List.of(
            "fila-ingresado", "fila-diagnostico", "fila-reparacion", "fila-pruebas", "fila-entregado"
    );

    private final TicketDAO ticketDAO = new TicketDAOMySQL();
    private final ObservableList<Ticketdesoporte> tickets = FXCollections.observableArrayList();
    private FilteredList<Ticketdesoporte> filtrados;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private Label lblMostrando;
    @FXML private TableView<Ticketdesoporte> tabla;
    @FXML private TableColumn<Ticketdesoporte, String> colCodigo;
    @FXML private TableColumn<Ticketdesoporte, String> colTipo;
    @FXML private TableColumn<Ticketdesoporte, String> colEquipo;
    @FXML private TableColumn<Ticketdesoporte, String> colCliente;
    @FXML private TableColumn<Ticketdesoporte, String> colEstado;
    @FXML private TableColumn<Ticketdesoporte, String> colGarantia;
    @FXML private TableColumn<Ticketdesoporte, Double> colCosto;
    @FXML private Label lblMensaje;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colEquipo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMarca() + " " + c.getValue().getModelo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getDescripcion()));
        colGarantia.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().calcularDiasGarantia() + " días"));
        colCosto.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().calcularCostoReparacion()));
        colCosto.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double costo, boolean vacia) {
                super.updateItem(costo, vacia);
                setText(vacia || costo == null ? null : formatearCosto(costo));
            }
        });

        tabla.setPlaceholder(new Label("No hay tickets registrados."));
        tabla.setRowFactory(t -> new TableRow<>() {
            @Override
            protected void updateItem(Ticketdesoporte ticket, boolean vacia) {
                super.updateItem(ticket, vacia);
                getStyleClass().removeAll(ESTILOS_FILA);
                if (!vacia && ticket != null) {
                    getStyleClass().add(estiloDeEstado(ticket.getEstado()));
                }
            }
        });

        filtrados = new FilteredList<>(tickets, t -> true);
        SortedList<Ticketdesoporte> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);

        cbFiltroTipo.setItems(FXCollections.observableArrayList(
                OPCION_TODOS, Notebook.TIPO, Computador.TIPO, Smartphone.TIPO, Tablet.TIPO));
        cbFiltroTipo.setValue(OPCION_TODOS);

        txtBuscar.textProperty().addListener((obs, ant, act) -> aplicarFiltros());
        cbFiltroTipo.valueProperty().addListener((obs, ant, act) -> aplicarFiltros());

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, ant, act) -> {
            if (act != null) {
                mostrarInfo(describirDetalle(act));
            }
        });

        cargarTabla();
        mostrarInfo("Registra un ticket o selecciona uno de la tabla para ver su detalle, editarlo o eliminarlo.");
    }

    @FXML
    private void onRegistrar() {
        try {
            Ticketdesoporte guardado = abrirFormulario(null);
            if (guardado != null) {
                cargarTabla();
                mostrarExito("Ticket " + guardado.getCodigo() + " registrado correctamente.");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Ticketdesoporte seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un ticket de la tabla para editar.");
            return;
        }
        // R1: un elemento en el último estado no puede editarse
        if (seleccionado.getEstado().esFinal()) {
            mostrarError("Error: El ticket " + seleccionado.getCodigo()
                    + " está en estado 'Entregado' y no puede editarse.");
            return;
        }
        try {
            Ticketdesoporte guardado = abrirFormulario(seleccionado);
            if (guardado != null) {
                cargarTabla();
                mostrarExito("Ticket " + guardado.getCodigo() + " actualizado correctamente.");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Ticketdesoporte seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un ticket de la tabla para eliminar.");
            return;
        }
        // R1: un elemento en el último estado no puede eliminarse
        if (seleccionado.getEstado().esFinal()) {
            mostrarError("Error: El ticket " + seleccionado.getCodigo()
                    + " está en estado 'Entregado' y no puede eliminarse.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el ticket " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Equipo: " + seleccionado.getMarca() + " " + seleccionado.getModelo()
                + "\nCliente: " + seleccionado.getCliente().getNombreCompleto()
                + "\nEsta acción no se puede deshacer.");
        confirmacion.getDialogPane().getStylesheets()
                .add(getClass().getResource(RUTA_ESTILOS).toExternalForm());

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }

        try {
            if (ticketDAO.eliminar(seleccionado.getId())) {
                cargarTabla();
                mostrarExito("Ticket " + seleccionado.getCodigo() + " eliminado correctamente.");
            } else {
                mostrarError("No se encontró el ticket en la base de datos.");
            }
        } catch (SQLException e) {
            mostrarError("Error al eliminar en base de datos: " + e.getMessage());
        }
    }

    private Ticketdesoporte abrirFormulario(Ticketdesoporte ticket) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA_FORMULARIO));
        Parent raiz = loader.load();
        TicketFormController controlador = loader.getController();
        if (ticket != null) {
            controlador.cargarParaEdicion(ticket);
        }

        Stage ventana = new Stage();
        ventana.initOwner(tabla.getScene().getWindow());
        ventana.initModality(Modality.WINDOW_MODAL);
        ventana.setTitle(ticket == null ? "ByteFix — Nuevo ticket" : "ByteFix — Editar ticket");
        ventana.setScene(new Scene(raiz));
        ventana.showAndWait();

        return controlador.getTicketGuardado();
    }

    private void cargarTabla() {
        try {
            tickets.setAll(ticketDAO.obtenerTodos());
        } catch (SQLException | IllegalArgumentException e) {
            tickets.clear();
            mostrarError("Error al cargar los tickets: " + e.getMessage());
        }
        actualizarIndicadores();
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cbFiltroTipo.getValue();
        boolean todos = tipo == null || OPCION_TODOS.equals(tipo);

        filtrados.setPredicate(ticket ->
                (todos || ticket.getTipo().equals(tipo))
                        && (texto.isEmpty()
                        || ticket.getCodigo().toLowerCase().contains(texto)
                        || ticket.getCliente().getRut().toLowerCase().contains(texto)
                        || ticket.getCliente().getNombreCompleto().toLowerCase().contains(texto))
        );
        actualizarIndicadores();
    }

    private void actualizarIndicadores() {
        double suma = 0;
        for (Ticketdesoporte t : tickets) {
            suma += t.calcularCostoReparacion();
        }
        lblCantidad.setText("Tickets registrados: " + tickets.size());
        lblTotal.setText("Total estimado: " + formatearCosto(suma));
        lblMostrando.setText("Mostrando: " + filtrados.size());
    }

    private String describirDetalle(Ticketdesoporte t) {
        String extra = "";
        if (t instanceof Notebook n) {
            extra = " | RAM: " + n.getMemoria() + " GB | Respaldo: " + (n.isRespaldoDatos() ? "Sí" : "No");
        } else if (t instanceof Computador c) {
            extra = " | RAM: " + c.getMemoria() + " GB | Respaldo: " + (c.isRespaldoDatos() ? "Sí" : "No");
        } else if (t instanceof Smartphone s) {
            extra = " | Almacenamiento: " + s.getAlmacenamiento() + " GB | Pantalla: " + s.getEstadoPantalla();
        } else if (t instanceof Tablet tb) {
            extra = " | Almacenamiento: " + tb.getAlmacenamiento() + " GB | Pantalla: " + tb.getEstadoPantalla();
        }
        return t.getCodigo() + " — Falla: " + t.getFallaReportada()
                + extra + " | Correo cliente: " + t.getCliente().getCorreo();
    }

    private String estiloDeEstado(EstadoTicket estado) {
        return switch (estado) {
            case INGRESADO -> "fila-ingresado";
            case EN_DIAGNOSTICO -> "fila-diagnostico";
            case EN_REPARACION -> "fila-reparacion";
            case PRUEBAS_FINALES -> "fila-pruebas";
            case ENTREGADO -> "fila-entregado";
        };
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String msg) { mostrarMensaje(msg, "mensaje-exito"); }
    private void mostrarInfo(String msg) { mostrarMensaje(msg, "mensaje-info"); }
    private void mostrarError(String msg) { mostrarMensaje(msg, "mensaje-error"); }

    private void mostrarMensaje(String msg, String estilo) {
        lblMensaje.getStyleClass().setAll("label", "mensaje", estilo);
        lblMensaje.setText(msg);
    }
}