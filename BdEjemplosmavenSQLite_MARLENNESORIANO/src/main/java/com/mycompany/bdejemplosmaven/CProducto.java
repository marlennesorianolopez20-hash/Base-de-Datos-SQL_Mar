package com.mycompany.bdejemplosmaven;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class CProducto {

    public void AgregarProducto(JTextField nombreProducto,
            JTextArea descripcionProducto,
            JTextField precioProducto) {

        if (nombreProducto.getText().trim().isEmpty()
                || precioProducto.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Completa el nombre y el precio del producto");
            return;
        }

        ConexionBD conexionBD = new ConexionBD();
        EntidadProducto entidadProducto = new EntidadProducto();

        String consulta = "INSERT INTO productos "
                + "(nombre_producto, descripcion_producto, precio_producto) "
                + "VALUES (?,?,?)";

        try {
            entidadProducto.setNombreProducto(nombreProducto.getText());
            entidadProducto.setDescripcionProducto(descripcionProducto.getText());
            entidadProducto.setPrecioProducto(
                    convertirPrecio(precioProducto.getText()));

            PreparedStatement ps = conexionBD
                    .EstablecerConexion()
                    .prepareStatement(consulta);

            ps.setString(1, entidadProducto.getNombreProducto());
            ps.setString(2, entidadProducto.getDescripcionProducto());
            ps.setDouble(3, entidadProducto.getPrecioProducto());

            ps.executeUpdate();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error al guardar los datos: " + e.toString());
        } finally {
            conexionBD.CerrarConexion();
        }
    }

    public void MostrarProducto(JTable mostrarProductos) {

        ConexionBD conexionBD = new ConexionBD();
        EntidadProducto entidadProducto = new EntidadProducto();

        DefaultTableModel modelo = new DefaultTableModel();

        modelo.addColumn("ID");
        modelo.addColumn("Nombre");
        modelo.addColumn("Descripcion");
        modelo.addColumn("Precio");

        mostrarProductos.setModel(modelo);

        String consulta = "SELECT * FROM productos";

        try {
            Statement st = conexionBD
                    .EstablecerConexion()
                    .createStatement();

            ResultSet rs = st.executeQuery(consulta);

            while (rs.next()) {
                entidadProducto.setId(rs.getInt("id"));
                entidadProducto.setNombreProducto(
                        rs.getString("nombre_producto"));
                entidadProducto.setDescripcionProducto(
                        rs.getString("descripcion_producto"));
                entidadProducto.setPrecioProducto(
                        rs.getDouble("precio_producto"));

                modelo.addRow(new Object[]{
                    entidadProducto.getId(),
                    entidadProducto.getNombreProducto(),
                    entidadProducto.getDescripcionProducto(),
                    entidadProducto.getPrecioProducto()
                });
            }

            mostrarProductos.setModel(modelo);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error al mostrar los datos: " + e.toString());
        } finally {
            conexionBD.CerrarConexion();
        }
    }

    public void ModificarProducto(JTextField id,
            JTextField nombreProducto,
            JTextArea descripcionProducto,
            JTextField precioProducto) {

        if (id.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Selecciona un producto para modificar");
            return;
        }

        if (nombreProducto.getText().trim().isEmpty()
                || precioProducto.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Completa el nombre y el precio del producto");
            return;
        }

        ConexionBD conexionBD = new ConexionBD();
        EntidadProducto entidadProducto = new EntidadProducto();

        String consulta = "UPDATE productos SET "
                + "nombre_producto = ?, "
                + "descripcion_producto = ?, "
                + "precio_producto = ? "
                + "WHERE id = ?";

        try {
            entidadProducto.setId(Integer.parseInt(id.getText().trim()));
            entidadProducto.setNombreProducto(nombreProducto.getText());
            entidadProducto.setDescripcionProducto(descripcionProducto.getText());
            entidadProducto.setPrecioProducto(
                    convertirPrecio(precioProducto.getText()));

            PreparedStatement ps = conexionBD
                    .EstablecerConexion()
                    .prepareStatement(consulta);

            ps.setString(1, entidadProducto.getNombreProducto());
            ps.setString(2, entidadProducto.getDescripcionProducto());
            ps.setDouble(3, entidadProducto.getPrecioProducto());
            ps.setInt(4, entidadProducto.getId());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(null,
                    "Producto modificado correctamente");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error al modificar el producto: " + e.toString());
        } finally {
            conexionBD.CerrarConexion();
        }
    }

    public void ModificarProducto(JTable mostrarProductos,
            JTextField id,
            JTextField nombreProducto,
            JTextArea descripcionProducto,
            JTextField precioProducto) {

        completarIdDesdeTabla(mostrarProductos, id);
        ModificarProducto(id, nombreProducto, descripcionProducto, precioProducto);
    }

    public void EliminarProducto(JTextField id) {

        if (id.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Selecciona un producto para eliminar");
            return;
        }

        ConexionBD conexionBD = new ConexionBD();
        EntidadProducto entidadProducto = new EntidadProducto();

        String consulta = "DELETE FROM productos WHERE id = ?";

        try {
            entidadProducto.setId(Integer.parseInt(id.getText().trim()));

            PreparedStatement ps = conexionBD
                    .EstablecerConexion()
                    .prepareStatement(consulta);

            ps.setInt(1, entidadProducto.getId());
            ps.executeUpdate();

            JOptionPane.showMessageDialog(null,
                    "Producto eliminado correctamente");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error al eliminar el producto: " + e.toString());
        } finally {
            conexionBD.CerrarConexion();
        }
    }

    public void EliminarProducto(JTable mostrarProductos, JTextField id) {
        completarIdDesdeTabla(mostrarProductos, id);
        EliminarProducto(id);
    }

    public void seleccionarProductos(JTable mostrarProductos,
            JTextField id,
            JTextField nombreProducto,
            JTextArea descripcionProducto,
            JTextField precioProd) {

        int fila = mostrarProductos.getSelectedRow();

        try {
            if (fila >= 0) {
                id.setText(mostrarProductos.getValueAt(fila, 0).toString());
                nombreProducto.setText(
                        mostrarProductos.getValueAt(fila, 1).toString());
                descripcionProducto.setText(
                        mostrarProductos.getValueAt(fila, 2).toString());
                precioProd.setText(
                        mostrarProductos.getValueAt(fila, 3).toString());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error: " + e.toString());
        }
    }

    public void limpiarCampos(JTextField id,
            JTextField nombreProducto,
            JTextArea descripcionProducto,
            JTextField precioProducto) {

        id.setText("");
        nombreProducto.setText("");
        descripcionProducto.setText("");
        precioProducto.setText("");
    }

    private void completarIdDesdeTabla(JTable mostrarProductos, JTextField id) {
        int fila = mostrarProductos.getSelectedRow();

        if (id.getText().trim().isEmpty() && fila >= 0) {
            id.setText(mostrarProductos.getValueAt(fila, 0).toString());
        }
    }

    private double convertirPrecio(String precio) {
        return Double.parseDouble(precio.trim().replace(",", "."));
    }
}
