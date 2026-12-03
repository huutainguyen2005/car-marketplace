package com.carmarketplace.common.response;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ApiResponseTest {

    @Test
    void okResponseIncludesSuccessDataAndTimestamp() {
        ApiResponse<String> response = ApiResponse.ok("Loaded", "value");

        assertThat(response.success()).isTrue();
        assertThat(response.message()).isEqualTo("Loaded");
        assertThat(response.data()).isEqualTo("value");
        assertThat(response.errors()).isNull();
        assertThat(response.timestamp()).isNotNull();
    }

    @Test
    void errorResponseIncludesFieldErrors() {
        ApiResponse<Void> response = ApiResponse.error("Validation failed", Map.of("price", "Must be positive"));

        assertThat(response.success()).isFalse();
        assertThat(response.message()).isEqualTo("Validation failed");
        assertThat(response.errors()).containsEntry("price", "Must be positive");
        assertThat(response.timestamp()).isNotNull();
    }

    @Test
    void pageResponseMapsSpringPageMetadata() {
        var page = new PageImpl<>(List.of("a", "b"), PageRequest.of(0, 2), 5);
        PageResponse<String> response = PageResponse.from(page);

        assertThat(response.items()).containsExactly("a", "b");
        assertThat(response.page()).isZero();
        assertThat(response.size()).isEqualTo(2);
        assertThat(response.totalElements()).isEqualTo(5);
        assertThat(response.totalPages()).isEqualTo(3);
        assertThat(response.hasNext()).isTrue();
        assertThat(response.hasPrevious()).isFalse();
    }
}

