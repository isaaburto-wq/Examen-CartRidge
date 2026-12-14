package com.example.examencartridge.controller;

import com.dlsc.formsfx.model.structure.*;
import com.dlsc.formsfx.model.validators.*;
import com.dlsc.formsfx.view.renderer.FormRenderer;
import com.example.examencartridge.model.*;
import com.example.examencartridge.repository.CartridgeRepository;
import javafx.beans.property.*;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import org.controlsfx.control.*;

import java.time.LocalDate;
import java.util.List;

public class CartridgeController {

    // Controles FXML
    @FXML private ComboBox<String> comboBoxTipo, comboBoxFiltroTipo;
    @FXML private VBox contenedorFormComun, contenedorFormEspecifico, contenedorBottom;
    @FXML private HBox contenedorRating, contenedorFiltroPlataforma, contenedorFiltroEstado;
    @FXML private Label labelMensaje, labelDetalleLicencia, labelCupoColeccion, labelValorTotalColeccion;
    @FXML private TextField textFieldBuscarCodigo, textFieldNombreColeccion, textFieldDescColeccion;
    @FXML private ComboBox<Coleccion> comboBoxColecciones;
    @FXML private ComboBox<Videojuego> comboBoxJuegoParaColeccion;

    @FXML private TableView<Videojuego> tableViewVideojuegos, tableViewColeccionJuegos;
    @FXML private TableColumn<Videojuego, String> colCodigo, colTitulo, colTipo, colPlataforma, colDesarrollador,
            colFecha, colTiempo, colValoracion, colEstado, colDetallePropio, colValorEstimado,
            colColCodigo, colColTitulo, colColPlataforma, colColEstado, colColValor;

    // Controles ControlsFX
    private Rating ratingValoracion;
    private CheckComboBox<String> checkFiltroPlataforma, checkFiltroEstado;
    private StatusBar statusBar;

    // Propiedades FormsFX (Comunes + Específicas)
    private final StringProperty codigoProp = new SimpleStringProperty(""), tituloProp = new SimpleStringProperty(""), desarrolladorProp = new SimpleStringProperty("");
    private final ObjectProperty<LocalDate> fechaProp = new SimpleObjectProperty<>(LocalDate.now());
    private final ObjectProperty<String> plataformaProp = new SimpleObjectProperty<>("Steam"), estadoProp = new SimpleObjectProperty<>("Pendiente");
    private final IntegerProperty tiempoJuegoProp = new SimpleIntegerProperty(0), mesesActivosProp = new SimpleIntegerProperty(1), pasesExpansionesProp = new SimpleIntegerProperty(0), anioOriginalProp = new SimpleIntegerProperty(1995);
    private final DoubleProperty tamanoDiscoProp = new SimpleDoubleProperty(10.0);
    private final ObjectProperty<String> edicionProp = new SimpleObjectProperty<>("Estándar"), servicioProp = new SimpleObjectProperty<>("Game Pass"), modoPrincipalProp = new SimpleObjectProperty<>("Competitivo"), sistemaOriginalProp = new SimpleObjectProperty<>("SNES");

    private Form formComun, formEspecifico;
    private final ObservableList<Videojuego> catalogo = FXCollections.observableArrayList();
    private final ObservableList<Coleccion> colecciones = FXCollections.observableArrayList();
    private final CartridgeRepository repo = new CartridgeRepository();

