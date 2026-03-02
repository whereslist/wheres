package com.wheres.api.feed.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.feed.application.context.FeedContextBuilder;
import com.wheres.api.feed.application.source.FeedSource;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.FeedContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Builds the social feed for the current authenticated user.
 * <p>
 * Collects items from all registered {@link FeedSource} beans (OCP: adding a new
 * source only requires a new {@code @Component}, no changes here), merges them in
 * memory sorted by {@code createdAt DESC}, and returns the requested page.
 * </p>
 * <p>
 * Pagination strategy: overfetch — each source is asked for {@code (page+1)*size}
 * items so that after merging and sorting the correct page can be sliced out.
 * </p>
 */
@Service
public class GetFeedUseCase {

    private final List<FeedSource> feedSources;
    private final FeedContextBuilder contextBuilder;
    private final AccountGateway accountGateway;

    public GetFeedUseCase(List<FeedSource> feedSources,
                          FeedContextBuilder contextBuilder,
                          AccountGateway accountGateway) {
        this.feedSources = feedSources;
        this.contextBuilder = contextBuilder;
        this.accountGateway = accountGateway;
    }

    public Page<FeedItem> execute(int page, int size) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        FeedContext context = contextBuilder.build(accountId);
        if (context.isEmpty()) {
            return Page.empty(PageRequest.of(page, size));
        }

        int limit = (page + 1) * size;

        List<FeedItem> merged = feedSources.stream()
                .flatMap(source -> source.getItems(context, limit).stream())
                .filter(item -> item.getCreatedAt() != null)
                .sorted(Comparator.comparing(FeedItem::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        int from = page * size;
        if (from >= merged.size()) {
            return Page.empty(PageRequest.of(page, size));
        }
        int to = Math.min(from + size, merged.size());
        return new PageImpl<>(merged.subList(from, to), PageRequest.of(page, size), merged.size());
    }
}
