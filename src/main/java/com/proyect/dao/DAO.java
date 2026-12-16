package com.proyect.dao;

import com.proyect.config.Conexion;
import com.proyect.modules.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DAO {

    // SELECT CLIENTES
    public List<Cliente> obtenerDataCliente(){
        List<Cliente> lista = new ArrayList<>();
        final String sql = """
                SELECT * FROM cliente;
                """;
        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("run"),
                        rs.getString("nombres_cliente"),
                        rs.getString("apellidos_cliente"),
                        rs.getString("correo_cliente"),
                        rs.getString("telefono_cliente")
                        ));
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // INSERT CLIENTES
    public void insertCliente(Cliente cliente){
        final String sql = """
                    INSERT INTO cliente (run, nombres_cliente,apellidos_cliente, correo_cliente, telefono_cliente)
                    VALUES(?, ?, ?, ?, ?);
                """;

        try(Connection conexion = Conexion.conectar();
            PreparedStatement ps = conexion.prepareStatement(sql);) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombres());
            ps.setString(3, cliente.getApellidos());
            ps.setString(4, cliente.getEmail());
            ps.setString(5, cliente.getTelefono());

            ps.executeUpdate();
            conexion.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    // SELECT SERVICIO PESO
    public List<Servicio> obtenerDataOrdenPeso() {
        List<Servicio> lista = new ArrayList<>();
        final String sql = """
            SELECT
                sp.*,
                s.fecha_servicio,
                s.valor_total,
                s.id_tp_servicio,
                s.id_estado,
                s.id_modalidad,
                c.run,
                c.nombres_cliente,
                c.apellidos_cliente,
                c.telefono_cliente,
                c.correo_cliente
            FROM `servicio_peso` sp
            INNER JOIN `servicio` s ON sp.id_servicio = s.id_servicio
            INNER JOIN `cliente` c ON s.run_cliente = c.run
            """;

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new SPeso(
                        rs.getString("id_servicio"),
                        rs.getDate("fecha_servicio").toLocalDate(),
                        ETipoServicio.values()[rs.getInt("id_tp_servicio") - 1],
                        EModalidad.values()[rs.getInt("id_modalidad") - 1],
                        EEstado.values()[rs.getInt("id_estado") - 1],
                        crearCliente(rs),
                        rs.getDouble("peso_kg")));
            }
            return lista;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    // SELECT SERVICIO SECO
    public List<Servicio> obtenerDataOrdenSeco() {
        List<Servicio> lista = new ArrayList<>();
        final String sql = """
            SELECT
                ss.*,
                s.fecha_servicio,
                s.valor_total,
                s.id_tp_servicio,
                s.id_estado,
                s.id_modalidad,
                c.run,
                c.nombres_cliente,
                c.apellidos_cliente,
                c.telefono_cliente,
                c.correo_cliente
            FROM `servicio_seco` ss
            INNER JOIN `servicio` s ON ss.id_servicio = s.id_servicio
            INNER JOIN `cliente` c ON s.run_cliente = c.run
            """;

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new SSeco(
                        rs.getString("id_servicio"),
                        rs.getDate("fecha_servicio").toLocalDate(),
                        ETipoServicio.values()[rs.getInt("id_tp_servicio") - 1],
                        EModalidad.values()[rs.getInt("id_modalidad") - 1],
                        EEstado.values()[rs.getInt("id_estado") - 1],
                        crearCliente(rs),
                        rs.getInt("cantidad"),
                        rs.getInt("valor_categoria")));
            }
            return lista;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // VERIFICAR SI EXISTE UN CÓDIGO DE SERVICIO
    public boolean existeCodigoServicio(String codigo) throws SQLException {

        final String sql = """
        SELECT COUNT(*) 
        FROM servicio
        WHERE id_servicio = ?
        """;

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    // Obtener todos los servicios en una sola lista
    public List<Servicio> obtenerTodosServicios() {
        List<Servicio> todos = new ArrayList<>();
        todos.addAll(obtenerDataOrdenPeso());
        todos.addAll(obtenerDataOrdenSeco());
        return todos;
    }
    // Metodo auxiliar para los insert de servicios
    private Cliente crearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getString("run"),
                rs.getString("nombres_cliente"),
                rs.getString("apellidos_cliente"),
                rs.getString("correo_cliente"),
                rs.getString("telefono_cliente"));
    }

    // INSERT SERVICIO PESO
    public void createPeso(SPeso peso) throws SQLException {
        final String sqlServicio = """
            INSERT INTO servicio
                (id_servicio, fecha_servicio, valor_base, valor_total,
                 id_modalidad, id_tp_servicio, id_estado, run_cliente)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        final String sqlPeso = "INSERT INTO servicio_peso (id_servicio, peso_kg) VALUES (?, ?)";

        try (Connection conexion = Conexion.conectar()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps1 = conexion.prepareStatement(sqlServicio);
                 PreparedStatement ps2 = conexion.prepareStatement(sqlPeso)) {

                ps1.setString(1, peso.getCodigo());
                ps1.setDate(2, Date.valueOf(peso.getFechaIngreso()));
                ps1.setDouble(3, peso.getValorBase());
                ps1.setDouble(4, peso.getTotal());
                ps1.setInt(5, peso.getModalidad().getId_Modalidad());
                ps1.setInt(6, peso.getServicio().getId_Tipo());
                ps1.setInt(7, peso.getEstado().getId_Estado());
                ps1.setString(8, peso.getCliente().getRut());
                ps1.executeUpdate();

                ps2.setString(1, peso.getCodigo());
                ps2.setDouble(2, peso.getPeso());
                ps2.executeUpdate();

                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }
    // INSERT SERVICIO SECO
    public void createSeco(SSeco seco) throws SQLException {
        final String sqlServicio = """
            INSERT INTO servicio
                (id_servicio, fecha_servicio, valor_base, valor_total,
                 id_modalidad, id_tp_servicio, id_estado, run_cliente)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        final String sqlSeco = "INSERT INTO servicio_seco (id_servicio, cantidad, valor_categoria) VALUES (?, ?, ?)";

        try (Connection conexion = Conexion.conectar()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps1 = conexion.prepareStatement(sqlServicio);
                 PreparedStatement ps2 = conexion.prepareStatement(sqlSeco)) {

                ps1.setString(1, seco.getCodigo());
                ps1.setDate(2, Date.valueOf(seco.getFechaIngreso()));
                ps1.setDouble(3, seco.getValorBase());
                ps1.setDouble(4, seco.getTotal());
                ps1.setInt(5, seco.getModalidad().getId_Modalidad());
                ps1.setInt(6, seco.getServicio().getId_Tipo());
                ps1.setInt(7, seco.getEstado().getId_Estado());
                ps1.setString(8, seco.getCliente().getRut());
                ps1.executeUpdate();

                ps2.setString(1, seco.getCodigo());
                ps2.setInt(2, seco.getCantidad());
                ps2.setInt(3, seco.getValorCategoria());
                ps2.executeUpdate();

                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    // ELIMINAR SERVICIO (PESO O SECO)
    public boolean eliminarServicio(String codigo) throws SQLException {

        final String sqlPeso = "DELETE FROM servicio_peso WHERE id_servicio = ?";
        final String sqlSeco = "DELETE FROM servicio_seco WHERE id_servicio = ?";
        final String sqlServicio = "DELETE FROM servicio WHERE id_servicio = ?";

        try (Connection conexion = Conexion.conectar()) {

            conexion.setAutoCommit(false);

            try {
                // Eliminar de las tablas secundarias
                try (PreparedStatement ps1 = conexion.prepareStatement(sqlPeso);
                     PreparedStatement ps2 = conexion.prepareStatement(sqlSeco);
                     PreparedStatement ps3 = conexion.prepareStatement(sqlServicio)) {

                    ps1.setString(1, codigo);
                    ps1.executeUpdate();

                    ps2.setString(1, codigo);
                    ps2.executeUpdate();

                    // Eliminar de la tabla principal
                    ps3.setString(1, codigo);
                    int filas = ps3.executeUpdate();

                    conexion.commit();

                    return filas > 0;
                }

            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }


    // ELIMINAR CLIENTE
    public boolean eliminarCliente(String rut) throws SQLException {

        final String sql = "DELETE FROM cliente WHERE run = ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, rut);

            return ps.executeUpdate() > 0;
        }
    }

    // MODIFICAR CLIENTE
    public boolean modificarCliente(Cliente cliente) throws SQLException {

        final String sql = """
        UPDATE cliente
        SET nombres_cliente = ?,
            apellidos_cliente = ?,
            correo_cliente = ?,
            telefono_cliente = ?
        WHERE run = ?
        """;

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombres());
            ps.setString(2, cliente.getApellidos());
            ps.setString(3, cliente.getEmail());
            ps.setString(4, cliente.getTelefono());
            ps.setString(5, cliente.getRut());

            return ps.executeUpdate() > 0;
        }
    }

    public List<Cliente> filtrarCliente(String buscar, int categoria){
        ArrayList<Cliente> lista = new ArrayList<>();
        final String sql = """
                SELECT * FROM cliente
                """;

        String where;
        String parametro;

        switch (categoria) {
            case 1 -> {
                where = "WHERE run LIKE ?";
                parametro = "%" + buscar + "%";
            }
            case 2 -> {
                where = "WHERE nombres_cliente LIKE ?";
                parametro = "%" + buscar + "%";
            }
            case 3 -> {
                where = "WHERE apellidos_cliente LIKE ?";
                parametro = "%" + buscar + "%";
            }
            default -> {
                return lista;
            }
        }

        try (Connection conexion = Conexion.conectar();
        PreparedStatement ps = conexion.prepareStatement(sql + where)){
            ps.setString(1, parametro);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(crearCliente(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }





    // MODIFICAR SERVICIO PESO
    public boolean modificarPeso(SPeso peso) throws SQLException {

        final String sqlServicio = """
        UPDATE servicio
        SET id_modalidad = ?,
            valor_base = ?,
            valor_total = ?
        WHERE id_servicio = ?
        """;

        final String sqlPeso = """
        UPDATE servicio_peso
        SET peso_kg = ?
        WHERE id_servicio = ?
        """;

        try (Connection conexion = Conexion.conectar()) {

            conexion.setAutoCommit(false);

            try (PreparedStatement ps1 = conexion.prepareStatement(sqlServicio);
                 PreparedStatement ps2 = conexion.prepareStatement(sqlPeso)) {

                ps1.setInt(1, peso.getModalidad().getId_Modalidad());
                ps1.setDouble(2, peso.getValorBase());
                ps1.setDouble(3, peso.getTotal());
                ps1.setString(4, peso.getCodigo());

                ps1.executeUpdate();

                ps2.setDouble(1, peso.getPeso());
                ps2.setString(2, peso.getCodigo());

                ps2.executeUpdate();

                conexion.commit();

                return true;

            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    // MODIFICAR SERVICIO SECO
    public boolean modificarSeco(SSeco seco) throws SQLException {

        final String sqlServicio = """
        UPDATE servicio
        SET id_modalidad = ?,
            valor_base = ?,
            valor_total = ?
        WHERE id_servicio = ?
        """;

        final String sqlSeco = """
        UPDATE servicio_seco
            SET cantidad = ?,
            valor_categoria = ?
        WHERE id_servicio = ?
        """;

        try (Connection conexion = Conexion.conectar()) {

            conexion.setAutoCommit(false);

            try (PreparedStatement ps1 = conexion.prepareStatement(sqlServicio);
                 PreparedStatement ps2 = conexion.prepareStatement(sqlSeco)) {

                ps1.setInt(1, seco.getModalidad().getId_Modalidad());
                ps1.setDouble(2, seco.getValorBase());
                ps1.setDouble(3, seco.getTotal());
                ps1.setString(4, seco.getCodigo());

                ps1.executeUpdate();

                ps2.setInt(1, seco.getCantidad());
                ps2.setInt(2, seco.getValorCategoria());
                ps2.setString(3, seco.getCodigo());

                ps2.executeUpdate();

                conexion.commit();

                return true;

            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    // ELIMINAR TODOS LOS REGISTROS
    public void eliminarTodosLosDatos() throws SQLException {

        String sqlPeso = "DELETE FROM servicio_peso";
        String sqlSeco = "DELETE FROM servicio_seco";
        String sqlServicio = "DELETE FROM servicio";
        String sqlCliente = "DELETE FROM cliente";

        try (Connection conexion = Conexion.conectar()) {

            conexion.setAutoCommit(false);

            try (Statement st = conexion.createStatement()) {

                st.executeUpdate(sqlPeso);
                st.executeUpdate(sqlSeco);
                st.executeUpdate(sqlServicio);
                st.executeUpdate(sqlCliente);

                conexion.commit();

            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }







    public ArrayList<Servicio> filtrarServicio(String buscar, int categoria) throws SQLException {
        ArrayList<Servicio> lista = new ArrayList<>();

        final String sql = """
            SELECT
                s.id_servicio,
                s.fecha_servicio,
                s.valor_total,
                s.id_tp_servicio,
                s.id_estado,
                s.id_modalidad,
                sp.peso_kg,
                ss.cantidad,
                ss.valor_categoria,
                c.run,
                c.nombres_cliente,
                c.apellidos_cliente,
                c.telefono_cliente,
                c.correo_cliente
            FROM `servicio` s
            INNER JOIN `cliente` c ON s.run_cliente = c.run
            LEFT JOIN `servicio_peso` sp ON sp.id_servicio = s.id_servicio
            LEFT JOIN `servicio_seco` ss ON ss.id_servicio = s.id_servicio
            """;

        // 1 = Todos, 2 = Pendientes, 3 = Entregados
        String where = "WHERE 1 = 1";
        switch (categoria) {
            case 1 -> { }
            case 2 -> where += " AND s.id_estado = 1";
            case 3 -> where += " AND s.id_estado = 2";
            default -> { return lista; }
        }

        boolean hayTexto = buscar != null && !buscar.isBlank();
        if (hayTexto) {
            where += " AND (c.nombres_cliente LIKE ? OR c.apellidos_cliente LIKE ? OR s.id_servicio LIKE ?)";
        }

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql + where)) {

            if (hayTexto) {
                String patron = "%" + buscar.trim() + "%";
                ps.setString(1, patron);
                ps.setString(2, patron);
                ps.setString(3, patron);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearServicio(rs));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return lista;
    }

    private Servicio mapearServicio(ResultSet rs) throws SQLException, IllegalAccessException {
        ETipoServicio tipo = ETipoServicio.values()[rs.getInt("id_tp_servicio") - 1];
        EModalidad modalidad = EModalidad.values()[rs.getInt("id_modalidad") - 1];
        EEstado estado = EEstado.values()[rs.getInt("id_estado") - 1];

        if (tipo == ETipoServicio.PESO) {
            return new SPeso(
                    rs.getString("id_servicio"),
                    rs.getDate("fecha_servicio").toLocalDate(),
                    tipo, modalidad, estado,
                    crearCliente(rs),
                    rs.getDouble("peso_kg"));
        }
        return new SSeco(
                rs.getString("id_servicio"),
                rs.getDate("fecha_servicio").toLocalDate(),
                tipo, modalidad, estado,
                crearCliente(rs),
                rs.getInt("cantidad"),
                rs.getInt("valor_categoria"));
    }

    public void cambioEstadoServicio(Servicio s){
        final String sql = """
                    UPDATE servicio
                    SET id_estado = ? 
                    WHERE id_servicio = ? 
            """;
        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, 2);
            ps.setString(2, s.getCodigo());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
