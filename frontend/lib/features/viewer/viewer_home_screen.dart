import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../../core/auth/auth_provider.dart';
import '../../core/localization/app_strings.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/ott_widgets.dart';
import 'title_detail_screen.dart';

class ViewerHomeScreen extends StatefulWidget {
  const ViewerHomeScreen({super.key});

  @override
  State<ViewerHomeScreen> createState() => _ViewerHomeScreenState();
}

class _ViewerHomeScreenState extends State<ViewerHomeScreen> {
  Map<String, dynamic>? _feed;
  List<dynamic> _continueWatching = [];
  List<dynamic> _recommended = [];
  bool _loading = true;
  String? _error;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    final auth = context.read<AuthProvider>();
    try {
      final feed = await auth.api.get('/api/v1/catalog/home', query: {
        'territory': 'IN',
        'maxAgeRating': auth.activeProfileKids ? 'U7' : auth.activeProfileAgeLimit,
      }) as Map<String, dynamic>;
      List<dynamic> cw = [];
      List<dynamic> rec = [];
      if (auth.isAuthenticated) {
        try {
          cw = await auth.api.get('/api/v1/streaming/continue-watching') as List<dynamic>;
          rec = await auth.api.get('/api/v1/recommendations') as List<dynamic>;
        } catch (_) {}
      }
      if (mounted) {
        setState(() {
          _feed = feed;
          _continueWatching = cw;
          _recommended = rec;
          _loading = false;
        });
      }
    } catch (e) {
      if (mounted) {
        setState(() {
          _error = e.toString();
          _loading = false;
        });
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final auth = context.watch<AuthProvider>();
    final lang = auth.language;

    if (_loading) return const Center(child: CircularProgressIndicator());
    if (_error != null) {
      return Center(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text('Unable to load catalog: $_error'),
            const SizedBox(height: 12),
            ElevatedButton(onPressed: _load, child: const Text('Retry')),
          ],
        ),
      );
    }

    final featured = (_feed?['featured'] as List<dynamic>?) ?? [];
    final trending = (_feed?['trending'] as List<dynamic>?) ?? [];
    final recentlyAdded = (_feed?['recentlyAdded'] as List<dynamic>?) ?? [];
    final popularSeries = (_feed?['popularSeries'] as List<dynamic>?) ?? [];

    return RefreshIndicator(
      onRefresh: _load,
      child: ListView(
        padding: const EdgeInsets.all(20),
        children: [
          if (featured.isNotEmpty) _heroBanner(featured.first as Map<String, dynamic>, lang),
          if (featured.isEmpty)
            Card(
              child: Padding(
                padding: const EdgeInsets.all(24),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(AppStrings.tr(lang, 'app_title'),
                        style: const TextStyle(fontSize: 22, fontWeight: FontWeight.bold)),
                    const SizedBox(height: 6),
                    const Text(
                      'No published titles yet. Creators can upload content in Creator Studio and Admins can approve it in the Admin Panel.',
                      style: TextStyle(color: AppTheme.textSecondary),
                    ),
                  ],
                ),
              ),
            ),
          if (_continueWatching.isNotEmpty) ...[
            const SizedBox(height: 20),
            SectionHeader(title: AppStrings.tr(lang, 'continue_watching')),
            _horizontalRow(_continueWatching.map((e) => e['title']).toList()),
          ],
          if (_recommended.isNotEmpty) ...[
            const SizedBox(height: 20),
            SectionHeader(title: AppStrings.tr(lang, 'recommended')),
            _horizontalRow(_recommended),
          ],
          if (trending.isNotEmpty) ...[
            const SizedBox(height: 20),
            SectionHeader(title: AppStrings.tr(lang, 'trending')),
            _horizontalRow(trending),
          ],
          if (popularSeries.isNotEmpty) ...[
            const SizedBox(height: 20),
            SectionHeader(title: AppStrings.tr(lang, 'popular_series')),
            _horizontalRow(popularSeries),
          ],
          if (recentlyAdded.isNotEmpty) ...[
            const SizedBox(height: 20),
            SectionHeader(title: AppStrings.tr(lang, 'recently_added')),
            _horizontalRow(recentlyAdded),
          ],
        ],
      ),
    );
  }

  Widget _heroBanner(Map<String, dynamic> item, String lang) {
    final thumb = item['posterUrl']?.toString() ?? item['thumbnailUrl']?.toString() ?? '';
    return Container(
      height: 280,
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(16),
        color: AppTheme.surfaceElevated,
        image: thumb.isNotEmpty
            ? DecorationImage(image: NetworkImage(thumb), fit: BoxFit.cover)
            : null,
      ),
      child: Container(
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(16),
          gradient: LinearGradient(
            begin: Alignment.bottomCenter,
            end: Alignment.topCenter,
            colors: [
              Colors.black.withValues(alpha: 0.9),
              Colors.black.withValues(alpha: 0.25),
            ],
          ),
        ),
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.end,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                AgeRatingBadge(rating: item['ageRating']?.toString() ?? 'U'),
                const SizedBox(width: 8),
                Text(item['contentType']?.toString() ?? '',
                    style: const TextStyle(color: AppTheme.secondary, fontWeight: FontWeight.bold)),
              ],
            ),
            const SizedBox(height: 8),
            Text(item['title']?.toString() ?? '',
                style: const TextStyle(fontSize: 28, fontWeight: FontWeight.bold)),
            const SizedBox(height: 6),
            Text(
              item['description']?.toString() ?? '',
              maxLines: 2,
              overflow: TextOverflow.ellipsis,
              style: const TextStyle(color: AppTheme.textSecondary),
            ),
            const SizedBox(height: 12),
            ElevatedButton.icon(
              onPressed: () => Navigator.push(
                context,
                MaterialPageRoute(builder: (_) => TitleDetailScreen(contentId: item['id'] as int)),
              ),
              icon: const Icon(Icons.play_arrow),
              label: Text(AppStrings.tr(lang, 'watch_now')),
            ),
          ],
        ),
      ),
    );
  }

  Widget _horizontalRow(List<dynamic> items) {
    return SizedBox(
      height: 195,
      child: ListView.separated(
        scrollDirection: Axis.horizontal,
        itemCount: items.length,
        separatorBuilder: (_, _) => const SizedBox(width: 12),
        itemBuilder: (_, i) {
          final item = items[i] as Map<String, dynamic>;
          return ContentCard(
            title: item,
            onTap: () => Navigator.push(
              context,
              MaterialPageRoute(builder: (_) => TitleDetailScreen(contentId: item['id'] as int)),
            ),
          );
        },
      ),
    );
  }
}
