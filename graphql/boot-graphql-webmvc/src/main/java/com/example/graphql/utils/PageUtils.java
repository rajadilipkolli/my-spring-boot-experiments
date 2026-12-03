package com.example.graphql.utils;

import com.example.graphql.model.query.FindQuery;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.LongSupplier;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Window;
import org.springframework.graphql.data.pagination.Subrange;
import org.springframework.graphql.data.query.ScrollSubrange;

public final class PageUtils {

    public static final int DEFAULT_SCROLL_PAGE_SIZE = 20;

    public static <T> Window<T> scroll(
            Subrange<ScrollPosition> subrange,
            BiFunction<ScrollPosition, Integer, Window<T>> fetch,
            LongSupplier totalCount) {
        int count = resolveScrollCount(subrange);
        if (!subrange.forward() && subrange.position().isEmpty()) {
            long start = Math.max(0, totalCount.getAsLong() - count);
            return fetch.apply(start == 0 ? ScrollPosition.offset() : ScrollPosition.offset(start - 1), count);
        }

        // Resolve the requested count before Spring adjusts the offset and clips the window.
        var normalized = ScrollSubrange.create(subrange.position().orElse(null), count, subrange.forward());
        int windowSize = normalized.count().orElseThrow();
        if (windowSize == 0) {
            return Window.from(List.of(), ScrollPosition.offset().positionFunction());
        }
        return fetch.apply(resolveScrollPosition(normalized), windowSize);
    }

    private static ScrollPosition resolveScrollPosition(ScrollSubrange subrange) {
        return subrange.position().orElse(ScrollPosition.offset());
    }

    public static int resolveScrollCount(Subrange<ScrollPosition> subrange) {
        int count = subrange.count().orElse(DEFAULT_SCROLL_PAGE_SIZE);
        if (count < 1 || count > 1000) {
            throw new IllegalArgumentException("Page size must be between 1 and 1000, got: " + count);
        }
        return count;
    }

    public static Pageable createPageable(FindQuery findQuery) {
        int pageNo = Math.max(findQuery.pageNo() - 1, 0);
        int pageSize = findQuery.pageSize();
        if (pageSize < 1 || pageSize > 1000) {
            throw new IllegalArgumentException("Page size must be between 1 and 1000, got: " + pageSize);
        }
        Sort sort = Sort.by(
                findQuery.sortDir().equalsIgnoreCase(Sort.Direction.ASC.name())
                        ? Sort.Order.asc(findQuery.sortBy())
                        : Sort.Order.desc(findQuery.sortBy()));
        return PageRequest.of(pageNo, pageSize, sort);
    }

    private PageUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
