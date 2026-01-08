package com.mycompany.accesodatoste;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/**
 *
 * @author javie
 */
public class AccesoDatosTE {

    public static void main(String[] args) throws SQLException {

        // Defino las rutas utilizando File.separator para asegurar la compatibilidad.
        String rutaContratos = "src" + File.separator + "main" + File.separator + "java" + File.separator + "com" + File.separator + "mycompany" + File.separator + "accesodatoste" + File.separator + "contratos.xml";
        String nuevoXml = "src" + File.separator + "main" + File.separator + "java" + File.separator + "com" + File.separator + "mycompany" + File.separator + "accesodatoste" + File.separator + "nuevoContrato.xml";

        try {

            // Creo el DOM y parseo sus valores
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = (Document) db.parse(new File(rutaContratos));

            doc.getDocumentElement().normalize(); // Normalizo el documento para eliminar nodos vacíos.

            // Obtengo todos los elementos de contrato
            NodeList listaNodos = doc.getElementsByTagName("contrato");

            List<TablaContratos> contratos = new ArrayList<>(); // Lista temporal para almacenar los valores antes de enviarlos a la base de datos.

            // Extraigo toda la información.
            for (int i = 0; i < listaNodos.getLength(); i++) {
                Element elemento = (Element) listaNodos.item(i);

                // Extracción de datos mediante el método obtenerHijo
                String nif = obtenerHijo(elemento, "nif");
                String adjudicatario = obtenerHijo(elemento, "adjudicatario");
                String objetoGenerico = obtenerHijo(elemento, "objetoGenerico");
                String objeto = obtenerHijo(elemento, "objeto");
                String fechaAdjudicacion = obtenerHijo(elemento, "fechaAdjudicacion");
                String importe = obtenerHijo(elemento, "importe");
                String tipoContrato = obtenerHijo(elemento, "tipoContrato");

                // Conversión de fecha.
                LocalDateTime ldt = null;
                if (!fechaAdjudicacion.isEmpty()) {
                    if (fechaAdjudicacion.contains("T")) {
                        ldt = LocalDateTime.parse(fechaAdjudicacion);
                    } else {
                        ldt = LocalDateTime.parse(fechaAdjudicacion + "T00:00:00");
                    }
                } else {
                    ldt = LocalDateTime.of(2000, 1, 1, 0, 0);
                }

                // Conversión del importe.
                Double precio = 0.0;
                if (!importe.isEmpty()) {
                    String cambio = importe.replace(",", ".");
                    cambio = cambio.replaceAll("[^0-9.]", "");

                    if (!cambio.isEmpty()) {
                        precio = Double.valueOf(cambio);
                    }
                }

                TablaContratos contrato = new TablaContratos(nif, adjudicatario, objetoGenerico, objeto, ldt, precio, tipoContrato);
                contratos.add(contrato);
            }

            ContratosDAO dao = new ContratosDAO();

            dao.limpiarTabla();// Limpio la tabla para evitar duplicados.

            // Inserto los objetos de la lista en la base de datos uno a uno.
            for (TablaContratos contrato : contratos) {
                dao.insertarValores(contrato);
            }

            // Recupero los datos actualizados de la BD para volcarlos al nuevo XML
            List<TablaContratos> contratosDb = dao.recorrerContratos(null, null, null, null, null, null, null);

            // Genero el nuevo fichero Xml.
            GeneradorNuevoXml.nuevoXML(contratosDb, nuevoXml);

        } catch (IOException | NumberFormatException | ParserConfigurationException | SAXException e) {
            System.err.print("Error: " + e.getMessage());
        } catch (TransformerException ex) {
            Logger.getLogger(AccesoDatosTE.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    //Método para obtener el valor del nodo hijo.
    private static String obtenerHijo(Element padre, String nombreHijo) {
        NodeList listaNodos = padre.getElementsByTagName(nombreHijo);
        if (listaNodos.getLength() > 0) {
            return listaNodos.item(0).getTextContent().trim();
        }
        return "";
    }
}
