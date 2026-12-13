package minisearch.indexer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;


public class Reader {

    public Reader() {

    }

    public List<JsonNode> readFolder(String dataPath) {
        ObjectMapper mapper = new ObjectMapper();
        Path pth = Path.of(dataPath);

        List<String> dataLines = new ArrayList<>();
        List<JsonNode> documents = new ArrayList<>();


        try {
            dataLines = Files.readAllLines(pth);
            System.out.println("Read documents: " + dataLines.size());
        } catch (IOException e) {
            e.printStackTrace();
        }

        for (String jsonString : dataLines) {
            try {
                JsonNode rootNode = mapper.readTree(jsonString);
                documents.add(rootNode);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return documents;

    }

}
