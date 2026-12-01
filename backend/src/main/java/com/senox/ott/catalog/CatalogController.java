package com.senox.ott.catalog;

import com.senox.ott.common.ApiException;
import com.senox.ott.common.ApiResponse;
import com.senox.ott.creator.CreatorProfile;
import com.senox.ott.creator.CreatorProfileRepository;
import com.senox.ott.user.AgeRating;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/v1/catalog")
public class CatalogController {

    private final ContentTitleRepository contentRepository;
    private final CategoryRepository categoryRepository;
    private final GenreRepository genreRepository;
    private final ContentLanguageRepository languageRepository;
    private final SeasonRepository seasonRepository;
    private final EpisodeRepository episodeRepository;
    private final SubtitleTrackRepository subtitleRepository;
    private final AudioTrackRepository audioRepository;
    private final CreatorProfileRepository creatorRepository;

    public CatalogController(ContentTitleRepository contentRepository,
                             CategoryRepository categoryRepository,
                             GenreRepository genreRepository,
                             ContentLanguageRepository languageRepository,
                             SeasonRepository seasonRepository,
                             EpisodeRepository episodeRepository,
                             SubtitleTrackRepository subtitleRepository,
                             AudioTrackRepository audioRepository,
                             CreatorProfileRepository creatorRepository) {
        this.contentRepository = contentRepository;
        this.categoryRepository = categoryRepository;
        this.genreRepository = genreRepository;
        this.languageRepository = languageRepository;
        this.seasonRepository = seasonRepository;
        this.episodeRepository = episodeRepository;
        this.subtitleRepository = subtitleRepository;
        this.audioRepository = audioRepository;
        this.creatorRepository = creatorRepository;
    }

    @GetMapping("/metadata")
    public ApiResponse<Map<String, Object>> metadata() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("categories", categoryRepository.findByActiveTrueOrderByDisplayOrderAsc());
        out.put("genres", genreRepository.findByActiveTrueOrderByNameAsc());
        out.put("languages", languageRepository.findByActiveTrueOrderByNameAsc());
        out.put("ageRatings", AgeRating.values());
        return ApiResponse.ok(out);
    }

    @GetMapping("/home")
    public ApiResponse<Map<String, Object>> homeFeed(
            @RequestParam(defaultValue = "IN") String territory,
            @RequestParam(defaultValue = "A") AgeRating maxAgeRating) {
        List<ContentTitle> published = filterVisible(contentRepository.findByStatusOrderByPublishedAtDesc("PUBLISHED"),
                territory, maxAgeRating);
        List<ContentTitle> featured = published.stream().filter(ContentTitle::isFeatured).limit(8).toList();
        List<ContentTitle> trending = published.stream()
                .sorted((a, b) -> Long.compare(b.getTotalViews(), a.getTotalViews()))
                .limit(12).toList();
        List<ContentTitle> popularSeries = published.stream()
                .filter(t -> "WEB_SERIES".equalsIgnoreCase(t.getContentType()))
                .limit(12).toList();
        List<ContentTitle> recentlyAdded = published.stream().limit(12).toList();

        Map<String, Object> feed = new LinkedHashMap<>();
        feed.put("featured", featured.isEmpty() ? recentlyAdded.stream().limit(5).toList() : featured);
        feed.put("trending", trending);
        feed.put("recentlyAdded", recentlyAdded);
        feed.put("popularSeries", popularSeries);
        feed.put("categories", categoryRepository.findByActiveTrueOrderByDisplayOrderAsc());
        feed.put("genres", genreRepository.findByActiveTrueOrderByNameAsc());
        feed.put("languages", languageRepository.findByActiveTrueOrderByNameAsc());
        return ApiResponse.ok(feed);
    }

    @GetMapping("/titles")
    public ApiResponse<List<ContentTitle>> searchTitles(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long genreId,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String contentType,
            @RequestParam(defaultValue = "IN") String territory,
            @RequestParam(defaultValue = "A") AgeRating maxAgeRating,
            @RequestParam(defaultValue = "newest") String sort) {
        List<ContentTitle> list = filterVisible(contentRepository.findByStatusOrderByPublishedAtDesc("PUBLISHED"),
                territory, maxAgeRating);

        String query = q == null ? "" : q.trim().toLowerCase();
        Map<Long, String> creatorNames = new HashMap<>();
        creatorRepository.findAll().forEach(c -> creatorNames.put(c.getId(), c.getChannelName().toLowerCase()));

        List<ContentTitle> filtered = list.stream()
                .filter(t -> categoryId == null || Objects.equals(t.getCategoryId(), categoryId))
                .filter(t -> genreId == null || Objects.equals(t.getGenreId(), genreId))
                .filter(t -> language == null || language.isBlank() || t.getPrimaryLanguageCode().equalsIgnoreCase(language))
                .filter(t -> contentType == null || contentType.isBlank() || t.getContentType().equalsIgnoreCase(contentType))
                .filter(t -> query.isEmpty()
                        || t.getTitle().toLowerCase().contains(query)
                        || (t.getDescription() != null && t.getDescription().toLowerCase().contains(query))
                        || (t.getTags() != null && t.getTags().toLowerCase().contains(query))
                        || creatorNames.getOrDefault(t.getCreatorId(), "").contains(query))
                .sorted((a, b) -> switch (sort) {
                    case "popular" -> Long.compare(b.getTotalViews(), a.getTotalViews());
                    case "rating" -> b.getAvgRating().compareTo(a.getAvgRating());
                    default -> {
                        Instant pa = a.getPublishedAt() == null ? a.getCreatedAt() : a.getPublishedAt();
                        Instant pb = b.getPublishedAt() == null ? b.getCreatedAt() : b.getPublishedAt();
                        yield pb.compareTo(pa);
                    }
                })
                .toList();

        return ApiResponse.ok(filtered);
    }

    @GetMapping("/titles/{id}")
    public ApiResponse<Map<String, Object>> titleDetails(@PathVariable Long id) {
        ContentTitle title = contentRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Title not found"));
        CreatorProfile creator = creatorRepository.findById(title.getCreatorId()).orElse(null);
        List<Season> seasons = seasonRepository.findByContentTitleIdOrderBySeasonNumberAsc(id);
        List<Episode> episodes = episodeRepository.findByContentTitleIdOrderByEpisodeNumberAsc(id);
        List<SubtitleTrack> subtitles = subtitleRepository.findByContentTitleId(id);
        List<AudioTrack> audioTracks = audioRepository.findByContentTitleId(id);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("title", title);
        out.put("creator", creator);
        out.put("seasons", seasons);
        out.put("episodes", episodes);
        out.put("subtitles", subtitles);
        out.put("audioTracks", audioTracks);
        return ApiResponse.ok(out);
    }

    private List<ContentTitle> filterVisible(List<ContentTitle> titles, String territory, AgeRating maxAgeRating) {
        Instant now = Instant.now();
        return titles.stream()
                .filter(t -> t.getAgeRating().isAllowedUnder(maxAgeRating))
                .filter(t -> isTerritoryAllowed(t.getAllowedTerritories(), territory))
                .filter(t -> t.getLicenseStartAt() == null || !now.isBefore(t.getLicenseStartAt()))
                .filter(t -> t.getLicenseEndAt() == null || !now.isAfter(t.getLicenseEndAt()))
                .toList();
    }

    private boolean isTerritoryAllowed(String allowedTerritories, String territory) {
        if (allowedTerritories == null || allowedTerritories.isBlank()) return true;
        String upper = allowedTerritories.toUpperCase();
        return upper.contains("GLOBAL") || upper.contains(territory.toUpperCase());
    }
}
