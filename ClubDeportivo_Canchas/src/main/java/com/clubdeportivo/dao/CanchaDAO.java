package com.clubdeportivo.dao;

import com.clubdeportivo.conexion.ConexionDB;
import com.clubdeportivo.modelo.Cancha;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// Clase para consultar y actualizar la tabla canchas
public class CanchaDAO {

    // Trae todas las canchas
    public ArrayList<Cancha> listarTodas() throws SQLException {
        ArrayList<Cancha> lista = new ArrayList<>();
        Connection con = ConexionDB.conectar();
        String sql = "SELECT * FROM canchas ORDER BY idcancha";
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            lista.add(new Cancha(
                    rs.getInt("idcancha"),
                    rs.getString("tipo"),
                    rs.getString("nombre"),
                    rs.getDouble("precio"),
                    rs.getString("estado")
            ));
        }
        rs.close();
        ps.close();
        con.close();
        return lista;
    }

    // Cambia el estado de una cancha (Disponible / En mantenimiento)
    public void cambiarEstado(int idCancha, String nuevoEstado) throws SQLException {
        Connection con = ConexionDB.conectar();
        String sql = "UPDATE canchas SET estado = ? WHERE idcancha = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, nuevoEstado);
        ps.setInt(2, idCancha);
        ps.executeUpdate();
        ps.close();
        con.close();
    }
}
