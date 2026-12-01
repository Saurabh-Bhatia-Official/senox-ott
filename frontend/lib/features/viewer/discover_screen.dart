import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../../core/auth/auth_provider.dart';
import '../../core/localization/app_strings.dart';
import '../../core/widgets/ott_widgets.dart';
import 'title_detail_screen.dart';

class DiscoverScreen extends StatefulWidget {
  final bool watchlistOnly;
  const DiscoverScreen({super.key, this.watchlistOnly = false});

  @override
  State<DiscoverScreen> createState() => _DiscoverScreenState();
}

class _DiscoverScreenState extends State<DiscoverScreen> {
  final _searchCtrl = TextEditingController();
  List<dynamic> _titles = [];
  List<dynamic> _categories = [];
  List<dynamic> _genres = [];
  List<dynamic> _languages = [];
  int? _categoryId;
  int? _genreId;
  String? _language;
  String _sort = 'newest';
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _loadMetadataAndSearch();
  }

  Future<void> _loadMetadataAndSearch() async {
    final auth = context.read<AuthProvider>();
    try {
      if (!widget.watchlistOnly) {
        final meta = await auth.api.get('/api/v1/catalog/metadata') as Map<String, dynamic>;
        _categories = (meta['categories'] as List<dynamic>?) ?? [];
        _genres = (meta['genres'] as List<dynamic>?) ?? [];
        _languages = (meta['languages'] as List<dynamic>?) ?? [];
      }
    } catch (_) {}
    await _search();
  }

  Future<void> _search() async {
    setState(() => _loading = true);
    final auth = context.read<AuthProvider>();
    try {
      if (widget.watchlistOnly) {
        if (!auth.isAuthenticated) {
          setState(() {
            _titles = [];
            _loading = false;
          });
          return;
        }
        final list = await auth.api.get('/api/v1/engagement/watchlist') as List<dynamic>;
        setState(() {
          _titles = list;
          _loading = false;
        });
        return;
      }

      final q = <String, String>{
        'territory': 'IN',
        'maxAgeRating': auth.activeProfileKids ? 'U7' : auth.activeProfileAgeLimit,
        'sort': _sort,
        if (_searchCtrl.text.trim().isNotEmpty) 'q': _searchCtrl.text.trim(),
        if (_categoryId != null) 'categoryId': '$_categoryId',
        if (_genreId != null) 'genreId': '$_genreId',
        'language': ?_language,
      };
      final list = await auth.api.get('/api/v1/catalog/titles', query: q) as List<dynamic>;
      if (mounted) {
        setState(() {
          _titles = list;
          _loading = false;
        });
      }
    } catch (e) {
      if (mounted) {
        setState(() => _loading = false);
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final lang = context.watch<AuthProvider>().language;
    return Padding(
      padding: const EdgeInsets.all(20),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          if (!widget.watchlistOnly) ...[
            Row(
              children: [
                Expanded(
                  child: TextField(
                    controller: _searchCtrl,
                    decoration: InputDecoration(
                      hintText: AppStrings.tr(lang, 'search_hint'),
                      prefixIcon: const Icon(Icons.search),
                    ),
                    onSubmitted: (_) => _search(),
                  ),
                ),
                const SizedBox(width: 10),
                ElevatedButton(onPressed: _search, child: const Text('Search')),
              ],
            ),
            const SizedBox(height: 12),
            Wrap(
              spacing: 10,
              runSpacing: 8,
              children: [
                DropdownButton<int?>(
                  value: _categoryId,
                  hint: const Text('All Categories'),
                  items: [
                    const DropdownMenuItem(value: null, child: Text('All Categories')),
                    ..._categories.map((c) => DropdownMenuItem(value: c['id'] as int, child: Text(c['name']))),
                  ],
                  onChanged: (v) {
                    setState(() => _categoryId = v);
                    _search();
                  },
                ),
                DropdownButton<int?>(
                  value: _genreId,
                  hint: const Text('All Genres'),
                  items: [
                    const DropdownMenuItem(value: null, child: Text('All Genres')),
                    ..._genres.map((g) => DropdownMenuItem(value: g['id'] as int, child: Text(g['name']))),
                  ],
                  onChanged: (v) {
                    setState(() => _genreId = v);
                    _search();
                  },
                ),
                DropdownButton<String?>(
                  value: _language,
                  hint: const Text('All Languages'),
                  items: [
                    const DropdownMenuItem(value: null, child: Text('All Languages')),
                    ..._languages.map((l) => DropdownMenuItem(value: l['code'].toString(), child: Text(l['name']))),
                  ],
                  onChanged: (v) {
                    setState(() => _language = v);
                    _search();
                  },
                ),
                DropdownButton<String>(
                  value: _sort,
                  items: const [
                    DropdownMenuItem(value: 'newest', child: Text('Newest')),
                    DropdownMenuItem(value: 'popular', child: Text('Most Viewed')),
                    DropdownMenuItem(value: 'rating', child: Text('Top Rated')),
                  ],
                  onChanged: (v) {
                    setState(() => _sort = v ?? 'newest');
                    _search();
                  },
                ),
              ],
            ),
            const SizedBox(height: 14),
          ],
          Expanded(
            child: _loading
                ? const Center(child: CircularProgressIndicator())
                : _titles.isEmpty
                    ? Center(
                        child: Text(widget.watchlistOnly
                            ? 'Your watchlist is empty.'
                            : 'No titles match your filters.'),
                      )
                    : LayoutBuilder(
                        builder: (context, constraints) {
                          final cols = (constraints.maxWidth / 230).floor().clamp(1, 5);
                          return GridView.builder(
                            gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
                              crossAxisCount: cols,
                              childAspectRatio: 1.15,
                              crossAxisSpacing: 12,
                              mainAxisSpacing: 12,
                            ),
                            itemCount: _titles.length,
                            itemBuilder: (_, i) {
                              final item = _titles[i] as Map<String, dynamic>;
                              return ContentCard(
                                title: item,
                                onTap: () => Navigator.push(
                                  context,
                                  MaterialPageRoute(
                                    builder: (_) => TitleDetailScreen(contentId: item['id'] as int),
                                  ),
                                ),
                              );
                            },
                          );
                        },
                      ),
          ),
        ],
      ),
    );
  }
}
