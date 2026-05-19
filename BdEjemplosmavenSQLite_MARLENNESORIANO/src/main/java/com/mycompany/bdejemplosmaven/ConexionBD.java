package com.mycompany.bdejemplosmaven;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import javax.swing.JOptionPane;

public class ConexionBD {

    Connection conectar = null;

    public Connection EstablecerConexion() {

        String cadena = "jdbc:sqlite:bd_productos.db";

        try {
            Class.forName("org.sqlite.JDBC");
            conectar = DriverManager.getConnection(cadena);
            crearTablaProductos();
            //JOptionPane.showMessageDialog(null, "Conexion exitosa");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error en conexion: " + e.toString());
        }

        return conectar;
    }

    public void CerrarConexion() {
        try {
            if (conectar != null && !conectar.isClosed()) {
                conectar.close();
                //JOptionPane.showMessageDialog(null, "Conexion cerrada");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error al cerrar: " + e.toString());
        }
    }

    private void crearTablaProductos() {
        String consulta = "CREATE TABLE IF NOT EXISTS productos ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nombre_producto TEXT NOT NULL, "
                + "descripcion_producto TEXT, "
                + "precio_producto REAL NOT NULL"
                + ")";

        try {
            Statement st = conectar.createStatement();
            st.execute(consulta);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error al crear tabla productos: " + e.toString());
        }
    }
}
