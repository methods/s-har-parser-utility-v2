package uk.gov.hmcts.reform.harparser.postman.dto;


import java.util.List;

public record PostmanRequest (

    String method,
    List<PostmanHeader> header,
    PostmanUrl url,
    PostmanBody body
) {}
