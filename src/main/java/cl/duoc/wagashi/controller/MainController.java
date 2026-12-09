package cl.duoc.wagashi.controller;

import cl.duoc.wagashi.dao.*;
import cl.duoc.wagashi.model.*;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.util.Locale;

public class MainController {

    private final ProductoDAO dao = new ProductoDAOImpl();
    private final ObservableList<Producto> productos = FXCollections.observableArrayList();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtBuscar;
    @FXML private TableView<Producto> tabla;
    @FXML private TableColumn<Producto, String> colCodigo, colTipo, colNombre;
    @FXML private TableColumn<Producto, String> colPedido, colCliente, colEstado, colPrecioFinal;
    @FXML private Button btnRegistrar, btnEditar, btnEliminar;
    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        configurarColumnas();
        configurarBusqueda();
        cargarTabla();

        btnRegistrar.setOnAction(e -> onRegistrar());
        btnEditar.setOnAction(e -> onEditar());
        btnEliminar.setOnAction(e -> onEliminar());
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colPedido.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPedido().getCodigo()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPedido().getNombreCliente()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colPrecioFinal.setCellValueFactory(d -> new SimpleStringProperty(formatearPrecio(d.getValue().calcularPrecioFinal())));

        tabla.setPlaceholder(new Label("No hay productos para mostrar."));
    }

    private void configurarBusqueda() {
        FilteredList<Producto> filtrados = new FilteredList<>(productos, p -> true);

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> {
            String filtro = nuevo.trim().toLowerCase(LOCALE_CL);

            filtrados.setPredicate(p ->
                    p.getCodigo().toLowerCase(LOCALE_CL).contains(filtro)
                            || p.getPedido().getCodigo().toLowerCase(LOCALE_CL).contains(filtro)
                            || p.getPedido().getNombreCliente().toLowerCase(LOCALE_CL).contains(filtro));
        });

        SortedList<Producto> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);
    }

    private void cargarTabla() {
        try {
            productos.setAll(dao.obtenerTodos());
        } catch (PersistenciaException e) {
            productos.clear();
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private void onRegistrar() {
        abrirFormulario(null);
    }

    private void onEditar() {
        Producto seleccionado = seleccionarProducto("editar");

        if (seleccionado != null) {
            abrirFormulario(seleccionado);
        }
    }

    private void onEliminar() {
        Producto seleccionado = seleccionarProducto("eliminar");
        if (seleccionado == null) return;

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar producto");
        alerta.setHeaderText("Confirmar eliminación");
        alerta.setContentText("¿Desea eliminar el producto " + seleccionado.getCodigo() + "?");

        if (alerta.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        try {
            dao.eliminar(seleccionado.getCodigo());
            mostrarMensaje("Producto eliminado correctamente.", false);
            cargarTabla();
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private Producto seleccionarProducto(String accion) {
        Producto producto = tabla.getSelectionModel().getSelectedItem();

        if (producto == null) {
            mostrarMensaje("Seleccione un producto para " + accion + ".", true);
            return null;
        }

        if ("Entregado".equals(producto.getEstado())) {
            mostrarMensaje("No se puede " + accion + " un producto entregado.", true);
            return null;
        }

        return producto;
    }

    @SuppressWarnings("unchecked")
    private <T> T campo(FXMLLoader loader, String id) {
        return (T) loader.getNamespace().get(id);
    }

    private void abrirFormulario(Producto original) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/cl/duoc/wagashi/view/formulario-view.fxml"));

            Parent raiz = loader.load();

            Label lblTitulo = campo(loader, "lblTitulo");
            TextField txtCodigo = campo(loader, "txtCodigo");
            TextField txtNombre = campo(loader, "txtNombre");
            TextField txtPrecioBase = campo(loader, "txtPrecioBase");
            TextField txtCodigoPedido = campo(loader, "txtCodigoPedido");
            TextField txtCliente = campo(loader, "txtCliente");

            ComboBox<String> cbTipo = campo(loader, "cbTipo");
            ComboBox<String> cbEstado = campo(loader, "cbEstado");
            ComboBox<Pedido> cbPedido = campo(loader, "cbPedido");
            ComboBox<String> cbSabor = campo(loader, "cbSabor");
            ComboBox<String> cbCategoria = campo(loader, "cbCategoria");

            CheckBox chkNuevoPedido = campo(loader, "chkNuevoPedido");
            CheckBox chkChantilli = campo(loader, "chkChantilli");
            CheckBox chkFruta = campo(loader, "chkFruta");
            CheckBox chkCrema = campo(loader, "chkCrema");

            VBox panelPastel = campo(loader, "panelPastel");
            VBox panelWaffles = campo(loader, "panelWaffles");
            Label mensaje = campo(loader, "lblMensajeFormulario");
            Button btnGuardar = campo(loader, "btnGuardar");
            Button btnCancelar = campo(loader, "btnCancelar");

            cbTipo.getItems().addAll(Pastel.TIPO, Waffles.TIPO);
            cbSabor.getItems().addAll("Tres leches", "Chocolate", "Naranja",
                    "Milhojas", "Vainilla", "Frutilla");
            cbCategoria.getItems().addAll("Dulce", "Salada");

            cbEstado.getItems().add("Pendiente");
            cbEstado.setValue("Pendiente");
            cbEstado.setDisable(true);

            cbPedido.getItems().setAll(dao.obtenerPedidos());

            cbPedido.setConverter(new StringConverter<Pedido>() {
                @Override
                public String toString(Pedido p) {
                    return p == null ? "" : p.getCodigo() + " - " + p.getNombreCliente();
                }

                @Override
                public Pedido fromString(String texto) {
                    return null;
                }
            });

            cbTipo.valueProperty().addListener((obs, anterior, nuevo) -> {
                panelPastel.setDisable(!Pastel.TIPO.equals(nuevo));
                panelWaffles.setDisable(!Waffles.TIPO.equals(nuevo));
            });

            chkNuevoPedido.selectedProperty().addListener((obs, anterior, nuevo) -> {
                cbPedido.setDisable(nuevo);
                txtCodigoPedido.setDisable(!nuevo);
                txtCliente.setDisable(!nuevo);
            });

            if (original != null) {
                lblTitulo.setText("Editar producto");
                txtCodigo.setText(original.getCodigo());
                txtCodigo.setDisable(true);
                cbTipo.setValue(original.getTipo());
                cbTipo.setDisable(true);
                txtNombre.setText(original.getNombre());
                txtPrecioBase.setText(String.valueOf(original.getPrecioBase()));

                if ("Pendiente".equals(original.getEstado())) {
                    cbEstado.getItems().setAll("Pendiente", "En preparación");
                } else {
                    cbEstado.getItems().setAll("En preparación", "Entregado");
                }

                cbEstado.setValue(original.getEstado());
                cbEstado.setDisable(false);

                for (Pedido p : cbPedido.getItems()) {
                    if (p.getCodigo().equals(original.getPedido().getCodigo())) {
                        cbPedido.setValue(p);
                        break;
                    }
                }

                if (original instanceof Pastel pastel) {
                    cbSabor.setValue(pastel.getSabor());
                    chkChantilli.setSelected(pastel.isChantilli());
                    chkFruta.setSelected(pastel.isFruta());
                } else if (original instanceof Waffles waffles) {
                    cbCategoria.setValue(waffles.getCategoria());
                    chkCrema.setSelected(waffles.isCrema());
                }
            }

            Stage ventana = new Stage();
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle(original == null ? "Registrar producto" : "Editar producto");

            ScrollPane scroll = new ScrollPane(raiz);
            scroll.setFitToWidth(true);
            ventana.setScene(new Scene(scroll, 640, 700));

            btnCancelar.setOnAction(e -> ventana.close());

            btnGuardar.setOnAction(e -> {
                try {
                    String codigo = txtCodigo.getText().trim();
                    String nombre = txtNombre.getText().trim();
                    double precio = leerDecimal(txtPrecioBase.getText());

                    if (nombre.length() > 80) {
                        throw new IllegalArgumentException("El nombre admite hasta 80 caracteres.");
                    }

                    Pedido pedido = obtenerPedido(chkNuevoPedido.isSelected(),
                            cbPedido.getValue(), txtCodigoPedido.getText(), txtCliente.getText());

                    Producto producto;

                    if (Pastel.TIPO.equals(cbTipo.getValue())) {
                        producto = new Pastel(codigo, nombre, precio, pedido,
                                cbSabor.getValue(), chkChantilli.isSelected(), chkFruta.isSelected());
                    } else if (Waffles.TIPO.equals(cbTipo.getValue())) {
                        producto = new Waffles(codigo, nombre, precio, pedido,
                                cbCategoria.getValue(), chkCrema.isSelected());
                    } else {
                        throw new IllegalArgumentException("Debe seleccionar un tipo de producto.");
                    }

                    producto.setEstado(cbEstado.getValue());
                    validarReglas(producto, original);

                    if (chkNuevoPedido.isSelected()) {
                        dao.guardarConPedido(producto, original != null);
                    } else if (original == null) {
                        dao.insertar(producto);
                    } else {
                        dao.actualizar(producto);
                    }

                    mostrarMensaje(original == null
                            ? "Producto registrado correctamente."
                            : "Producto actualizado correctamente.", false);

                    cargarTabla();
                    ventana.close();

                } catch (IllegalArgumentException | PersistenciaException ex) {
                    mensaje.setText(ex.getMessage());
                    mensaje.setStyle("-fx-text-fill: #B94A48;");
                }
            });

            ventana.showAndWait();

        } catch (IOException | PersistenciaException e) {
            mostrarMensaje("No fue posible abrir el formulario: " + e.getMessage(), true);
        }
    }

    private Pedido obtenerPedido(boolean nuevo, Pedido seleccionado,
                                 String codigo, String cliente) throws PersistenciaException {

        if (!nuevo) {
            if (seleccionado == null) {
                throw new IllegalArgumentException("Debe seleccionar un pedido.");
            }
            return seleccionado;
        }

        Pedido pedido = new Pedido(codigo, cliente);

        if (pedido.getCodigo().length() > 20 || pedido.getNombreCliente().length() > 80) {
            throw new IllegalArgumentException("Código o nombre del cliente demasiado largo.");
        }

        for (Pedido existente : dao.obtenerPedidos()) {
            if (existente.getCodigo().equalsIgnoreCase(pedido.getCodigo())) {
                throw new IllegalArgumentException("El código del pedido ya existe.");
            }
        }

        return pedido;
    }

    private void validarReglas(Producto nuevo, Producto original) throws PersistenciaException {
        int cantidadPedido = 0;
        int cantidadTipo = 0;

        for (Producto p : dao.obtenerTodos()) {
            if (original != null && p.getCodigo().equals(original.getCodigo())) continue;

            if (p.getCodigo().equalsIgnoreCase(nuevo.getCodigo())) {
                throw new IllegalArgumentException("El código del producto ya existe.");
            }

            if (p.getPedido().getCodigo().equalsIgnoreCase(nuevo.getPedido().getCodigo())) {
                cantidadPedido++;
            }

            if (p.getTipo().equals(nuevo.getTipo()) && !"Entregado".equals(p.getEstado())) {
                cantidadTipo++;
            }
        }

        if (cantidadPedido >= 5) {
            throw new IllegalArgumentException("Un pedido admite un máximo de 5 productos.");
        }

        if (cantidadTipo >= 10 && !"Entregado".equals(nuevo.getEstado())) {
            throw new IllegalArgumentException("Se alcanzó el máximo de 10 productos activos de este tipo.");
        }
    }

    private double leerDecimal(String texto) {
        double precio;

        try {
            precio = Double.parseDouble(texto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ingrese un precio base válido.");
        }

        if (!Double.isFinite(precio) || precio <= 0 || precio > 99999999.99) {
            throw new IllegalArgumentException("El precio base está fuera del rango permitido.");
        }

        return precio;
    }

    private String formatearPrecio(double precio) {
        return String.format(LOCALE_CL, "$%,.0f", precio);
    }

    private void mostrarMensaje(String mensaje, boolean error) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle(error ? "-fx-text-fill: #B94A48;" : "-fx-text-fill: #388E3C;");
    }
}
