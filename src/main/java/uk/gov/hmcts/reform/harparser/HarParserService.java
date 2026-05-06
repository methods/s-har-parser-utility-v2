package uk.gov.hmcts.reform.harparser;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import uk.gov.hmcts.reform.harparser.postman.PostmanGeneratorService;
import uk.gov.hmcts.reform.harparser.postman.dto.PostmanItem;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


@Service
public final class HarParserService {

    private final ObjectMapper mapper = new ObjectMapper();

    private final PostmanGeneratorService generatorService;

    public HarParserService(PostmanGeneratorService generatorService) {
        this.generatorService = generatorService;
    }

    private static final String POST_DATA_FIELD = "postData";

    /**
     * Streams through a HAR file and extracts POST requests.
     *
     * @param inputFile      The source HAR file.
     * @param outputFile     The output of HAR file after transformations
     * @param urlFilter      Optional string to filter URLs (null for no filter).
     * @throws IOException   If the file cannot be read.
     */
    public void parsePostRequests(File inputFile, File outputFile, String urlFilter) throws IOException {

        JsonFactory factory = mapper.getFactory();

        // Open the file as a Stream using JsonParser (the streaming cursor) to walk through the file
        try (JsonParser parser = factory.createParser(inputFile)) {

            // Use the outputFile passed from the command-line
            generatorService.startCollection(outputFile);

            while(parser.nextToken() != null) {

                String fieldName = parser.currentName();

                // Look for the start of a "request" object
                if ("request".equals(fieldName) && parser.currentToken() == JsonToken.FIELD_NAME) {

                    parser.nextToken();
                    // Instead of manually checking "method", use Jackson .readTree + "cast" JsonNode
                    JsonNode tempRequest = (JsonNode) mapper.readTree(parser);

                    String method = tempRequest.get("method").asText();
                    String url = tempRequest.get("url").asText();

                    if ("POST".equalsIgnoreCase(method) && (urlFilter == null || url.contains(urlFilter))) {

                        // --- SAFETY CHECK to extract body safely ---
                        String postBody = "";
                        if (tempRequest.has(POST_DATA_FIELD) && tempRequest.get(POST_DATA_FIELD).has("text")) {
                            postBody = tempRequest.get(POST_DATA_FIELD).get("text").asText();
                        }

                        // --- THE HEADER LOOP ---
                        // Extract Headers into a Map
                        Map<String, String> headerMap = new HashMap<>();
                        if (tempRequest.has("headers")) {
                            tempRequest.get("headers").forEach(header -> headerMap.put(header.get("name").asText(), header.get("value").asText())
                            );

                        }

                        // Create our DTO and add it to our list
                        HarEntry entry = new HarEntry(
                          url,
                          headerMap,
                          postBody
                        );

                        PostmanItem item = generatorService.createPostmanItem(entry);
                        generatorService.writeItem(item);

                    }
                }
            }
            generatorService.finishCollection();
        }
    }

}


