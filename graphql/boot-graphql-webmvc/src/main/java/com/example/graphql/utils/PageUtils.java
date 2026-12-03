package com.example.graphql.utils;

import com.example.graphql.model.query.FindQuery;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.query.ScrollSubrange;

public final class PageUtils {

    public static final int DEFAULT_SCROLL_PAGE_SIZE = 20;

    public static ScrollPosition resolveScrollPosition(ScrollSubrange subrange) {
        return subrange.position().orElse(ScrollPosition.offset());
    }

    public static int resolveScrollCount(ScrollSubrange subrange) {
        return subrange.count().orElse(DEFAULT_SCROLL_PAGE_SIZE);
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
