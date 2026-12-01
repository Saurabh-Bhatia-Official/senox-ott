import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../../core/auth/auth_provider.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/ott_widgets.dart';
import '../../core/widgets/video_player_screen.dart';
import '../auth/auth_screen.dart';
import 'plans_screen.dart';

class TitleDetailScreen extends StatefulWidget {
  final int contentId;
  const TitleDetailScreen({super.key, required this.contentId});

  @override
  State<TitleDetailScreen> createState() => _TitleDetailScreenState();
}

class _TitleDetailScreenState extends State<TitleDetailScreen> {
  Map<String, dynamic>? _detail;
  List<dynamic> _reviews = [];
  bool _loading = true;
  bool _inWatchlist = false;
  bool _following = false;
  int _selectedRating = 5;
  final _reviewCtrl = TextEditingController();

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    setState(() => _loading = true);
    final api = context.read<AuthProvider>().api;
    try {
      final d = await api.get('/api/v1/catalog/titles/${widget.contentId}') as Map<String, dynamic>;
      final r = await api.get('/api/v1/engagement/reviews/${widget.contentId}') as List<dynamic>;
      if (mounted) {
        setState(() {
          _detail = d;
          _reviews = r;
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
    final auth = context.watch<AuthProvider>();
    final title = _detail?['title'] as Map<String, dynamic>?;
    final creator = _detail?['creator'] as Map<String, dynamic>?;
    final episodes = (_detail?['episodes'] as List<dynamic>?) ?? [];
    final subtitles = (_detail?['subtitles'] as List<dynamic>?) ?? [];
    final audioTracks = (_detail?['audioTracks'] as List<dynamic>?) ?? [];

    return Scaffold(
      appBar: AppBar(title: Text(title?['title']?.toString() ?? 'Title Details')),
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : title == null
              ? const Center(child: Text('Title not found'))
              : SingleChildScrollView(
                  padding: const EdgeInsets.all(20),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      if ((title['posterUrl']?.toString() ?? title['thumbnailUrl']?.toString() ?? '').isNotEmpty)
                        ClipRRect(
                          borderRadius: BorderRadius.circular(14),
                          child: AspectRatio(
                            aspectRatio: 16 / 9,
                            child: Image.network(
                              (title['posterUrl'] ?? title['thumbnailUrl']).toString(),
                              fit: BoxFit.cover,
                              errorBuilder: (_, _, _) => Container(color: AppTheme.surfaceElevated),
                            ),
                          ),
                        ),
                      const SizedBox(height: 16),
                      Wrap(
                        spacing: 10,
                        runSpacing: 8,
                        crossAxisAlignment: WrapCrossAlignment.center,
                        children: [
                          Text(title['title'].toString(),
                              style: const TextStyle(fontSize: 26, fontWeight: FontWeight.bold)),
                          AgeRatingBadge(rating: title['ageRating']?.toString() ?? 'U'),
                          Chip(label: Text('${title['contentType']}')),
                          Chip(label: Text((title['primaryLanguageCode'] ?? 'en').toString().toUpperCase())),
                          if (title['premiumExclusive'] == true)
                            const Chip(
                              label: Text('PREMIUM EXCLUSIVE', style: TextStyle(color: Colors.black)),
                              backgroundColor: AppTheme.secondary,
                            ),
                        ],
                      ),
                      const SizedBox(height: 10),
                      Text(
                        title['description']?.toString() ?? '',
                        style: const TextStyle(color: AppTheme.textSecondary, height: 1.5),
                      ),
                      const SizedBox(height: 14),
                      Text(
                        'Territories: ${title['allowedTerritories'] ?? 'IN'} • Views: ${title['totalViews'] ?? 0} • Rating: ${title['avgRating'] ?? 0}/5 (${title['ratingCount'] ?? 0})',
                        style: const TextStyle(fontSize: 12, color: AppTheme.textSecondary),
                      ),
                      const SizedBox(height: 18),
                      Wrap(
                        spacing: 12,
                        runSpacing: 10,
                        children: [
                          ElevatedButton.icon(
                            onPressed: () => _play(episodeId: null),
                            icon: const Icon(Icons.play_arrow),
                            label: const Text('Watch Now'),
                          ),
                          if (title['ppvEnabled'] == true && title['ppvPriceInr'] != null)
                            OutlinedButton.icon(
                              onPressed: () => _checkoutTitle('PPV'),
                              icon: const Icon(Icons.shopping_bag_outlined),
                              label: Text('Buy PPV ₹${title['ppvPriceInr']}'),
                            ),
                          if (title['rentalEnabled'] == true && title['rentalPriceInr'] != null)
                            OutlinedButton.icon(
                              onPressed: () => _checkoutTitle('RENTAL'),
                              icon: const Icon(Icons.timelapse),
                              label: Text('Rent (${title['rentalWindowHours'] ?? 48}h) ₹${title['rentalPriceInr']}'),
                            ),
                          OutlinedButton.icon(
                            onPressed: _toggleWatchlist,
                            icon: Icon(_inWatchlist ? Icons.bookmark : Icons.bookmark_border),
                            label: Text(_inWatchlist ? 'In Watchlist' : 'Watchlist'),
                          ),
                          if (creator != null)
                            OutlinedButton.icon(
                              onPressed: () => _followCreator(creator['id'] as int),
                              icon: Icon(_following ? Icons.check : Icons.person_add_alt),
                              label: Text('${creator['channelName']} (${creator['totalFollowers']})'),
                            ),
                          TextButton.icon(
                            onPressed: _reportCopyrightDialog,
                            icon: const Icon(Icons.flag_outlined, color: AppTheme.warning),
                            label: const Text('Report Copyright'),
                          ),
                        ],
                      ),
                      if (subtitles.isNotEmpty || audioTracks.isNotEmpty) ...[
                        const SizedBox(height: 16),
                        Text(
                          'Subtitles: ${subtitles.map((s) => s['languageName']).join(', ')}  |  Audio: ${audioTracks.isEmpty ? 'Original' : audioTracks.map((a) => a['languageName']).join(', ')}',
                          style: const TextStyle(color: AppTheme.textSecondary, fontSize: 13),
                        ),
                      ],
                      if (episodes.isNotEmpty) ...[
                        const SizedBox(height: 24),
                        const SectionHeader(title: 'Episodes'),
                        ...episodes.map((ep) => Card(
                              margin: const EdgeInsets.only(bottom: 8),
                              child: ListTile(
                                leading: CircleAvatar(child: Text('${ep['episodeNumber']}')),
                                title: Text(ep['title']?.toString() ?? 'Episode'),
                                subtitle: Text(ep['description']?.toString() ?? ''),
                                trailing: ElevatedButton(
                                  onPressed: () => _play(episodeId: ep['id'] as int),
                                  child: const Text('Play'),
                                ),
                              ),
                            )),
                      ],
                      const SizedBox(height: 24),
                      const SectionHeader(title: 'Rate & Review'),
                      if (auth.isAuthenticated)
                        Card(
                          child: Padding(
                            padding: const EdgeInsets.all(14),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Row(
                                  children: [
                                    const Text('Your Rating: '),
                                    ...List.generate(5, (i) {
                                      final star = i + 1;
                                      return IconButton(
                                        icon: Icon(
                                          star <= _selectedRating ? Icons.star : Icons.star_border,
                                          color: AppTheme.secondary,
                                        ),
                                        onPressed: () => setState(() => _selectedRating = star),
                                      );
                                    }),
                                  ],
                                ),
                                TextField(
                                  controller: _reviewCtrl,
                                  decoration: const InputDecoration(labelText: 'Write a review (optional)'),
                                ),
                                const SizedBox(height: 10),
                                ElevatedButton(
                                  onPressed: _submitReview,
                                  child: const Text('Submit Review'),
                                ),
                              ],
                            ),
                          ),
                        ),
                      const SizedBox(height: 12),
                      ..._reviews.map((r) => Card(
                            margin: const EdgeInsets.only(bottom: 8),
                            child: ListTile(
                              leading: Chip(label: Text('${r['rating']} ★')),
                              title: Text(r['reviewText']?.toString().isNotEmpty == true
                                  ? r['reviewText'].toString()
                                  : 'Rated ${r['rating']} stars'),
                              subtitle: Text(r['liked'] == true ? 'Liked this title' : ''),
                            ),
                          )),
                    ],
                  ),
                ),
    );
  }

  Future<void> _play({int? episodeId}) async {
    final auth = context.read<AuthProvider>();
    if (!auth.isAuthenticated) {
      await Navigator.push(context, MaterialPageRoute(builder: (_) => const AuthScreen()));
      return;
    }
    try {
      final res = await auth.api.post('/api/v1/streaming/authorize', {
        'contentTitleId': widget.contentId,
        'episodeId': episodeId,
        'profileId': auth.activeProfileId,
        'deviceId': 'flutter-client',
        'territory': 'IN',
      }) as Map<String, dynamic>;

      if (!mounted) return;
      await Navigator.push(
        context,
        MaterialPageRoute(
          builder: (_) => VideoPlayerScreen(
            contentId: widget.contentId,
            episodeId: episodeId,
            title: _detail?['title']?['title']?.toString() ?? 'Player',
            signedStreamUrl: res['signedStreamUrl']?.toString() ?? '',
            streamTokenId: res['streamTokenId']?.toString() ?? '',
            resumeSeconds: (res['resumePositionSeconds'] as num?)?.toInt() ?? 0,
            maxResolution: res['maxResolution']?.toString() ?? 'HD',
            subtitles: (res['subtitles'] as List<dynamic>?) ?? [],
            audioTracks: (res['audioTracks'] as List<dynamic>?) ?? [],
          ),
        ),
      );
      _load();
    } catch (e) {
      if (!mounted) return;
      final msg = e.toString();
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(msg)));
      if (msg.toLowerCase().contains('subscription') || msg.toLowerCase().contains('premium')) {
        Navigator.push(context, MaterialPageRoute(builder: (_) => const PlansScreen()));
      }
    }
  }

  Future<void> _checkoutTitle(String type) async {
    final auth = context.read<AuthProvider>();
    if (!auth.isAuthenticated) {
      await Navigator.push(context, MaterialPageRoute(builder: (_) => const AuthScreen()));
      return;
    }
    try {
      await auth.api.post('/api/v1/payments/content-checkout', {
        'contentTitleId': widget.contentId,
        'purchaseType': type,
        'paymentMethod': 'UPI',
      });
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('$type unlocked with GST invoice!')),
        );
      }
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
    }
  }

  Future<void> _toggleWatchlist() async {
    final auth = context.read<AuthProvider>();
    if (!auth.isAuthenticated) return;
    try {
      final res = await auth.api.post('/api/v1/engagement/watchlist/${widget.contentId}') as Map<String, dynamic>;
      setState(() => _inWatchlist = res['inWatchlist'] == true);
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
    }
  }

  Future<void> _followCreator(int creatorId) async {
    final auth = context.read<AuthProvider>();
    if (!auth.isAuthenticated) return;
    try {
      final res = await auth.api.post('/api/v1/creators/$creatorId/follow') as Map<String, dynamic>;
      setState(() => _following = res['following'] == true);
      _load();
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
    }
  }

  Future<void> _submitReview() async {
    final auth = context.read<AuthProvider>();
    try {
      await auth.api.post('/api/v1/engagement/rate/${widget.contentId}', {
        'rating': _selectedRating,
        'liked': _selectedRating >= 4,
        'reviewText': _reviewCtrl.text.trim(),
      });
      _reviewCtrl.clear();
      _load();
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
    }
  }

  Future<void> _reportCopyrightDialog() async {
    final nameCtrl = TextEditingController();
    final emailCtrl = TextEditingController();
    final detailsCtrl = TextEditingController();
    final auth = context.read<AuthProvider>();

    await showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Submit Copyright Takedown Notice'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(controller: nameCtrl, decoration: const InputDecoration(labelText: 'Rights Holder Name')),
            const SizedBox(height: 8),
            TextField(controller: emailCtrl, decoration: const InputDecoration(labelText: 'Email')),
            const SizedBox(height: 8),
            TextField(controller: detailsCtrl, maxLines: 3, decoration: const InputDecoration(labelText: 'Claim Details & Proof')),
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
          ElevatedButton(
            onPressed: () async {
              try {
                await auth.api.post('/api/v1/copyright/complaints', {
                  'contentTitleId': widget.contentId,
                  'claimantName': nameCtrl.text.trim(),
                  'claimantEmail': emailCtrl.text.trim(),
                  'claimDetails': detailsCtrl.text.trim(),
                });
                if (ctx.mounted) {
                  Navigator.pop(ctx);
                  ScaffoldMessenger.of(ctx).showSnackBar(
                    const SnackBar(content: Text('Takedown complaint logged for review')),
                  );
                }
              } catch (e) {
                if (ctx.mounted) ScaffoldMessenger.of(ctx).showSnackBar(SnackBar(content: Text('$e')));
              }
            },
            child: const Text('Submit Notice'),
          ),
        ],
      ),
    );
  }
}
