package com.example.shop.contract;

import static org.assertj.core.api.Assertions.assertThat;

import tools.jackson.databind.JsonNode;

/** Phản hồi HTTP đã đọc xong, kèm vài câu kiểm tra hay dùng để test đọc gọn hơn. */
record ApiResponse(int status, String contentType, String location, JsonNode body) {

    ApiResponse expectStatus(int expected) {
        assertThat(status).as("HTTP status, body: %s", body).isEqualTo(expected);
        return this;
    }

    /** Lỗi phải đúng status, đúng mã, và đủ trường theo RFC 9457. */
    ApiResponse expectProblem(int expectedStatus, String expectedCode) {
        expectStatus(expectedStatus);
        assertThat(text("code")).as("mã lỗi, body: %s", body).isEqualTo(expectedCode);
        assertThat(contentType).startsWith("application/problem+json");
        assertThat(text("type")).as("trường type").isNotBlank();
        assertThat(number("status")).isEqualTo(expectedStatus);
        assertThat(text("title")).isNotBlank();
        assertThat(text("detail")).isNotBlank();
        return this;
    }

    String text(String field) {
        JsonNode value = body.path(field);
        return value.isMissingNode() || value.isNull() ? null : value.asString();
    }

    long number(String field) {
        assertThat(body.has(field)).as("có trường '%s' trong %s", field, body).isTrue();
        return body.get(field).asLong();
    }

    JsonNode items() {
        return body.path("items");
    }

    JsonNode lines() {
        return body.path("lines");
    }
}
