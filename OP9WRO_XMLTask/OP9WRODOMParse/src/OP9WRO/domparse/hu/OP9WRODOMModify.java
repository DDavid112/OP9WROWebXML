package OP9WRO.domparse.hu;

import java.io.File;
import java.io.IOException;

//getText() a DOMRead-ből, idkeres() a DOMQuery-ből statikus importtal
import static OP9WRO.domparse.hu.OP9WRODOMRead.getText;
import static OP9WRO.domparse.hu.OP9WRODOMQuery.idkeres;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

//a módosítások csak a memóriában lévő DOM-fán történnek, az eredeti xml file nem változik
public class OP9WRODOMModify {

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

        //gyerekelem szövegének átírása
        System.out.println("a.) Az r_01 raktár hűtőinek számának módosítása:");
        hutokModositasa(doc, "r_01", 5);

        //érték módosítása és a tőle függő érték újraszámolása
        System.out.println("\nb.) A va_03 vásárlás egységárának módosítása:");
        egysegarModositasa(doc, "va_03", 750);

        //többértékű tulajdonság egy értékének módosítása
        System.out.println("\nc.) A vo_01 vásárló második telefonszámának módosítása:");
        telefonszamModositasa(doc, "vo_01", "+36 30 257 7346", "+36 70 123 4567");

        //elem törlése
        System.out.println("\nd.) A va_02 vásárlás törlése:");
        vasarlasTorlese(doc, "va_02");
    }

    //hűtők számának módosítása
    private static void hutokModositasa(Document doc, String raktarID, int ujHutokSzama) {

        //raktár keresése azonosító alapján
        Element raktarElem = idkeres(doc, "Raktár", "raktár_id", raktarID);
        if (raktarElem == null) {
            System.out.println("Hiba: Nem található a raktár ID: " + raktarID);
            return;
        }

        //setTextContent() lecseréli az elem szövegét
        raktarElem.getElementsByTagName("hűtők_száma").item(0).setTextContent(String.valueOf(ujHutokSzama));

        System.out.println("Raktár: " + getText(raktarElem, "cím"));
        System.out.println("Hűtők száma: " + getText(raktarElem, "hűtők_száma"));
    }

    //egységár módosítása és fizetett összeg újraszámolása
    private static void egysegarModositasa(Document doc, String vasarlasID, int ujEgysegar) {

        Element vasarlasElem = idkeres(doc, "Vásárlás", "vásárlás_id", vasarlasID);
        if (vasarlasElem == null) {
            System.out.println("Hiba: Nem található a vásárlás ID: " + vasarlasID);
            return;
        }

        //új összeg = mennyiség * új egységár, hogy az adatok összhangban maradjanak
        int mennyiseg = Integer.parseInt(getText(vasarlasElem, "mennyiség_kg"));
        int ujOsszeg = mennyiseg * ujEgysegar;

        //mindkét gyerekelem átírása
        vasarlasElem.getElementsByTagName("egységár").item(0).setTextContent(String.valueOf(ujEgysegar));
        vasarlasElem.getElementsByTagName("fizetett_összeg").item(0).setTextContent(String.valueOf(ujOsszeg));

        System.out.println("Vásárlás: " + vasarlasID + ", Mennyiség: " + mennyiseg + " kg");
        System.out.println("Egységár: " + getText(vasarlasElem, "egységár") + " Ft/kg");
        System.out.println("Fizetett összeg: " + getText(vasarlasElem, "fizetett_összeg") + " Ft");
    }

    //telefonszám módosítása
    private static void telefonszamModositasa(Document doc, String vasarloID, String regiSzam, String ujSzam) {

        Element vasarloElem = idkeres(doc, "Vásárló", "vásárló_id", vasarloID);
        if (vasarloElem == null) {
            System.out.println("Hiba: Nem található a vásárló ID: " + vasarloID);
            return;
        }

        System.out.println("Vásárló: " + getText(vasarloElem, "név"));

        //többértékű, ezért nem elég az első (a getText() azt adná vissza):
        //az összesen végigmegyünk, és azt írjuk át, amelyik a régi számmal egyezik
        NodeList telefonList = vasarloElem.getElementsByTagName("telefonszám");
        boolean talalt = false;
        for (int i = 0; i < telefonList.getLength(); i++) {
            Node telefon = telefonList.item(i);
            if (telefon.getTextContent().trim().equals(regiSzam)) {
                telefon.setTextContent(ujSzam);
                talalt = true;
                break;
            }
        }

        if (!talalt) {
            System.out.println("Hiba: A vásárlónak nincs ilyen telefonszáma: " + regiSzam);
            return;
        }

        System.out.println("Telefonszám(ok): " + telefonszamok(vasarloElem));
    }

    //vásárlás törlése
    private static void vasarlasTorlese(Document doc, String vasarlasID) {

        Element vasarlasElem = idkeres(doc, "Vásárlás", "vásárlás_id", vasarlasID);
        if (vasarlasElem == null) {
            System.out.println("Hiba: Nem található a vásárlás ID: " + vasarlasID);
            return;
        }

        //elemet csak a szülője tud törölni, ezért a getParentNode()-on hívjuk a removeChild()-ot
        vasarlasElem.getParentNode().removeChild(vasarlasElem);

        System.out.println("A vásárlás sikeresen törölve");
    }

    //egy vásárló összes telefonszáma vesszővel elválasztva
    private static String telefonszamok(Element vasarloElem) {
        NodeList lista = vasarloElem.getElementsByTagName("telefonszám");
        String eredmeny = "";
        for (int i = 0; i < lista.getLength(); i++) {
            if (i > 0) {
                eredmeny += ", "; //vessző csak a második számtól
            }
            eredmeny += lista.item(i).getTextContent().trim();
        }
        return eredmeny;
    }
}
