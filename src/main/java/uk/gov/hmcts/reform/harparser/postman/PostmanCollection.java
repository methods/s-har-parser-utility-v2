package uk.gov.hmcts.reform.harparser.postman;

import java.util.List;

public record PostmanCollection(
    PostmanInfo info,
    List<PostmanItem> item
) {}
