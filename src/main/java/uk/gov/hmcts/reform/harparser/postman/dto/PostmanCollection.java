package uk.gov.hmcts.reform.harparser.postman.dto;

import java.util.List;

public record PostmanCollection(
    PostmanInfo info,
    List<PostmanItem> item
) {}
