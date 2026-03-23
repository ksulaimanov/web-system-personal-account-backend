package kg.nurtelecom.web_system_personal_account.profile.payload.response;

import java.util.List;

public record PageResponse<T>(
        List<T> items,
        long totalElements,
        int totalPages,
        int currentPage,
        int pageSize,
        boolean isLastPage
) {
}
