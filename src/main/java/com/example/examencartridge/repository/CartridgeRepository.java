package com.example.examencartridge.repository;

import com.example.examencartridge.model.*;
import com.example.examencartridge.utils.Conexion;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class CartridgeRepository {

    private Connection coneLocal;

    public CartridgeRepository() {
    }

    // ==================== CRUD VIDEOJUEGOS ====================

    public boolean agregarVideojuego(Videojuego v) throws SQLException {
        try {
            coneLocal = new Conexion().getCone();
            String sql = "INSERT INTO videojuego VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, v.getCodigo());
            ps.setString(2, v.getTitulo());
            ps.setDate(3, Date.valueOf(v.getFechaLanzamiento()));
            ps.setString(4, v.getDesarrollador());
            ps.setString(5, v.getPlataforma());
            ps.setInt(6, v.getTiempoJuego());
            ps.setInt(7, v.getValoracion());
            ps.setString(8, v.getEstado());
            setearDatosSubclase(ps, v, 9);
            return ps.executeUpdate() == 1;
        } finally {
            if (coneLocal != null) coneLocal.close();
        }
    }

    public boolean modificarVideojuego(Videojuego v) throws SQLException {
        try {
            coneLocal = new Conexion().getCone();
            String sql = """
                    UPDATE videojuego SET titulo=?, fecha_lanzamiento=?, desarrollador=?, plataforma=?,
                    tiempo_juego=?, valoracion=?, estado=?, tipo=?, tamano_disco=?, edicion=?,
                    servicio=?, meses_activos=?, modo_principal=?, cantidad_pases_expansiones=?,
                    sistema_original=?, anio_lanzamiento_original=? WHERE codigo=?
                    """;
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, v.getTitulo());
            ps.setDate(2, Date.valueOf(v.getFechaLanzamiento()));
            ps.setString(3, v.getDesarrollador());
            ps.setString(4, v.getPlataforma());
            ps.setInt(5, v.getTiempoJuego());
            ps.setInt(6, v.getValoracion());
            ps.setString(7, v.getEstado());
            setearDatosSubclase(ps, v, 8);
            ps.setString(17, v.getCodigo());
            return ps.executeUpdate() == 1;
        } finally {
            if (coneLocal != null) coneLocal.close();
        }
    }

    public boolean eliminarVideojuego(String codigo) throws SQLException {
        try {
            coneLocal = new Conexion().getCone();
            PreparedStatement ps = coneLocal.prepareStatement("DELETE FROM videojuego WHERE codigo=?");
            ps.setString(1, codigo);
            return ps.executeUpdate() == 1;
        } finally {
            if (coneLocal != null) coneLocal.close();
        }
    }

    public ArrayList<Videojuego> obtenerVideojuegos() throws SQLException {
        ArrayList<Videojuego> lista = new ArrayList<>();
        try {
            coneLocal = new Conexion().getCone();
            ResultSet rs = coneLocal.prepareStatement("SELECT * FROM videojuego").executeQuery();
            while (rs.next()) {
                lista.add(mapearVideojuego(rs));
            }
        } finally {
            if (coneLocal != null) coneLocal.close();
        }
        return lista;
    }

    // ==================== CRUD COLECCIONES (C4 y R2) ====================

    public int agregarColeccion(Coleccion c) throws SQLException {
        try {
            coneLocal = new Conexion().getCone();
            String sql = "INSERT INTO coleccion (nombre, descripcion) VALUES (?, ?)";
            PreparedStatement ps = coneLocal.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDescripcion());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : -1;
        } finally {
            if (coneLocal != null) coneLocal.close();
        }
    }

    public ArrayList<Coleccion> obtenerColecciones() throws SQLException {
        ArrayList<Coleccion> colecciones = new ArrayList<>();
        try {
            coneLocal = new Conexion().getCone();
            ResultSet rs = coneLocal.prepareStatement("SELECT * FROM coleccion").executeQuery();
            while (rs.next()) {
                Coleccion col = new Coleccion(rs.getInt("id_coleccion"), rs.getString("nombre"), rs.getString("descripcion"));
                // Cargar los juegos asociados a esta colección
                PreparedStatement psJuegos = coneLocal.prepareStatement(
                        "SELECT v.* FROM videojuego v INNER JOIN coleccion_videojuego cv ON v.codigo = cv.codigo_videojuego WHERE cv.id_coleccion=?");
                psJuegos.setInt(1, col.getId());
                ResultSet rsJuegos = psJuegos.executeQuery();
                while (rsJuegos.next()) {
                    col.agregarVideojuego(mapearVideojuego(rsJuegos));
                }
                colecciones.add(col);
            }
        } finally {
            if (coneLocal != null) coneLocal.close();
        }
        return colecciones;
    }

    public boolean agregarJuegoAColeccion(int idColeccion, String codigoJuego) throws SQLException {
        try {
            coneLocal = new Conexion().getCone();
            PreparedStatement ps = coneLocal.prepareStatement("INSERT INTO coleccion_videojuego VALUES (?, ?)");
            ps.setInt(1, idColeccion);
            ps.setString(2, codigoJuego);
            return ps.executeUpdate() == 1;
        } finally {
            if (coneLocal != null) coneLocal.close();
        }
    }

    public boolean quitarJuegoDeColeccion(int idColeccion, String codigoJuego) throws SQLException {
        try {
            coneLocal = new Conexion().getCone();
            PreparedStatement ps = coneLocal.prepareStatement(
                    "DELETE FROM coleccion_videojuego WHERE id_coleccion=? AND codigo_videojuego=?");
            ps.setInt(1, idColeccion);
            ps.setString(2, codigoJuego);
            return ps.executeUpdate() == 1;
        } finally {
            if (coneLocal != null) coneLocal.close();
        }
    }

    // ==================== AUXILIARES DE MAPEO ====================

    // Rellena las 9 columnas específicas de cada subclase dejando las demás en NULL
    private void setearDatosSubclase(PreparedStatement ps, Videojuego v, int idx) throws SQLException {
        for (int i = 1; i <= 8; i++) ps.setObject(idx + i, null);

        if (v instanceof JuegoComprado) {
            JuegoComprado jc = (JuegoComprado) v;
            ps.setString(idx, "Comprado");
            ps.setDouble(idx + 1, jc.getTamanoDisco());
            ps.setString(idx + 2, jc.getEdicion());
        } else if (v instanceof JuegoSuscripcion) {
            JuegoSuscripcion js = (JuegoSuscripcion) v;
            ps.setString(idx, "Suscripción");
            ps.setString(idx + 3, js.getServicio());
            ps.setInt(idx + 4, js.getMesesActivos());
        } else if (v instanceof JuegoFreeToPlay) {
            JuegoFreeToPlay jf = (JuegoFreeToPlay) v;
            ps.setString(idx, "Free-to-Play");
            ps.setString(idx + 5, jf.getModoPrincipal());
            ps.setInt(idx + 6, jf.getCantidadPasesExpansiones());
        } else if (v instanceof JuegoRetro) {
            JuegoRetro jr = (JuegoRetro) v;
            ps.setString(idx, "Retro");
            ps.setString(idx + 7, jr.getSistemaOriginal());
            ps.setInt(idx + 8, jr.getAnioLanzamientoOriginal());
        }
    }

    // Convierte una fila de MySQL en la instancia concreta de Videojuego
    private Videojuego mapearVideojuego(ResultSet rs) throws SQLException {
        String cod = rs.getString("codigo");
        String tit = rs.getString("titulo");
        LocalDate fecha = rs.getDate("fecha_lanzamiento").toLocalDate();
        String dev = rs.getString("desarrollador");
        String plat = rs.getString("plataforma");
        int min = rs.getInt("tiempo_juego");
        int pts = rs.getInt("valoracion");
        String est = rs.getString("estado");
        String tipo = rs.getString("tipo");

        return switch (tipo) {
            case "Comprado" -> new JuegoComprado(cod, tit, fecha, dev, plat, min, pts, est,
                    rs.getDouble("tamano_disco"), rs.getString("edicion"));
            case "Suscripción" -> new JuegoSuscripcion(cod, tit, fecha, dev, plat, min, pts, est,
                    rs.getString("servicio"), rs.getInt("meses_activos"));
            case "Free-to-Play" -> new JuegoFreeToPlay(cod, tit, fecha, dev, plat, min, pts, est,
                    rs.getString("modo_principal"), rs.getInt("cantidad_pases_expansiones"));
            default -> new JuegoRetro(cod, tit, fecha, dev, plat, min, pts, est,
                    rs.getString("sistema_original"), rs.getInt("anio_lanzamiento_original"));
        };
    }
}