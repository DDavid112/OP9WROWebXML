package OP9WRO.domparse.hu;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static OP9WRO.domparse.hu.OP9WRODOMRead.getText;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class OP9WRODOMQuery {

    //a legdrágább x vásárlás száma
    private static final int TOP_DARAB = 3;

    public static void main(String[] args) throws SAXException, IOException, ParserConfigurationException {

        //beolvasandó file
        File xmlFile = new File("src/OP9WRO/domparse/hu/OP9WROXML.xml");

        //a gyárral lehet létrehozni a feldolgozót
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

        //tényleges elemzés
        DocumentBuilder builder = factory.newDocumentBuilder();

        //fájl beolvasása és elemzése
        Document doc = builder.parse(xmlFile);

        //normalizálás
        doc.getDocumentElement().normalize();

        //szüretek kiírása
        System.out.println("a.) Szüretek:");
        szuretek(doc);

        //egy földön hány fajta
        System.out.println("\nb.) Egy földön hány fajta terem:");
        termoFatipusok(doc);

        //az x legdrágább vásárlás
        System.out.println("\nc.) A " + TOP_DARAB + " legdrágább vásárlás:");
        topVasarlasok(doc);

        //vásárlók e-mail címei
        System.out.println("\nd.) Vásárlók e-mail címei:");
        vasarloEmailek(doc);
    }

    //keresés az xmlben egy elemre (id), aminek az attribútuma adott értékkel rendelkezik
    public static Element idkeres(Document doc, String tagName, String attrName, String ertek) {
        NodeList nList = doc.getElementsByTagName(tagName);

        for (int i = 0; i < nList.getLength(); i++) {
            Node nNode = nList.item(i);
            if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                Element elem = (Element) nNode;
                if (elem.getAttribute(attrName).equals(ertek)) {
                    return elem;
                }
            }
        }
        return null; //ha nincs ilyen elem
    }

    //Szüretek
    private static void szuretek(Document doc) {
        NodeList nList = doc.getElementsByTagName("Szüret");

        for (int i = 0; i < nList.getLength(); i++) {

            //aktuális elem
            Node nNode = nList.item(i);

            if (nNode.getNodeType() == Node.ELEMENT_NODE) {

                //elem Elementté konvertál
                Element elem = (Element) nNode;

                String szuretID = elem.getAttribute("szüret_id");
                String hrsz = elem.getAttribute("helyrajzi_szám");
                String datum = getText(elem, "dátum");
                //csak kiírás, nem foglalkozunk vele
                String mennyiseg = getText(elem, "mennyiség_kg");

                //idegenkulccsal fajta és raktár keresése azonosító helyett a név+cím legyen kiírva
                Element fajtaElem = idkeres(doc, "Barackfajta", "fajta_id", elem.getAttribute("fajta_id"));
                Element raktarElem = idkeres(doc, "Raktár", "raktár_id", elem.getAttribute("raktár_id"));

                //ha nincs elem akkor azonosító kiírása
                String fajtaNev = fajtaElem != null ? getText(fajtaElem, "név") : elem.getAttribute("fajta_id");
                String raktarCim = raktarElem != null ? getText(raktarElem, "cím") : elem.getAttribute("raktár_id");

                System.out.println(szuretID + ": " + datum + ", Föld: " + hrsz + ", Fajta: " + fajtaNev
                        + ", Mennyiség: " + mennyiseg + " kg, Raktár: " + raktarCim);
            }
        }
    }

    //Termő fatípusok földenként
    private static void termoFatipusok(Document doc) {
        //Föld és Terem kapcsolóelemei
        NodeList foldList = doc.getElementsByTagName("Föld");
        NodeList teremList = doc.getElementsByTagName("Terem");

        for (int i = 0; i < foldList.getLength(); i++) {
            Node foldNode = foldList.item(i);
            if (foldNode.getNodeType() == Node.ELEMENT_NODE) {
                Element foldElem = (Element) foldNode;
                String hrsz = foldElem.getAttribute("helyrajzi_szám");

                //belső ciklus előtt számláló
                int fajtaDb = 0;
                String fajtak = "";


                //a Terem elemein belül az adott földhöz tartozókat számoljuk meg
                for (int j = 0; j < teremList.getLength(); j++) {
                    Node teremNode = teremList.item(j);
                    if (teremNode.getNodeType() == Node.ELEMENT_NODE) {
                        Element teremElem = (Element) teremNode;
                        if (teremElem.getAttribute("helyrajzi_szám").equals(hrsz)) {
                            fajtaDb++;

                            //fajta nevének kikeresése
                            Element fajtaElem = idkeres(doc, "Barackfajta", "fajta_id",
                                    teremElem.getAttribute("fajta_id"));
                            String fajtaNev = fajtaElem != null ? getText(fajtaElem, "név")
                                    : teremElem.getAttribute("fajta_id");

                            if (!fajtak.isEmpty()) {
                                fajtak += ", "; //vessző csak a második fajtától
                            }
                            fajtak += fajtaNev + " (" + getText(teremElem, "ültetett_fák_száma") + " fa)";
                        }
                    }
                }

                System.out.println("Föld: " + hrsz + ", Fatípusok száma: " + fajtaDb + " -> " + fajtak);
            }
        }
    }

    //top x legdrágább vásárlás
    private static void topVasarlasok(Document doc) {
        NodeList nList = doc.getElementsByTagName("Vásárlás");

        //a NodeList nem rendezhető, ezért az elemeket egy listába másoljuk
        List<Element> vasarlasok = new ArrayList<>();
        for (int i = 0; i < nList.getLength(); i++) {
            Node nNode = nList.item(i);
            if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                vasarlasok.add((Element) nNode);
            }
        }

        //csökkenő sorrend és szövegről integerre konvertálás
        vasarlasok.sort((a, b) -> Integer.compare(
                Integer.parseInt(getText(b, "fizetett_összeg")),
                Integer.parseInt(getText(a, "fizetett_összeg"))));

        //első x elem kiírása
        for (int i = 0; i < Math.min(TOP_DARAB, vasarlasok.size()); i++) {
            Element elem = vasarlasok.get(i);

            //összekapcsolás
            Element vasarloElem = idkeres(doc, "Vásárló", "vásárló_id", elem.getAttribute("vásárló_id"));
            String vasarloNev = vasarloElem != null ? getText(vasarloElem, "név") : elem.getAttribute("vásárló_id");

            //kiírás
            System.out.println((i + 1) + ". " + elem.getAttribute("vásárlás_id")
                    + ": " + getText(elem, "fizetett_összeg") + " Ft");
        }
    }

    // Vásárlók e-mail címei
    private static void vasarloEmailek(Document doc) {
        NodeList nList = doc.getElementsByTagName("Vásárló");

        for (int i = 0; i < nList.getLength(); i++) {

            Node nNode = nList.item(i);

            if (nNode.getNodeType() == Node.ELEMENT_NODE) {

                Element elem = (Element) nNode;

                String nev = getText(elem, "név");

                //összes email bejárása akkor is ha több lehet
                NodeList emailList = elem.getElementsByTagName("email");
                for (int j = 0; j < emailList.getLength(); j++) {
                    String emailCim = emailList.item(j).getTextContent().trim();
                    System.out.println("E-mail cím: " + emailCim);
                }
            }
        }
    }
}
