package com.senox.ott.engagement;

import com.senox.ott.catalog.ContentTitle;
import com.senox.ott.catalog.ContentTitleRepository;
import com.senox.ott.common.ApiException;
import com.senox.ott.common.ApiResponse;
import com.senox.ott.config.SecurityUser;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/engagement")
public class EngagementController {

    private final WatchlistRepository watchlistRepository;
    private final ContentRatingRepository ratingRepository;
    private final ContentTitleRepository contentRepository;

    public EngagementController(WatchlistRepository watchlistRepository,
                                ContentRatingRepository ratingRepository,
                                ContentTitleRepository contentRepository) {
        this.watchlistRepository = watchlistRepository;
        this.ratingRepository = ratingRepository;
        this.contentRepository = contentRepository;
    }

    public record RateRequest(int rating, boolean liked, String reviewText) {}

    @GetMapping("/watchlist")
    public ApiResponse<List<ContentTitle>> getWatchlist(@AuthenticationPrincipal SecurityUser principal) {
        List<Long> ids = watchlistRepository.findByUserIdOrderByCreatedAtDesc(principal.userId())
                .stream().map(WatchlistItem::getContentTitleId).toList();
        return ApiResponse.ok(contentRepository.findAllById(ids));
    }

    @PostMapping("/watchlist/{contentId}")
    public ApiResponse<Map<String, Object>> toggleWatchlist(@AuthenticationPrincipal SecurityUser principal,
                                                            @PathVariable Long contentId) {
        var existing = watchlistRepository.findByUserIdAndContentTitleId(principal.userId(), contentId);
        if (existing.isPresent()) {
            watchlistRepository.delete(existing.get());
            return ApiResponse.ok(Map.of("inWatchlist", false));
        }
        WatchlistItem item = new WatchlistItem();
        item.setUserId(principal.userId());
        item.setContentTitleId(contentId);
        watchlistRepository.save(item);
        return ApiResponse.ok(Map.of("inWatchlist", true));
    }

    @GetMapping("/reviews/{contentId}")
    public ApiResponse<List<ContentRating>> getReviews(@PathVariable Long contentId) {
        return ApiResponse.ok(ratingRepository.findByContentTitleIdOrderByUpdatedAtDesc(contentId));
    }

    @PostMapping("/rate/{contentId}")
    @Transactional
    public ApiResponse<ContentRating> rateContent(@AuthenticationPrincipal SecurityUser principal,
                                                  @PathVariable Long contentId,
                                                  @RequestBody RateRequest req) {
        if (req.rating() < 1 || req.rating() > 5) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Rating must be between 1 and 5");
        }
        ContentTitle title = contentRepository.findById(contentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Content not found"));

        ContentRating cr = ratingRepository.findByUserIdAndContentTitleId(principal.userId(), contentId)
                .orElseGet(ContentRating::new);
        cr.setUserId(principal.userId());
        cr.setContentTitleId(contentId);
        cr.setRating(req.rating());
        cr.setLiked(req.liked());
        cr.setReviewText(req.reviewText());
        ContentRating saved = ratingRepository.save(cr);

        List<ContentRating> all = ratingRepository.findByContentTitleIdOrderByUpdatedAtDesc(contentId);
        double avg = all.stream().mapToInt(ContentRating::getRating).average().orElse(0.0);
        title.setAvgRating(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
        title.setRatingCount(all.size());
        contentRepository.save(title);

        return ApiResponse.ok("Rating saved", saved);
    }
}