    /**
     * Se ejecuta automáticamente al abrir la ventana. Arma los controles de ControlsFX
     * (Rating, CheckComboBox, StatusBar), construye el formulario FormsFX, enlaza las tablas
     * y carga los registros desde MySQL.
     */
    @FXML
    public void initialize() {
        // 1. ControlsFX
        ratingValoracion = new Rating(5);
        ratingValoracion.setRating(0);
        contenedorRating.getChildren().add(ratingValoracion);

        checkFiltroPlataforma = new CheckComboBox<>(FXCollections.observableArrayList("Steam", "Epic Games", "GOG", "Xbox PC", "Battle.net"));
        checkFiltroEstado = new CheckComboBox<>(FXCollections.observableArrayList("Pendiente", "Jugando", "Completado", "Abandonado"));
        checkFiltroPlataforma.setPrefWidth(140);
        checkFiltroEstado.setPrefWidth(140);
        checkFiltroPlataforma.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) c -> actualizarTabla());
        checkFiltroEstado.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) c -> actualizarTabla());
        contenedorFiltroPlataforma.getChildren().add(checkFiltroPlataforma);
        contenedorFiltroEstado.getChildren().add(checkFiltroEstado);
        comboBoxFiltroTipo.getItems().addAll("Todos", "Comprado", "Suscripción", "Free-to-Play", "Retro");
        comboBoxFiltroTipo.setValue("Todos");
        comboBoxFiltroTipo.setOnAction(e -> actualizarTabla());

        statusBar = new StatusBar();
        contenedorBottom.getChildren().add(statusBar);

        // 2. FormsFX
        comboBoxTipo.getItems().addAll("Comprado", "Suscripción", "Free-to-Play", "Retro");
        formComun = Form.of(Group.of(
                Field.ofStringType(codigoProp).label("Código").required("Obligatorio").validate(RegexValidator.forPattern("^[A-Za-z0-9]{3,20}$", "3-20 alfanumérico")),
                Field.ofStringType(tituloProp).label("Título").required("Obligatorio").validate(StringLengthValidator.between(2, 80, "2-80 caracteres")),
                Field.ofDate(fechaProp).label("Lanzamiento").required("Obligatorio"),
                Field.ofStringType(desarrolladorProp).label("Desarrollador").required("Obligatorio").validate(StringLengthValidator.between(2, 60, "2-60 caracteres")),
                Field.ofSingleSelectionType(new SimpleListProperty<>(FXCollections.observableArrayList("Steam", "Epic Games", "GOG", "Xbox PC", "Battle.net")), plataformaProp).label("Plataforma"),
                Field.ofIntegerType(tiempoJuegoProp).label("Tiempo (min)").validate(IntegerRangeValidator.between(0, 10000, "0 a 10.000")),
                Field.ofSingleSelectionType(new SimpleListProperty<>(FXCollections.observableArrayList("Pendiente", "Jugando", "Completado", "Abandonado")), estadoProp).label("Estado")
        ));
        contenedorFormComun.getChildren().add(new FormRenderer(formComun));
        comboBoxTipo.setOnAction(e -> cambiarFormEspecifico(comboBoxTipo.getValue()));
        comboBoxTipo.setValue("Comprado");
        cambiarFormEspecifico("Comprado");

        // 3. Tablas y carga desde MySQL
        configurarTablas();
        try {
            catalogo.setAll(repo.obtenerVideojuegos());
            colecciones.setAll(repo.obtenerColecciones());
            if (!colecciones.isEmpty()) comboBoxColecciones.getSelectionModel().selectFirst();
            actualizarTablaColeccion();
        } catch (Exception e) {
            labelMensaje.setText("Error BD al iniciar: " + e.getMessage());
            System.err.println("Error BD al iniciar: " + e.getMessage());
        }
        actualizarTabla();
        actualizarStatusBar();
    }

    /**
     * Borra y vuelve a dibujar la parte inferior del formulario según el tipo elegido.
     * Tiene 4 variaciones (Comprado, Suscripción, Free-to-Play y Retro), cargando los
     * campos y rangos propios de cada clase hija (C1).
     */
    private void cambiarFormEspecifico(String tipo) {
        contenedorFormEspecifico.getChildren().clear();
        if (tipo == null) return;

        formEspecifico = switch (tipo) {
            case "Comprado" -> Form.of(Group.of(
                    Field.ofDoubleType(tamanoDiscoProp).label("Tamaño (GB)").validate(DoubleRangeValidator.between(0.1, 500.0, "0.1 a 500 GB")),
                    Field.ofSingleSelectionType(new SimpleListProperty<>(FXCollections.observableArrayList("Estándar", "Deluxe")), edicionProp).label("Edición")));
            case "Suscripción" -> Form.of(Group.of(
                    Field.ofSingleSelectionType(new SimpleListProperty<>(FXCollections.observableArrayList("Game Pass", "EA Play", "Ubisoft+")), servicioProp).label("Servicio"),
                    Field.ofIntegerType(mesesActivosProp).label("Meses activos").validate(IntegerRangeValidator.between(1, 36, "1 a 36 meses"))));
            case "Free-to-Play" -> Form.of(Group.of(
                    Field.ofSingleSelectionType(new SimpleListProperty<>(FXCollections.observableArrayList("Competitivo", "Cooperativo", "Aventura")), modoPrincipalProp).label("Modo"),
                    Field.ofIntegerType(pasesExpansionesProp).label("Pases / DLC").validate(IntegerRangeValidator.between(0, 20, "0 a 20"))));
            default -> Form.of(Group.of(
                    Field.ofSingleSelectionType(new SimpleListProperty<>(FXCollections.observableArrayList("NES", "SNES", "N64", "PS1", "GBA")), sistemaOriginalProp).label("Sistema"),
                    Field.ofIntegerType(anioOriginalProp).label("Año original").validate(IntegerRangeValidator.between(1975, 2005, "1975 a 2005"))));
        };
        contenedorFormEspecifico.getChildren().add(new FormRenderer(formEspecifico));
    }

    /**
     * Conecta cada columna de las tablas con los atributos de Videojuego y ejecuta los
     * métodos polimórficos calcularValorEstimado() y obtenerDetalleLicencia() (C2 y C3)
     * al seleccionar una fila.
     */
    private void configurarTablas() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colPlataforma.setCellValueFactory(new PropertyValueFactory<>("plataforma"));
        colDesarrollador.setCellValueFactory(new PropertyValueFactory<>("desarrollador"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaLanzamiento"));
        colTiempo.setCellValueFactory(new PropertyValueFactory<>("tiempoJuego"));
        colValoracion.setCellValueFactory(new PropertyValueFactory<>("valoracion"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(tipoDe(c.getValue())));
        colValorEstimado.setCellValueFactory(c -> new SimpleStringProperty(String.format("US$ %.2f", c.getValue().calcularValorEstimado())));
        colDetallePropio.setCellValueFactory(c -> {
            Videojuego v = c.getValue();
            if (v instanceof JuegoComprado) {
                JuegoComprado jc = (JuegoComprado) v;
                return new SimpleStringProperty(jc.getEdicion() + " (" + jc.getTamanoDisco() + " GB)");
            }
            if (v instanceof JuegoSuscripcion) {
                JuegoSuscripcion js = (JuegoSuscripcion) v;
                return new SimpleStringProperty(js.getServicio() + " (" + js.getMesesActivos() + " m)");
            }
            if (v instanceof JuegoFreeToPlay) {
                JuegoFreeToPlay jf = (JuegoFreeToPlay) v;
                return new SimpleStringProperty(jf.getModoPrincipal() + " (" + jf.getCantidadPasesExpansiones() + " pases)");
            }
            JuegoRetro jr = (JuegoRetro) v;
            return new SimpleStringProperty(jr.getSistemaOriginal() + " (" + jr.getAnioLanzamientoOriginal() + ")");
        });

        tableViewVideojuegos.getSelectionModel().selectedItemProperty().addListener((obs, oldV, v) -> {
            if (v != null) {
                labelDetalleLicencia.setText(v.obtenerDetalleLicencia());
                cargarEnFormulario(v);
            }
        });

        colColCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colColTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colColPlataforma.setCellValueFactory(new PropertyValueFactory<>("plataforma"));
        colColEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colColValor.setCellValueFactory(c -> new SimpleStringProperty(String.format("US$ %.2f", c.getValue().calcularValorEstimado())));

        comboBoxColecciones.setItems(colecciones);
        comboBoxJuegoParaColeccion.setItems(catalogo);
        comboBoxColecciones.setOnAction(e -> actualizarTablaColeccion());
    }

    // ==================== CRUD VIDEOJUEGOS UNIFICADO ====================

    // Eventos de los botones Registrar y Modificar; ambos llaman a guardarVideojuego(boolean esNuevo)
    @FXML protected void registrarVideojuego() { guardarVideojuego(true); }
    @FXML protected void modificarVideojuego() { guardarVideojuego(false); }

    /**
     * Valida los formularios FormsFX, verifica el cupo R3 y persiste en MySQL.
     * Tiene 2 variaciones: si esNuevo es true, valida que el código no exista (C5) e inserta;
     * si es false, actualiza el registro tanto en la base de datos como en las colecciones.
     */
    private void guardarVideojuego(boolean esNuevo) {
        if (!formComun.isValid() || formEspecifico == null || !formEspecifico.isValid()) {
            labelMensaje.setText("Corrija los campos en rojo antes de guardar.");
            return;
        }
        formComun.persist();
        formEspecifico.persist();

        String codigo = codigoProp.get().trim().toUpperCase();
        int idx = buscarIndicePorCodigo(codigo);

        if (esNuevo && idx != -1) { notificar("Código duplicado", "Ya existe " + codigo, true); return; }
        if (!esNuevo && idx == -1) { notificar("No encontrado", "No existe " + codigo, true); return; }
        if (!hayCupoR3(comboBoxTipo.getValue(), estadoProp.get(), codigo)) return;

        Videojuego juego = instanciarJuego(codigo);
        try {
            if (esNuevo) {
                repo.agregarVideojuego(juego);
                catalogo.add(juego);
                limpiarFormulario();
            } else {
                repo.modificarVideojuego(juego);
                catalogo.set(idx, juego);
                for (Coleccion col : colecciones) {
                    for (int i = 0; i < col.getVideojuegos().size(); i++) {
                        if (col.getVideojuegos().get(i).getCodigo().equals(codigo)) col.getVideojuegos().set(i, juego);
                    }
                }
            }
            actualizarTabla();
            actualizarTablaColeccion();
            actualizarStatusBar();
            notificar(esNuevo ? "Registrado" : "Modificado", juego.getTitulo() + " guardado en BD.", false);
        } catch (Exception e) {
            notificar("Error BD", e.getMessage(), true);
        }
    }

    // Elimina el juego seleccionado en MySQL, del catálogo general y de todas las colecciones
    @FXML
    protected void eliminarVideojuego() {
        Videojuego sel = tableViewVideojuegos.getSelectionModel().getSelectedItem();
        if (sel == null) { labelMensaje.setText("Seleccione un juego para eliminar."); return; }
        try {
            repo.eliminarVideojuego(sel.getCodigo());
            catalogo.remove(sel);
            for (Coleccion c : colecciones) c.eliminarVideojuego(sel.getCodigo());
            actualizarTabla();
            actualizarTablaColeccion();
            actualizarStatusBar();
            limpiarFormulario();
            notificar("Eliminado", "Se eliminó " + sel.getTitulo(), false);
        } catch (Exception e) {
            notificar("Error BD", e.getMessage(), true);
        }
    }

    // Filtra la tabla combinando la búsqueda (RF3) con el tipo seleccionado (I3)
    @FXML
    protected void buscarVideojuego() {
        actualizarTabla();
        if (tableViewVideojuegos.getItems().isEmpty()) {
            notificar("Sin resultados", "No hay juegos que coincidan con la búsqueda y el tipo seleccionado.", true);
        }
    }

    // Restablece el buscador, el selector de tipo a "Todos" y los filtros de plataforma y estado
    @FXML
    protected void listarTodos() {
        textFieldBuscarCodigo.clear();
        comboBoxFiltroTipo.setValue("Todos");
        checkFiltroPlataforma.getCheckModel().clearChecks();
        checkFiltroEstado.getCheckModel().clearChecks();
        actualizarTabla();
    }

    // Restablece el formulario, las estrellas y los filtros de la vista principal
    @FXML
    protected void limpiarFormulario() {
        codigoProp.set("");
        tituloProp.set("");
        fechaProp.set(LocalDate.now());
        desarrolladorProp.set("");
        plataformaProp.set("Steam");
        tiempoJuegoProp.set(0);
        estadoProp.set("Pendiente");
        formComun.reset();

        tamanoDiscoProp.set(10.0);
        edicionProp.set("Estándar");
        servicioProp.set("Game Pass");
        mesesActivosProp.set(1);
        modoPrincipalProp.set("Competitivo");
        pasesExpansionesProp.set(0);
        sistemaOriginalProp.set("SNES");
        anioOriginalProp.set(1995);
        if (formEspecifico != null) formEspecifico.reset();

        ratingValoracion.setRating(0);
        textFieldBuscarCodigo.clear();
        comboBoxFiltroTipo.setValue("Todos");
        checkFiltroPlataforma.getCheckModel().clearChecks();
        checkFiltroEstado.getCheckModel().clearChecks();
        labelMensaje.setText("");
        labelDetalleLicencia.setText("Seleccione un videojuego para ver su licencia.");
        tableViewVideojuegos.getSelectionModel().clearSelection();
        actualizarTabla();
    }

    // Muestra en la tabla solo los juegos que cumplen simultáneamente búsqueda (RF3), tipo (I3), plataforma y estado
    private void actualizarTabla() {
        String tipoSel = comboBoxFiltroTipo.getValue();
        String busqueda = textFieldBuscarCodigo.getText() == null ? "" : textFieldBuscarCodigo.getText().trim().toLowerCase();
        List<String> plats = checkFiltroPlataforma.getCheckModel().getCheckedItems();
        List<String> ests = checkFiltroEstado.getCheckModel().getCheckedItems();

        ObservableList<Videojuego> filtrados = FXCollections.observableArrayList();
        for (Videojuego v : catalogo) {
            boolean coincideTipo = (tipoSel == null || "Todos".equals(tipoSel) || obtenerTipo(v).equalsIgnoreCase(tipoSel));
            boolean coincideBusqueda = busqueda.isEmpty()
                    || v.getCodigo().toLowerCase().contains(busqueda)
                    || v.getTitulo().toLowerCase().contains(busqueda);
            boolean coincidePlat = plats.isEmpty() || plats.contains(v.getPlataforma());
            boolean coincideEst = ests.isEmpty() || ests.contains(v.getEstado());

            if (coincideTipo && coincideBusqueda && coincidePlat && coincideEst) {
                filtrados.add(v);
            }
        }
        tableViewVideojuegos.setItems(filtrados);
    }
    private String obtenerTipo(Videojuego v) {
        if (v instanceof JuegoComprado) return "Comprado";
        if (v instanceof JuegoSuscripcion) return "Suscripción";
        if (v instanceof JuegoFreeToPlay) return "Free-to-Play";
        if (v instanceof JuegoRetro) return "Retro";
        return "";
    }
    // Crea una nueva colección en MySQL y la selecciona automáticamente en el desplegable
    @FXML
    protected void crearColeccion() {
        String nombre = textFieldNombreColeccion.getText().trim();
        if (nombre.isEmpty()) { notificar("Dato requerido", "Ingrese nombre de colección.", true); return; }
        try {
            Coleccion c = new Coleccion(0, nombre, textFieldDescColeccion.getText().trim());
            int idGenerado = repo.agregarColeccion(c);
            c.setId(idGenerado);
            colecciones.add(c);
            comboBoxColecciones.getSelectionModel().select(c);
            textFieldNombreColeccion.clear();
            textFieldDescColeccion.clear();
            actualizarTablaColeccion();
            notificar("Colección creada", "Colección '" + nombre + "' guardada en BD.", false);
        } catch (Exception e) {
            notificar("Error BD", e.getMessage(), true);
        }
    }

    // Añade un juego a la colección activa aplicando la regla R2 (máx. 10 juegos, sin repetir) y guarda en MySQL
    @FXML
    protected void agregarJuegoAColeccion() {
        Coleccion col = comboBoxColecciones.getValue();
        Videojuego j = comboBoxJuegoParaColeccion.getValue();
        if (col == null || j == null) { notificar("Faltan datos", "Seleccione colección y juego.", true); return; }
        if (!col.agregarVideojuego(j)) { notificar("No agregado (R2)", "Colección llena (máx. 10) o juego repetido.", true); return; }
        try {
            repo.agregarJuegoAColeccion(col.getId(), j.getCodigo());
            actualizarTablaColeccion();
            notificar("Agregado", j.getTitulo() + " añadido a " + col.getNombre(), false);
        } catch (Exception e) {
            col.eliminarVideojuego(j.getCodigo());
            notificar("Error BD", e.getMessage(), true);
        }
    }

    // Elimina el juego seleccionado dentro de la colección activa tanto en MySQL como en memoria
    @FXML
    protected void quitarJuegoDeColeccion() {
        Coleccion col = comboBoxColecciones.getValue();
        Videojuego j = tableViewColeccionJuegos.getSelectionModel().getSelectedItem();
        if (col != null && j != null) {
            try {
                repo.quitarJuegoDeColeccion(col.getId(), j.getCodigo());
                col.eliminarVideojuego(j.getCodigo());
                actualizarTablaColeccion();
            } catch (Exception e) {
                notificar("Error BD", e.getMessage(), true);
            }
        }
    }

    // ================== AUXILIARES ==================
    /**
     * Verifica la capacidad máxima activa (R3). Tiene 2 variaciones: si el estado es "Abandonado",
     * retorna true sin contar cupo; si está activo, aplica tope de 20 para Comprado/Retro
     * y 15 para Suscripción/Free-to-Play.
     */

    private boolean hayCupoR3(String tipo, String estado, String codigoIgnorar) {
        if ("Abandonado".equalsIgnoreCase(estado)) return true;
        int max = switch (tipo) { case "Comprado", "Retro" -> 20; default -> 15; };
        int activos = 0;
        for (Videojuego v : catalogo) {
            if (!v.getCodigo().equalsIgnoreCase(codigoIgnorar) && !"Abandonado".equalsIgnoreCase(v.getEstado()) && tipoDe(v).equals(tipo)) activos++;
        }
        if (activos >= max) { notificar("Límite R3", "Máximo " + max + " juegos activos de tipo " + tipo, true); return false; }
        return true;
    }

    // Toma los datos del formulario y crea la instancia concreta (Comprado, Suscripción, F2P o Retro) según el ComboBox
    private Videojuego instanciarJuego(String cod) {
        String t = tituloProp.get().trim(), dev = desarrolladorProp.get().trim(), plat = plataformaProp.get(), est = estadoProp.get();
        LocalDate f = fechaProp.get();
        int min = tiempoJuegoProp.get(), pts = (int) ratingValoracion.getRating();

        return switch (comboBoxTipo.getValue()) {
            case "Comprado" -> new JuegoComprado(cod, t, f, dev, plat, min, pts, est, tamanoDiscoProp.get(), edicionProp.get());
            case "Suscripción" -> new JuegoSuscripcion(cod, t, f, dev, plat, min, pts, est, servicioProp.get(), mesesActivosProp.get());
            case "Free-to-Play" -> new JuegoFreeToPlay(cod, t, f, dev, plat, min, pts, est, modoPrincipalProp.get(), pasesExpansionesProp.get());
            default -> new JuegoRetro(cod, t, f, dev, plat, min, pts, est, sistemaOriginalProp.get(), anioOriginalProp.get());
        };
    }

    // Rellena los datos comunes al seleccionar una fila y detecta con instanceof cuál de las 4 subclases es
    private void cargarEnFormulario(Videojuego v) {
        codigoProp.set(v.getCodigo()); tituloProp.set(v.getTitulo()); fechaProp.set(v.getFechaLanzamiento());
        desarrolladorProp.set(v.getDesarrollador()); plataformaProp.set(v.getPlataforma());
        tiempoJuegoProp.set(v.getTiempoJuego()); ratingValoracion.setRating(v.getValoracion()); estadoProp.set(v.getEstado());

        String tipo = tipoDe(v);
        comboBoxTipo.setValue(tipo);
        cambiarFormEspecifico(tipo);
        if (v instanceof JuegoComprado) {
            JuegoComprado jc = (JuegoComprado) v;
            tamanoDiscoProp.set(jc.getTamanoDisco());
            edicionProp.set(jc.getEdicion());
        } else if (v instanceof JuegoSuscripcion) {
            JuegoSuscripcion js = (JuegoSuscripcion) v;
            servicioProp.set(js.getServicio());
            mesesActivosProp.set(js.getMesesActivos());
        } else if (v instanceof JuegoFreeToPlay) {
            JuegoFreeToPlay jf = (JuegoFreeToPlay) v;
            modoPrincipalProp.set(jf.getModoPrincipal());
            pasesExpansionesProp.set(jf.getCantidadPasesExpansiones());
        } else if (v instanceof JuegoRetro) {
            JuegoRetro jr = (JuegoRetro) v;
            sistemaOriginalProp.set(jr.getSistemaOriginal());
            anioOriginalProp.set(jr.getAnioLanzamientoOriginal());
        }
    }

    // Recalcula el cupo X / 10 y el valor en US$ de la colección seleccionada
    private void actualizarTablaColeccion() {
        Coleccion col = comboBoxColecciones.getValue();
        if (col == null) {
            tableViewColeccionJuegos.getItems().clear();
            labelCupoColeccion.setText("Juegos en colección: 0 / 10");
            labelValorTotalColeccion.setText("Valor total estimado: US$ 0.00");
            return;
        }
        tableViewColeccionJuegos.setItems(FXCollections.observableArrayList(col.getVideojuegos()));
        labelCupoColeccion.setText("Juegos en colección: " + col.getVideojuegos().size() + " / 10");
        labelValorTotalColeccion.setText(String.format("Valor total estimado: US$ %.2f", col.calcularValorTotalColeccion()));
    }

    // Recalcula y muestra en la barra inferior los cupos activos R3 y el total en dólares del catálogo
    private void actualizarStatusBar() {
        int c = 0, s = 0, f = 0, r = 0; double total = 0;
        for (Videojuego v : catalogo) {
            total += v.calcularValorEstimado();
            if (!"Abandonado".equalsIgnoreCase(v.getEstado())) {
                if (v instanceof JuegoComprado) c++; else if (v instanceof JuegoSuscripcion) s++;
                else if (v instanceof JuegoFreeToPlay) f++; else r++;
            }
        }
        statusBar.setText(String.format("Activos (R3) — Comprados: %d/20 | Suscripción: %d/15 | F2P: %d/15 | Retro: %d/20  ||  Total: US$ %.2f", c, s, f, r, total));
    }

    // Devuelve la posición en el catálogo de un juego según su código (o -1 si no existe)
    private int buscarIndicePorCodigo(String cod) {
        for (int i = 0; i < catalogo.size(); i++) if (catalogo.get(i).getCodigo().equalsIgnoreCase(cod)) return i;
        return -1;
    }

    // Devuelve el nombre de la subclase en texto ("Comprado", "Suscripción", "Free-to-Play" o "Retro")
    private String tipoDe(Videojuego v) {
        if (v instanceof JuegoComprado) return "Comprado";
        if (v instanceof JuegoSuscripcion) return "Suscripción";
        if (v instanceof JuegoFreeToPlay) return "Free-to-Play";
        return "Retro";
    }

    /**
     * Muestra una ventana emergente de ControlsFX en la esquina inferior derecha con 2 variaciones:
     * advertencia amarilla (showWarning) si alerta es true, o confirmación informativa (showInformation)
     * si alerta es false.
     */

    private void notificar(String titulo, String msg, boolean alerta) {
        labelMensaje.setText(alerta ? msg : "");
        if (labelMensaje.getScene() != null && labelMensaje.getScene().getWindow() != null) {
            Notifications n = Notifications.create().title(titulo).text(msg).position(Pos.BOTTOM_RIGHT);
            if (alerta) n.showWarning(); else n.showInformation();
        }
    }
}