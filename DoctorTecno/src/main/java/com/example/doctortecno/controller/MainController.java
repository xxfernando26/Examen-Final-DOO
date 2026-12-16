package com.example.doctortecno.controller;

import com.example.doctortecno.dao.OrdenDAO;
import com.example.doctortecno.dao.OrdenMySQLDAO;
import com.example.doctortecno.dao.PersistenciaException;
import com.example.doctortecno.model.Celular;
import com.example.doctortecno.model.Cliente;
import com.example.doctortecno.model.Equipo;
import com.example.doctortecno.model.Notebook;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la ventana principal de la aplicación.
 * <p>
 * Gestiona el formulario, la tabla y el área de mensajes. Para leer y guardar
 * la información trabaja únicamente con la interfaz {@link OrdenDAO}; no
 * conoce el mecanismo de almacenamiento que hay detrás.
 */
public class MainController {

    private static final String TIPO_NOTEBOOK = "Notebook";
    private static final String TIPO_CELULAR = "Celular";
    private static final String TEXTO_REGISTRAR = "Registrar orden";
    private static final String TEXTO_GUARDAR = "Guardar cambios";

    // --- Formulario ---
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtSerie;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtFalla;
    @FXML private TextField txtCostoRepuestos;
    @FXML private TextField txtRamGb;
    @FXML private CheckBox chkIncluyeCargador;
    @FXML private TextField txtImei;
    @FXML private CheckBox chkSoloSoftware;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    // --- Búsqueda y Tabla ---
    @FXML private TextField txtBuscar;
    @FXML private TableView<Equipo> tablaOrdenes;
    @FXML private TableColumn<Equipo, String> colCodigo;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colCliente;
    @FXML private TableColumn<Equipo, String> colEquipo;
    @FXML private TableColumn<Equipo, String> colDetalle;
    @FXML private TableColumn<Equipo, String> colFalla;
    @FXML private TableColumn<Equipo, String> colGarantia;
    @FXML private TableColumn<Equipo, Number> colCosto;
    @FXML private TableColumn<Equipo, String> colEstado;

    // --- Área de mensajes ---
    @FXML private Label lblMensaje;

    /** Órdenes de reparación que muestra la tabla. */
    private final ObservableList<Equipo> ordenes = FXCollections.observableArrayList();

    /** Implementación de almacenamiento que utiliza la aplicación. */
    private final OrdenDAO dao = new OrdenMySQLDAO();

