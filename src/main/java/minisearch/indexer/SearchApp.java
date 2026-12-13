package minisearch.indexer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

// import minisearch.indexer.DocIndex;

public class SearchApp {

    public static void main(String[] args){
        System.out.println("Run application");
        DocIndex docIndex = new DocIndex();

        String pthStr = "/Users/fm/Projects/search-engine/src/main/resources/ag_news.jsonl";

        Reader reader = new Reader();
        List<JsonNode> documents = reader.readFolder(pthStr);

        for (JsonNode document: documents) {
            docIndex.addDocument(document);
        }

        //docIndex.printStats();


        List<String> terms = new ArrayList<String>(List.of( "lindth", "killer"));
        docIndex.findTerms(terms);

    }
}