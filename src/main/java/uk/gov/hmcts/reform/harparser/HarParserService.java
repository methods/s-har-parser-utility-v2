package uk.gov.hmcts.reform.harparser;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public final class HarParserService {

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Streams through a HAR file and extracts POST requests.
     *
     * @param file      The source HAR file.
     * @param urlFilter Optional string to filter URLs (null for no filter).
     * @return A list of extracted HarEntry objects.
     * @throws IOException If the file cannot be read.
     */
    public List<HarEntry> parsePostRequests(File file, String urlFilter) throws IOException {

        List<HarEntry> postEntries = new ArrayList<>();
        JsonFactory factory = mapper.getFactory();

        // Open the file as a Stream (using try-with-resources to close it automatically)
        try (JsonParser parser = factory.createParser(file)) {

            while(parser.nextToken() != null) {
                // Save the currentName/value to the variable 'fieldName'
                String fieldName = parser.getCurrentName();

                // Look for the start of a "request" object
                if ("request".equals(fieldName) && parser.currentToken() == JsonToken.FIELD_NAME) {
                    parser.nextToken(); // Move to actual start of the object {

                    // Instead of manually checking "method", map JUST this request into a temporary Tree
                    // We need to "cast" JsonNode as type as .readTree returns TreeNode which is grandparent but we
                    // want JsonNode methods .asText()
                    JsonNode tempRequest = (JsonNode) mapper.readTree(parser);
                    String method = tempRequest.get("method").asText();
                    String url = tempRequest.get("url").asText();

                    // Logic: Only process if it's a POST AND (No filter OR URL matches filter)
                    if ("POST".equalsIgnoreCase(method) && (urlFilter == null || url.contains(urlFilter))) {

                        // --- SAFETY CHECK to extract body safely ---
                        String postBody = "";
                        if (tempRequest.has("postData") && tempRequest.get("postData").has("text")) {
                            postBody = tempRequest.get("postData").get("text").asText();
                        }

                        // --- THE HEADER LOOP ---
                        // Extract Headers into a Map
                        Map<String, String> headerMap = new HashMap<>();
                        tempRequest.get("headers").forEach(header -> {
                            headerMap.put(header.get("name").asText(), header.get("value").asText());
                        });

                        // Create our DTO and add it to our list
                        HarEntry entry = new HarEntry(
                          url,
                          headerMap,
                          postBody
                        );
                        postEntries.add(entry);

                    }


                    }
                }
            }
        return postEntries;
    }


}


