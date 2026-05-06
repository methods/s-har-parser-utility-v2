package uk.gov.hmcts.reform.harparser;

import java.util.Map;

/**
 * Represents a simplified HTTP POST request extracted from a HAR file.
 */
public record HarEntry (

    String url,

    Map<String, String> headers,

    String body // comes from postData.text
) {}
