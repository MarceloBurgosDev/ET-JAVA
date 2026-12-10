package com.proyect.dao;

import com.proyect.config.Conexion;
import com.proyect.modules.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DAO {

    // ---------- Servicios por peso ----------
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
        }
    }

    // ---------- Servicios secos ----------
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
                        rs.getInt("valor_categoria"),
                        rs.getInt("cantidad")));
            }
            return lista;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Servicio> obtenerTodos() {
        List<Servicio> todos = new ArrayList<>();
        todos.addAll(obtenerDataOrdenPeso());
        todos.addAll(obtenerDataOrdenSeco());
        return todos;
    }

    private Cliente crearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getString("run"),
                rs.getString("nombres_cliente"),
                rs.getString("apellidos_cliente"),
                rs.getString("telefono_cliente"),
                rs.getString("correo_cliente"));
    }
}

