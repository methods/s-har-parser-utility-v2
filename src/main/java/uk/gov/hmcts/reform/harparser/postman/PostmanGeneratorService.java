package uk.gov.hmcts.reform.harparser.postman;


import com.fasterxml.jackson.core.JsonEncoding;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import uk.gov.hmcts.reform.harparser.HarEntry;
import uk.gov.hmcts.reform.harparser.postman.dto.*;


import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public final class PostmanGeneratorService{

    private com.fasterxml.jackson.core.JsonGenerator jsonGenerator;
    private final ObjectMapper mapper = new ObjectMapper();

    public void startCollection(File outputFile) throws java.io.IOException
    {
        // 1. Initialize the jsonGenerator
        this.jsonGenerator = mapper.getFactory().createGenerator(outputFile, JsonEncoding.UTF8);

        // 2. Write the start of the JSON "{"
        jsonGenerator.writeStartObject();

        // 3. Write the info block: "info": { "name": "HAR Export" }\
        jsonGenerator.writeObjectFieldStart("info");
        jsonGenerator.writeStringField("name", "HAR Export");
        jsonGenerator.writeStringField("schema", "https://schema.getpostman.com/json/collection/v2.1.0/collection.json");
        jsonGenerator.writeEndObject(); // closes the "info" object

        // 4. Write the start of the item array: "item": [
        jsonGenerator.writeArrayFieldStart("item");

    }

    public void writeItem(PostmanItem item) throws IOException {

        mapper.writeValue(this.jsonGenerator, item);
    }


    public void finishCollection() throws IOException {
        jsonGenerator.writeEndArray();
        jsonGenerator.writeEndObject();
        jsonGenerator.close();
    }


    public PostmanItem createPostmanItem(HarEntry entry) {
        // 1. Get name
        String name = generateRequestName(entry.url());

        // 2. Get Headers
        List<PostmanHeader> headers = mapHeaders(entry.headers());

        // 3. Get the URL object
        PostmanUrl url = mapUrl(entry.url());

        // 4. Handle the body
        PostmanBody body = (entry.body() != null && !entry.body().isEmpty())
            ? new PostmanBody("raw", entry.body())
            : null;

        // 5. Create the request
        PostmanRequest request = new PostmanRequest("POST", headers, url, body);

        // 6. Return the Item
        return new PostmanItem(name, request);

    }

    // ==========================================================================
    // Helper methods
    // ==========================================================================

    // Header Transformation
    private List<PostmanHeader> mapHeaders(Map<String, String> harHeaders) {
        if (harHeaders == null) return List.of();

        return harHeaders.entrySet().stream()
            .map(entry -> new PostmanHeader(
                entry.getKey(),
                entry.getValue()))
            .toList();

    }

    // URL Transformation
    private PostmanUrl mapUrl(String rawUrl){

        try {
            // takes given url and formats it to fit the java.net.URI class
            java.net.URI uri = new java.net.URI(rawUrl);

            // Extract and split the host (by dots)
            List<String> host =  uri.getHost() != null ? Arrays.asList(uri.getHost().split("\\.")): List.of();

            // Extract and split the Path (by slashes)
            List<String> path = Arrays.stream(uri.getPath().split("/"))
                .filter(s -> !s.isEmpty()) // filter empty string @ index 0 out
                .toList();

            return new PostmanUrl(rawUrl, host, path);

        } catch (java.net.URISyntaxException e) {

            // Fallback values
            return new PostmanUrl(rawUrl, List.of(), List.of());
        }

    }

    // Request Naming: input/output: raw url -> returns the assembled request name
    private String generateRequestName(String rawUrl) {

        try {
            // takes given url and formats it to fit the java.net.URI class
            java.net.URI uri= new java.net.URI(rawUrl);

            // Extract and split by slashes
            return Arrays.stream(uri.getPath().split("/"))
                // ---  FILTER STEPS ---
                .filter(s -> !s.isEmpty())
                .filter(s -> !s.matches("v\\d+"))
                .filter(s -> !s.matches("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}"))
                // ---  SANITIZATION STEPS ---
                .map(s -> s.replaceAll("\\..*", ""))   // "login.json" -> "login"
                .map(s -> s.replace("-", " "))         // "user-profile" -> "user profile"
                .map(s -> s.replace("_", " "))         // "last_name" -> "last name"
                // ------------------------------
                .map(this::capitalize)
                .collect(Collectors.joining(" "));

        } catch (java.net.URISyntaxException | NullPointerException e) {

            return "Untitled Request";
        }
    }

    // Helper
    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0,1).toUpperCase() + s.substring(1);
    }
}
