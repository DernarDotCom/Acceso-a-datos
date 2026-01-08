package com.mycompany.accesodatoste;

import java.io.File;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 *
 * @author javie
 */
public class GeneradorNuevoXml {

    //Genero un nuevo archivo XML a partir de una lista de objetos TablaContratos.
    public static void nuevoXML(List<TablaContratos> contratos, String salida) throws TransformerConfigurationException, TransformerException, ParserConfigurationException {
        try {
            // Creo una instancia de DocumentBuilder
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document documento = db.newDocument();

            // Defino el elemento raíz del XML.
            Element elementoRaiz = documento.createElement("contratos");
            documento.appendChild(elementoRaiz);

            // Recorro la lista de objetos para transformarlos en etiquetas XML.
            for (TablaContratos contrato : contratos) {
                // Creoel nodo padre para cada registro.
                Element elemento = documento.createElement("contrato");
                elementoRaiz.appendChild(elemento);

                // Añado los campos como nodos hijos.
                agregarElemento(documento, elemento, "nif", contrato.getNif());
                agregarElemento(documento, elemento, "adjudicatario", contrato.getAdjudicatario());
                agregarElemento(documento, elemento, "objeto_generico", contrato.getObjetoGenerico());
                agregarElemento(documento, elemento, "objeto", contrato.getObjeto());

                // Controlo los nulos.
                if (contrato.getFechaAdjudicacion() != null) {
                    agregarElemento(documento, elemento, "fecha_adjudicacion", contrato.getFechaAdjudicacion().toString());
                } else {
                    agregarElemento(documento, elemento, "fecha_adjudicacion", "");
                }

                // Convierto el Double a String.
                agregarElemento(documento, elemento, "importe", String.valueOf(contrato.getImporte()));
            }

            // Vuelco el arbol de memoria.
            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer tr = tf.newTransformer();

            // Personalizo las propiedades de salida.
            tr.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            tr.setOutputProperty(OutputKeys.INDENT, "yes");

            // Definio el origen y el destino.
            DOMSource domS = new DOMSource(documento);
            StreamResult stR = new StreamResult(new File(salida));

            // Realizo la transformación final.
            tr.transform(domS, stR);

        } catch (ParserConfigurationException ex) {
            Logger.getLogger(GeneradorNuevoXml.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    // Método auxiliar para simplificar la creación de nodos con texto.
        private static void agregarElemento(Document documento, Element padre, String nombre, String valor) {
        Element elemento = documento.createElement(nombre);
        elemento.appendChild(documento.createTextNode(valor));
        padre.appendChild(elemento);
    }
}
