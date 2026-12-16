package com.skylineground.shared.pagination;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PageResponseMapperTest {

    private final PageResponseMapper mapper = new PageResponseMapper();

    @Test
    void shouldConvertPageToResponse() {
        List<String> content = List.of("Alice", "Bob");

        Page<String> page = new PageImpl<>(
                content,
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "name")),
                2
        );

        PageResponse<String> result = mapper.toResponse(
                page,
                value -> value
        );

        assertThat(result.content()).containsExactly("Alice", "Bob");
        assertThat(result.page()).isZero();
        assertThat(result.size()).isEqualTo(10);
        assertThat(result.totalElements()).isEqualTo(2);
        assertThat(result.totalPages()).isEqualTo(1);
        assertThat(result.first()).isTrue();
        assertThat(result.last()).isTrue();
    }

    @Test
    void shouldMapPageContent() {
        List<String> content = List.of("Alice", "Bob");

        Page<String> page = new PageImpl<>(
                content,
                PageRequest.of(0, 10),
                2
        );

        PageResponse<Integer> result = mapper.toResponse(
                page,
                String::length
        );

        assertThat(result.content()).containsExactly(5, 3);
    }

    @Test
    void shouldHandleEmptyPage() {
        Page<String> page = Page.empty(PageRequest.of(0, 10));

        PageResponse<String> result = mapper.toResponse(
                page,
                value -> value
        );

        assertThat(result.content()).isEmpty();
        assertThat(result.page()).isZero();
        assertThat(result.size()).isEqualTo(10);
        assertThat(result.totalElements()).isZero();
        assertThat(result.totalPages()).isZero();
        assertThat(result.first()).isTrue();
        assertThat(result.last()).isTrue();
    }
}
