package com.gustavo.challenge.application.shared;

import java.util.Collections;
import java.util.List;

public class Paginator {

    public static <T> PageResult<T> paginate(List<T> list, int page, int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Page deve ser maior que 0");
        }

        int totalElements = list.size();
        int fromIndex = page * size;
        if (fromIndex >= totalElements) {
            return new PageResult<>(Collections.emptyList(), page, size, totalElements);
        }

        int toIndex = Math.min(fromIndex + size, totalElements);
        List<T> content = list.subList(fromIndex, toIndex);

        return new PageResult<>(content, page, size, totalElements);
    }

    public record PageResult<T>(
            List<T> content,
            int page,
            int size,
            int totalElements) {
        public int totalPages() {
            return (int) Math.ceil((double) totalElements / size);
        }

        public boolean hasNext() {
            return page < totalPages() - 1;
        }

        public boolean hasPrevious() {
            return page > 0;
        }
    }
}
