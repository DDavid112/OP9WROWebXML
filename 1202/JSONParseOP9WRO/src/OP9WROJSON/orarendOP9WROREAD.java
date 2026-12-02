import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONparser;
import java.io.FileReader;

public class JsonReadOP9WRO{
    JSONParser parser = new JSONParser();
    try (FileReader reader = new FileReader("orarendOP9WRO.json")) {

        JSONObject obj = (JSONObject) parser.parse(reader);
        String nev = (String) obj.get("orarend");

    } catch (Exception e) {
        e.printStackTrace();
    }

    System.out.printl(nev);
}

