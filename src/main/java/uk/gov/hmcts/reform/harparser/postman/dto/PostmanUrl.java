package uk.gov.hmcts.reform.harparser.postman.dto;

import java.util.List;

public record PostmanUrl(
    String raw,
    List<String> host,
    List<String> path
) {
}
