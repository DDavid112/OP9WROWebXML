package OP9WRO.domparse.hu;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public class OP9WRODOMRead {

    public static void main(String[] args)
            throws ParserConfigurationException, SAXException, IOException, TransformerException {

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

        //gyokérelem lekérdezése és kíírása
        Element root = doc.getDocumentElement();
        System.out.println("Gyökérelem: " + root.getNodeName());

        //Termelők
        NodeList termeloList = doc.getElementsByTagName("Termelő");

        for (int i = 0; i < termeloList.getLength(); i++) {

            Node node = termeloList.item(i);
            System.out.println("\nAktuális elem: " + node.getNodeName());

            if (node.getNodeType() == Node.ELEMENT_NODE) {

                //a node-ot elementé alakítjuk, hogy elérhük az attribútumait
                Element elem = (Element) node;

                //elsődleges kulcs = attribútum
                String termeloId = elem.getAttribute("termelő_id");

                //gyerekelem tartalma szövegként
                String nev = getText(elem, "név");
                String dolgozok = getText(elem, "dolgozók_száma");

                //kiírás blokkban
                System.out.println("Termelő azonosító: " + termeloId);
                System.out.println("Név: " + nev);
                System.out.println("Dolgozók száma: " + dolgozok + " fő");

                printElerhetoseg(elem);
            }
        }

        //Földek
        NodeList foldList = doc.getElementsByTagName("Föld");

        for (int i = 0; i < foldList.getLength(); i++) {

            Node node = foldList.item(i);

            System.out.println("\nAktuális elem: " + node.getNodeName());
            if (node.getNodeType() == Node.ELEMENT_NODE) {

                Element elem = (Element) node;

                //elsődleges = helyrajzi, idegen = termelő
                String hrsz = elem.getAttribute("helyrajzi_szám");
                String termeloId = elem.getAttribute("termelő_id");

                String terulet = getText(elem, "terület_ha");

                //föld méretének meghatározása
                String szelesseg = getText(elem, "szélesség");
                String hosszusag = getText(elem, "hosszúság");

                //kiírás blokkban
                System.out.println("Helyrajzi szám: " + hrsz);
                System.out.println("Termelő azonosító: " + termeloId);
                System.out.println("Terület: " + terulet + " ha");
                System.out.println("Koordináták: " + szelesseg + ", " + hosszusag);
            }
        }

        //Terem (Föld-Barackfajta kapcsolat)
        NodeList teremList = doc.getElementsByTagName("Terem");

        for (int i = 0; i < teremList.getLength(); i++) {

            Node node = teremList.item(i);

            System.out.println("\nAktuális elem: " + node.getNodeName());
            if (node.getNodeType() == Node.ELEMENT_NODE) {

                Element elem = (Element) node;

                //kapcsolóelemnek 2 kulcsa van
                String hrsz = elem.getAttribute("helyrajzi_szám");
                String fajtaId = elem.getAttribute("fajta_id");

                String fakSzama = getText(elem, "ültetett_fák_száma");

                //kiír
                System.out.println("Helyrajzi szám: " + hrsz);
                System.out.println("Fajta azonosító: " + fajtaId);
                System.out.println("Ültetett fák száma: " + fakSzama + " db");
            }
        }

        //Szüretek
        NodeList szuretList = doc.getElementsByTagName("Szüret");

        for (int i = 0; i < szuretList.getLength(); i++) {

            Node node = szuretList.item(i);

            System.out.println("\nAktuális elem: " + node.getNodeName());
            if (node.getNodeType() == Node.ELEMENT_NODE) {

                Element elem = (Element) node;

                //elsődleges és 3 idegen kulcs
                String szuretId = elem.getAttribute("szüret_id");
                String hrsz = elem.getAttribute("helyrajzi_szám");
                String fajtaId = elem.getAttribute("fajta_id");
                String raktarId = elem.getAttribute("raktár_id");

                String datum = getText(elem, "dátum");
                String mennyiseg = getText(elem, "mennyiség_kg");

                //kiír
                System.out.println("Szüret azonosító: " + szuretId);
                System.out.println("Helyrajzi szám: " + hrsz);
                System.out.println("Fajta azonosító: " + fajtaId);
                System.out.println("Raktár azonosító: " + raktarId);
                System.out.println("Dátum: " + datum);
                System.out.println("Mennyiség: " + mennyiseg + " kg");
            }
        }

        //Raktárak
        NodeList raktarList = doc.getElementsByTagName("Raktár");

        for (int i = 0; i < raktarList.getLength(); i++) {

            Node node = raktarList.item(i);

            System.out.println("\nAktuális elem: " + node.getNodeName());
            if (node.getNodeType() == Node.ELEMENT_NODE) {

                Element elem = (Element) node;

                String raktarId = elem.getAttribute("raktár_id");
                String cim = getText(elem, "cím");
                String hutok = getText(elem, "hűtők_száma");
                String kapacitas = getText(elem, "befogadóképesség_kg");

                //kiír
                System.out.println("Raktár azonosító: " + raktarId);
                System.out.println("Cím: " + cim);
                System.out.println("Hűtők száma: " + hutok + " db");
                System.out.println("Befogadóképesség: " + kapacitas + " kg");
            }
        }

        //Barackfajták
        NodeList fajtaList = doc.getElementsByTagName("Barackfajta");

        for (int i = 0; i < fajtaList.getLength(); i++) {

            Node node = fajtaList.item(i);

            System.out.println("\nAktuális elem: " + node.getNodeName());
            if (node.getNodeType() == Node.ELEMENT_NODE) {

                Element elem = (Element) node;

                String fajtaId = elem.getAttribute("fajta_id");
                String nev = getText(elem, "név");
                String eresiIdo = getText(elem, "érési_idő");

                //kiír
                System.out.println("Fajta azonosító: " + fajtaId);
                System.out.println("Név: " + nev);
                System.out.println("Érési idő: " + eresiIdo);
            }
        }

        //Vásárlások
        NodeList vasarlasList = doc.getElementsByTagName("Vásárlás");

        for (int i = 0; i < vasarlasList.getLength(); i++) {

            Node node = vasarlasList.item(i);

            System.out.println("\nAktuális elem: " + node.getNodeName());
            if (node.getNodeType() == Node.ELEMENT_NODE) {

                Element elem = (Element) node;

                //elsődleges és 3 idegen
                String vasarlasId = elem.getAttribute("vásárlás_id");
                String fajtaId = elem.getAttribute("fajta_id");
                String termeloId = elem.getAttribute("termelő_id");
                String vasarloId = elem.getAttribute("vásárló_id");

                String datum = getText(elem, "dátum");
                String mennyiseg = getText(elem, "mennyiség_kg");
                String osszeg = getText(elem, "fizetett_összeg");
                String egysegar = getText(elem, "egységár");

                System.out.println("Vásárlás azonosító: " + vasarlasId);
                System.out.println("Fajta azonosító: " + fajtaId);
                System.out.println("Termelő azonosító: " + termeloId);
                System.out.println("Vásárló azonosító: " + vasarloId);
                System.out.println("Dátum: " + datum);
                System.out.println("Mennyiség: " + mennyiseg + " kg");
                System.out.println("Fizetett összeg: " + osszeg + " Ft");
                System.out.println("Egységár: " + egysegar + " Ft/kg");
            }
        }

        //Vásárlók
        NodeList vasarloList = doc.getElementsByTagName("Vásárló");

        for (int i = 0; i < vasarloList.getLength(); i++) {

            Node node = vasarloList.item(i);

            System.out.println("\nAktuális elem: " + node.getNodeName());
            if (node.getNodeType() == Node.ELEMENT_NODE) {

                Element elem = (Element) node;

                String vasarloId = elem.getAttribute("vásárló_id");
                String nev = getText(elem, "név");
                String email = getText(elem, "email");

                System.out.println("Vásárló azonosító: " + vasarloId);
                System.out.println("Név: " + nev);
                System.out.println("E-mail cím: " + email);

                //telefonszám többértékű, az összes előfordulást összefűzzük
                System.out.println("Telefonszám: " + getAllText(elem, "telefonszám"));

                //lakcím összetett: először element-ként kérjük le, utána az ő gyerekeit olvassuk
                Element lakcim = (Element) elem.getElementsByTagName("lakcím").item(0);
                if (lakcim != null) {
                    String irsz = getText(lakcim, "irányítószám");
                    String telepules = getText(lakcim, "település");
                    String utca = getText(lakcim, "utca_házszám");
                    System.out.println("Lakcím: " + irsz + " " + telepules + ", " + utca);
                }
            }
        }

        //Mentés fájlba
        //a beolvasott DOM-fát a Transformer segítségével új XML fájlba írjuk
        saveToFile(doc, "src/OP9WRO/domparse/hu/OP9WROXMLout.xml");
    }

    //visszaadja az elem adott nevű első gyerekének szöveges tartalmát, széleit levágva, ha nincs akkor üres szöveg
    public static String getText(Element elem, String tagName) {
        Node node = elem.getElementsByTagName(tagName).item(0);
        return node != null ? node.getTextContent().trim() : "";
    }

    //többértékű tulajdonsághoz: az adott nevű összes elem szövegét vesszővel elválasztva fűzi össze
    public static String getAllText(Element elem, String tagName) {
        NodeList list = elem.getElementsByTagName(tagName);
        String eredmeny = "";
        for (int j = 0; j < list.getLength(); j++) {
            eredmeny += list.item(j).getTextContent().trim();
            if (j < list.getLength() - 1) {
                eredmeny += ", ";
            }
        }
        return eredmeny;
    }

    //kiírja egy Termelő elem elérhetőség gyerekelemének tartalmát
    private static void printElerhetoseg(Element szulo) {

        //az összetett elemet először element-ként kérjük le, utána a gyerekeit olvassuk
        Element elerhetoseg = (Element) szulo.getElementsByTagName("elérhetőség").item(0);
        if (elerhetoseg == null) {
            return;
        }

        System.out.println("Telefonszám: " + getText(elerhetoseg, "telefonszám"));
        System.out.println("E-mail cím: " + getText(elerhetoseg, "email"));
    }

    //rekurzívan törli a szóközt/sortörést, enélkül üres sorok jelennének meg a kimenetbe
    private static void removeWhitespaceNodes(Node node) {
        NodeList children = node.getChildNodes();

        //visszafelé haladunk, mert törléskor a lista indexei elcsúsznak
        for (int i = children.getLength() - 1; i >= 0; i--) {
            Node child = children.item(i);
            if (child.getNodeType() == Node.TEXT_NODE && child.getTextContent().trim().isEmpty()) {
                node.removeChild(child);
            } else if (child.getNodeType() == Node.ELEMENT_NODE) {
                removeWhitespaceNodes(child);
            }
        }
    }

    //a teljes dokumentumot kiírja fájlba
    private static void saveToFile(Document doc, String fileName) throws TransformerException, IOException {

        //eredeti behúzás eltávolítása
        removeWhitespaceNodes(doc.getDocumentElement());

        //DOM-fa XML-é alakítása
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();

        //4 szóközzel kimenet
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

        //xml deklaráció kézzel
        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");

        //try-with-resources a végén automatikusan lezárja a fájlt
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8)) {
            //a sorvég a rendszerét követi (Windowson \r\n)
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>" + System.lineSeparator());

            //dokumentum legfelső csomópontjai egyenként külön sorba
            NodeList topLevel = doc.getChildNodes();
            for (int i = 0; i < topLevel.getLength(); i++) {
                transformer.transform(new DOMSource(topLevel.item(i)), new StreamResult(writer));
            }
        }

        System.out.println("\nA dokumentum mentve: " + fileName);
    }
}