    /** Orden que se está editando; null cuando el formulario está en modo registro. */
    private Equipo ordenEnEdicion;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_NOTEBOOK, TIPO_CELULAR));
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        configurarTabla();
        actualizarCamposPorTipo();
        btnCancelar.setDisable(true);

        cargarOrdenes();
    }
    /** Vincula cada columna de la tabla con los atributos y métodos de Equipo. */
    private void configurarTabla() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCliente().getNombre() + " (" + d.getValue().getCliente().getRut() + ")"));
        colEquipo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMarca() + " " + d.getValue().getModelo()));
        colDetalle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDetalleTecnico()));
        colFalla.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFalla()));
        colGarantia.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDiasGarantia() + " días"));
        colCosto.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().calcularCostoTotal()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        // Formatea el costo total en pesos chilenos (ej: $37.000)
        NumberFormat formatoPesos = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
        colCosto.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacia) {
                super.updateItem(valor, vacia);
                if (vacia || valor == null) {
                    setText(null);
                } else {
                    setText("$" + formatoPesos.format(valor.doubleValue()));
                }
            }
        });

        tablaOrdenes.setItems(ordenes);
    }


    // Acciones de los botones
    /** Registra una orden nueva o guarda los cambios de la orden en edición. */
    @FXML
    private void onRegistrar() {
        Equipo equipo;
        try {
            equipo = crearOrdenDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
            return;
        }

        try {
            if (ordenEnEdicion == null) {
                // Modo creación: verifica que el código no esté duplicado antes de insertar
                if (dao.existeCodigo(equipo.getCodigo())) {
                    mostrarMensaje("Ya existe una orden registrada con el código " + equipo.getCodigo() + ".");
                    return;
                }
                dao.insertar(equipo);
                mostrarMensaje("Orden " + equipo.getCodigo() + " (" + equipo.getTipo() + ") registrada correctamente.");

            } else {
                // Modo edición: conserva el ID y el estado actual de la orden
                equipo.setId(ordenEnEdicion.getId());
                equipo.setEstado(ordenEnEdicion.getEstado());
                dao.actualizar(equipo);
                mostrarMensaje("Orden " + equipo.getCodigo() + " actualizada correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al guardar la información: " + e.getMessage());
            return;
        }

        recargarTabla();
        limpiarFormulario();
    }

    /** Carga en el formulario la orden seleccionada para modificar sus datos. */
    @FXML
    private void onEditar() {
        Equipo seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Debe seleccionar una orden de la tabla para editarla.");
            return;
        }

        ordenEnEdicion = seleccionada;
        // Bloquea campos clave (tipo, código y RUT) para mantener integridad en la edición
        cmbTipo.setValue(seleccionada.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(seleccionada.getCodigo());
        txtCodigo.setDisable(true);

        txtRut.setText(seleccionada.getCliente().getRut());
        txtRut.setDisable(true);
        txtNombre.setText(seleccionada.getCliente().getNombre());
        txtTelefono.setText(seleccionada.getCliente().getTelefono());

        txtSerie.setText(seleccionada.getNumeroSerie());
        txtMarca.setText(seleccionada.getMarca());
        txtModelo.setText(seleccionada.getModelo());
        txtFalla.setText(seleccionada.getFalla());
        txtCostoRepuestos.setText(String.valueOf((int) seleccionada.getCostoRepuestos()));
        // Bloquea campos clave (tipo, código y RUT) para mantener integridad en la edición
        if (seleccionada instanceof Notebook) {
            Notebook nb = (Notebook) seleccionada;
            txtRamGb.setText(String.valueOf(nb.getRamGb()));
            chkIncluyeCargador.setSelected(nb.isIncluyeCargador());
        } else if (seleccionada instanceof Celular) {
            Celular cel = (Celular) seleccionada;
            txtImei.setText(cel.getImei());
            chkSoloSoftware.setSelected(cel.isSoloSoftware());
        }

        btnRegistrar.setText(TEXTO_GUARDAR);
        btnCancelar.setDisable(false);
        mostrarMensaje("Editando orden " + seleccionada.getCodigo() + ". Modifique los datos y presione " + TEXTO_GUARDAR + ".");
    }

    /** Avanza el estado de la orden seleccionada a la siguiente etapa de reparación. */
    @FXML
    private void onAvanzarEtapa() {
        Equipo seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Debe seleccionar una orden de la tabla para avanzar su etapa.");
            return;
        }

        String actual = seleccionada.getEstado();
        String siguiente;

        // Flujo secuencial de estados de la orden
        if (actual.equals("Recibido")) {
            siguiente = "En reparación";
        } else if (actual.equals("En reparación")) {
            siguiente = "Listo para entrega";
        } else if (actual.equals("Listo para entrega")) {
            siguiente = "Entregado";
        } else {
            mostrarMensaje("La orden " + seleccionada.getCodigo() + " ya se encuentra en etapa 'Entregado'.");
            return;
        }

        try {
            seleccionada.setEstado(siguiente);
            dao.actualizar(seleccionada);
            recargarTabla();
            mostrarMensaje("Orden " + seleccionada.getCodigo() + " avanzó a etapa: " + siguiente + ".");
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al actualizar etapa: " + e.getMessage());
        }
    }

    /** Descarta la edición en curso y vuelve el formulario al modo registro. */
    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarMensaje("Edición cancelada.");
    }

    /** Elimina la orden seleccionada en la tabla si se encuentra en estado Recibido. */
    @FXML
    private void onEliminar() {
        Equipo seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Debe seleccionar una orden de la tabla para eliminarla.");
            return;
        }
    // Regla de negocio: solo se permite eliminar órdenes que aún no entran a taller
        if (!seleccionada.getEstado().equals("Recibido")) {
            mostrarMensaje("Solo se pueden eliminar órdenes que estén en estado 'Recibido'.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Está seguro de eliminar la orden " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro de la base de datos.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                dao.eliminar(seleccionada.getId());
            } catch (PersistenciaException e) {
                mostrarMensaje("Error al eliminar la orden: " + e.getMessage());
                return;
            }

            if (seleccionada == ordenEnEdicion) {
                limpiarFormulario();
            }
            recargarTabla();
            mostrarMensaje("Orden " + seleccionada.getCodigo() + " eliminada correctamente.");
        }
    }

    /** Filtra las órdenes de la tabla según el código o RUT ingresado. */
    @FXML
    private void onBuscar() {
        String filtro = txtBuscar.getText().trim();
        try {
            ordenes.setAll(dao.buscarPorCodigoORut(filtro));
            mostrarMensaje("Se encontraron " + ordenes.size() + " orden(es).");
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al buscar órdenes: " + e.getMessage());
        }
    }

    /** Limpia el buscador y vuelve a mostrar todas las órdenes registradas. */
    @FXML
    private void onVerTodas() {
        txtBuscar.clear();
        cargarOrdenes();
    }

    // ----------------------------------------------------------------------
    // Carga de datos
    // ----------------------------------------------------------------------

    /** Carga la información almacenada al iniciar la aplicación. */
    private void cargarOrdenes() {
        if (recargarTabla()) {
            if (ordenes.isEmpty()) {
                mostrarMensaje("No hay órdenes de reparación registradas.");
            } else {
                mostrarMensaje(ordenes.size() + " orden(es) cargada(s).");
            }
        }
    }

    /**
     * Vuelve a leer la información almacenada y la muestra en la tabla.
     *
     * @return true si la lectura fue exitosa
     */
    private boolean recargarTabla() {
        try {
            ordenes.setAll(dao.obtenerTodos());
            return true;
        } catch (PersistenciaException e) {
            ordenes.clear();
            mostrarMensaje("Error al leer la información: " + e.getMessage());
            return false;
        }
    }

    // ----------------------------------------------------------------------
    // Formulario
    // ----------------------------------------------------------------------

    /**
     * Valida los datos del formulario y construye la orden correspondiente.
     *
     * @throws IllegalArgumentException si algún dato no es válido
     */
    private Equipo crearOrdenDesdeFormulario() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo de equipo: debe seleccionar Notebook o Celular.");
        }

        Cliente cliente = new Cliente(
                txtRut.getText(),
                txtNombre.getText(),
                txtTelefono.getText()
        );

        String codigo = txtCodigo.getText();
        String serie = txtSerie.getText();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        String falla = txtFalla.getText();
        double costoRepuestos = leerCostoRepuestos();

        if (TIPO_NOTEBOOK.equals(tipo)) {
            int ramGb = leerRamGb();
            return new Notebook(cliente, codigo, serie, marca, modelo, falla,
                    costoRepuestos, "Recibido", chkIncluyeCargador.isSelected(), ramGb);
        }

        return new Celular(cliente, codigo, serie, marca, modelo, falla,
                costoRepuestos, "Recibido", txtImei.getText(), chkSoloSoftware.isSelected());
    }
    /** Convierte y valida el campo de costo de repuestos (asume 0 si queda vacío). */
    private double leerCostoRepuestos() {
        String texto = txtCostoRepuestos.getText().trim();
        if (texto.isEmpty()) {
            return 0;
        }
        double costo;
        try {
            costo = Double.parseDouble(texto.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Costo de repuestos: debe ingresar un valor numérico válido.");
        }
        if (costo < 0) {
            throw new IllegalArgumentException("Costo de repuestos: no puede ser negativo.");
        }
        return costo;
    }
    /** Convierte y valida que la memoria RAM sea un entero entre 4 y 64 GB. */
    private int leerRamGb() {
        int ram;
        try {
            ram = Integer.parseInt(txtRamGb.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("RAM (GB): debe ser un número entero entre 4 y 64.");
        }
        if (ram < 4 || ram > 64) {
            throw new IllegalArgumentException("RAM (GB): debe estar entre 4 y 64 GB.");
        }
        return ram;
    }

    /** Habilita solo los campos propios del tipo seleccionado. */
    private void actualizarCamposPorTipo() {
        boolean esNotebook = TIPO_NOTEBOOK.equals(cmbTipo.getValue());
        boolean esCelular = TIPO_CELULAR.equals(cmbTipo.getValue());
        txtRamGb.setDisable(!esNotebook);
        chkIncluyeCargador.setDisable(!esNotebook);
        txtImei.setDisable(!esCelular);
        chkSoloSoftware.setDisable(!esCelular);
    }

    /** Deja el formulario vacío y en modo registro. */
    private void limpiarFormulario() {
        ordenEnEdicion = null;
        cmbTipo.setDisable(false);
        cmbTipo.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtRut.setDisable(false);
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtSerie.clear();
        txtMarca.clear();
        txtModelo.clear();
        txtFalla.clear();
        txtCostoRepuestos.clear();
        txtRamGb.clear();
        chkIncluyeCargador.setSelected(false);
        txtImei.clear();
        chkSoloSoftware.setSelected(false);
        btnRegistrar.setText(TEXTO_REGISTRAR);
        btnCancelar.setDisable(true);
        tablaOrdenes.getSelectionModel().clearSelection();
    }
    /** Actualiza la etiqueta inferior de estado con el mensaje indicado. */
    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }
}