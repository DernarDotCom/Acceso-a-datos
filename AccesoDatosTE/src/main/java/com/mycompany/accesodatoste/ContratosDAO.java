package com.mycompany.accesodatoste;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author javie
 */
public class ContratosDAO {

    public void insertarValores(TablaContratos contratos) throws SQLException {
        // Sentencia SQL de inserción DML
        String sql = "INSERT INTO contratos (nif, adjudicatario, objeto_generico, objeto, fecha_adjudicacion, importe, tipo_contrato) VALUES (?,?,?,?,?,?,?)";

        // Uso de try-with-resources para asegurar el cierre de la conexión.
        try (Connection con = MySQLConexionDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql);) {

            // Mapeo los atributos.
            ps.setString(1, contratos.getNif());
            ps.setString(2, contratos.getAdjudicatario());
            ps.setString(3, contratos.getObjetoGenerico());
            ps.setString(4, contratos.getObjeto());

            // Gestiono nulos para los campos de fecha.
            if (contratos.getFechaAdjudicacion() != null) {
                // Convierto SetTimeStamp en TimeStapm para que MySQL lo entienda.
                ps.setTimestamp(5, Timestamp.valueOf(contratos.getFechaAdjudicacion()));
            } else {
                ps.setNull(5, Types.TIMESTAMP);
            }

            ps.setDouble(6, contratos.getImporte());
            ps.setString(7, contratos.getTipoContrato());

            // Ejecuto la inserción y obtengo el número de filas afectadas
            int consulta = ps.executeUpdate();
            System.out.println("Valores introducidos correctamente");

        } catch (SQLException ex) {
            Logger.getLogger(ContratosDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    //Ejecuto una consulta SELECT para obtener todos los registros de la tabla.
    public List<TablaContratos> recorrerContratos(String nif, String adjudicatario, String objetoGenerico, String objeto, LocalDateTime fechaAdjudicacion, Double importe, String tipoContrato) {
        List<TablaContratos> salida = new ArrayList<>();
        String sql = "SELECT nif, adjudicatario, objeto_generico, objeto, fecha_adjudicacion, importe, tipo_contrato FROM contratos";

        try (Connection con = MySQLConexionDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql);) {

            // Obtengo los resultados de la consulta.
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                TablaContratos contrato = obtenerValores(rs);
                salida.add(contrato);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error " + e.getMessage(), e);
        }
        return salida;
    }

    //Vacío la tabla de contratos.
    public void limpiarTabla() throws SQLException {
        String sql = "DELETE FROM contratos";
        try (Connection con = MySQLConexionDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql);) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException("Error: " + e.getMessage(), e);
        }
    }

    //Mapeo una fila del ResultSet a un objeto.
    private TablaContratos obtenerValores(ResultSet rs) throws SQLException {
        // Recupero el Timestamp y lo convierto de nuevo a LocalDateTime.
        Timestamp timestamp = rs.getTimestamp("fecha_adjudicacion");
        LocalDateTime fecha = (timestamp != null) ? timestamp.toLocalDateTime() : null;

        return new TablaContratos(
                rs.getString("nif"),
                rs.getString("adjudicatario"),
                rs.getString("objeto_generico"),
                rs.getString("objeto"),
                fecha,
                rs.getDouble("importe"),
                rs.getString("tipo_contrato"));
    }
}
