package com.enterprise.framework.rest.api;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link PageResponse}.
 */
class PageResponseTest {

    @Test
    void calculatesTotalPages() {
        PageResponse<String> page = PageResponse.of(List.of("a", "b"), 0, 2, 5);
        assertThat(page.content()).containsExactly("a", "b");
        assertThat(page.totalElements()).isEqualTo(5);
        assertThat(page.totalPages()).isEqualTo(3);
    }
}
