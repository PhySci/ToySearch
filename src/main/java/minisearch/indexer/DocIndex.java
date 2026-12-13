package minisearch.indexer;

import com.fasterxml.jackson.databind.JsonNode;
import minisearch.core.DocScore;
import minisearch.core.Document;
import minisearch.core.Index;
import minisearch.core.Tokenizer;

import java.util.*;


record IndexSearchResult(String documentId, Float score) {}

public class DocIndex {

    final private Index titleIndex;
    final private Index descriptionIndex;
    final private Tokenizer tokenizer;
    private Integer docNumber = 0;
    private Map<String, Document>  docStorage;

    public DocIndex() {
        this.titleIndex = new Index();
        this.descriptionIndex = new Index();
        this.tokenizer =  new Tokenizer();
        this.docStorage = new HashMap<>();
    }

    public Integer genTitleTokensNumber() {
        return this.titleIndex.getNTerms();
    }

    public Integer getDescriptionTokensNumber() {
        return this.descriptionIndex.getNTerms();
    }

    public Integer getDocumentsAmount()  {
        return this.docNumber;
    }

    public void addDocument(JsonNode document) {
        String docId = UUID.randomUUID().toString();
        String title = document.get("title").asText();
        String description = document.get("description").asText();
        this.docStorage.put(docId, new Document(docId, title, description));

        List<String> title_tokens = tokenizer.apply(title);
        this.titleIndex.addDocument(docId, title_tokens);

        List<String> description_tokens = tokenizer.apply(description);
        this.descriptionIndex.addDocument(docId, description_tokens);

        this.docNumber++;
    }

    public void printStats() {
        System.out.println("----------------------");
        System.out.println("Number of documents: " + this.getDocumentsAmount());
        System.out.println("Number of title tokens:" + this.genTitleTokensNumber());
        System.out.println("Number of description tokens: " + this.getDescriptionTokensNumber());
    }

    public void findTerms(List<String> terms) {
        final Map<String, Float> descriptionDocs = this.descriptionIndex.findTerms(terms);
        final Map<String, Float> titleDocs = this.titleIndex.findTerms(terms);

        Document document;

        // теперь надо пройтись по двух результатам и объединить их
        Set<String> docIds = new HashSet<>();
        docIds.addAll(descriptionDocs.keySet());
        docIds.addAll(titleDocs.keySet());

        List<DocScore> foundDocs = new ArrayList<DocScore>();

        for (String docId: docIds) {
            Float score = descriptionDocs.getOrDefault(docId, 0.0f) +
                    titleDocs.getOrDefault(docId, 0.0f);
            foundDocs.add(new DocScore(docId, score));
        }

        foundDocs = foundDocs.stream().sorted(Comparator.comparing(DocScore::score).reversed()).toList();

        for (DocScore docScore: foundDocs) {
            document = this.docStorage.get(docScore.documentId());
            System.out.println(document.getId());
            System.out.println(docScore.score());
            System.out.println(document.getTitle());
            System.out.println(document.getDescription());
            System.out.println("--------------------");
        }


    }

}