import 'package:file_picker/file_picker.dart';
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../../core/auth/auth_provider.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/ott_widgets.dart';

class CreatorPortalScreen extends StatefulWidget {
  const CreatorPortalScreen({super.key});

  @override
  State<CreatorPortalScreen> createState() => _CreatorPortalScreenState();
}

class _CreatorPortalScreenState extends State<CreatorPortalScreen> {
  Map<String, dynamic>? _dashboard;
  Map<String, dynamic>? _monetization;
  Map<String, dynamic>? _analytics;
  List<dynamic> _myContent = [];
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    setState(() => _loading = true);
    final api = context.read<AuthProvider>().api;
    try {
      _dashboard = await api.get('/api/v1/creator/dashboard') as Map<String, dynamic>;
      _myContent = await api.get('/api/v1/creator/content') as List<dynamic>;
      _monetization = await api.get('/api/v1/creator/monetization') as Map<String, dynamic>;
      _analytics = await api.get('/api/v1/creator/analytics') as Map<String, dynamic>;
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
    }
    if (mounted) setState(() => _loading = false);
  }

  @override
  Widget build(BuildContext context) {
    if (_loading) return const Center(child: CircularProgressIndicator());
    final creator = _dashboard?['creator'] as Map<String, dynamic>? ?? {};

    return DefaultTabController(
      length: 4,
      child: Column(
        children: [
          const TabBar(
            isScrollable: true,
            tabs: [
              Tab(text: 'Dashboard & KYC'),
              Tab(text: 'Content Studio & Upload'),
              Tab(text: 'Monetization & Payouts'),
              Tab(text: 'Analytics'),
            ],
          ),
          Expanded(
            child: TabBarView(
              children: [
                _buildDashboardTab(creator),
                _buildContentTab(),
                _buildMonetizationTab(),
                _buildAnalyticsTab(),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildDashboardTab(Map<String, dynamic> creator) {
    return ListView(
      padding: const EdgeInsets.all(20),
      children: [
        Wrap(
          spacing: 12,
          runSpacing: 12,
          children: [
            SizedBox(width: 240, child: StatTile(label: 'Uploaded Titles', value: '${_dashboard?['totalUploaded'] ?? 0}', icon: Icons.video_library)),
            SizedBox(width: 240, child: StatTile(label: 'Published', value: '${_dashboard?['publishedCount'] ?? 0}', icon: Icons.check_circle, accent: AppTheme.success)),
            SizedBox(width: 240, child: StatTile(label: 'Total Views', value: '${_dashboard?['totalViews'] ?? 0}', icon: Icons.visibility, accent: AppTheme.secondary)),
            SizedBox(width: 240, child: StatTile(label: 'Followers', value: '${_dashboard?['followers'] ?? 0}', icon: Icons.people)),
          ],
        ),
        const SizedBox(height: 18),
        Card(
          child: ListTile(
            leading: const Icon(Icons.verified_user, color: AppTheme.secondary),
            title: Text('Channel: ${creator['channelName'] ?? '-'} • KYC: ${creator['kycStatus'] ?? 'NOT_SUBMITTED'}'),
            subtitle: Text('PAN: ${creator['panNumber'] ?? 'Not submitted'} | Bank: ${creator['bankAccountNumberMasked'] ?? 'Not added'} | Strikes: ${creator['strikeCount'] ?? 0}'),
            trailing: ElevatedButton(
              onPressed: _showKycDialog,
              child: const Text('Submit / Update KYC'),
            ),
          ),
        ),
      ],
    );
  }

  Widget _buildContentTab() {
    return ListView(
      padding: const EdgeInsets.all(20),
      children: [
        Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            const Text('Your Titles & Upload Manager', style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
            ElevatedButton.icon(
              onPressed: _showUploadContentDialog,
              icon: const Icon(Icons.cloud_upload),
              label: const Text('Upload New Title'),
            ),
          ],
        ),
        const SizedBox(height: 12),
        ..._myContent.map((c) {
          final item = c as Map<String, dynamic>;
          return Card(
            margin: const EdgeInsets.only(bottom: 10),
            child: ListTile(
              title: Text('${item['title']} (${item['contentType']})'),
              subtitle: Text('Status: ${item['status']} • Rating: ${item['ageRating']} • Territory: ${item['allowedTerritories']} • Views: ${item['totalViews']}'),
              trailing: TextButton(
                onPressed: () => _addSubtitleDialog(item['id'] as int),
                child: const Text('+ Subtitle (VTT/SRT)'),
              ),
            ),
          );
        }),
      ],
    );
  }

  Widget _buildMonetizationTab() {
    final earnings = (_monetization?['earnings'] as List<dynamic>?) ?? [];
    final payouts = (_monetization?['payoutRequests'] as List<dynamic>?) ?? [];
    final rule = _monetization?['activeRule'] as Map<String, dynamic>?;

    return ListView(
      padding: const EdgeInsets.all(20),
      children: [
        Card(
          child: ListTile(
            title: Text('Available Balance: ₹${_monetization?['availableBalanceInr'] ?? 0}'),
            subtitle: Text(
              'Pool Share: ${rule?['creatorPoolPercent'] ?? 50}% | Min Payout: ₹${rule?['minPayoutThresholdInr'] ?? 1000} | TDS: ${rule?['tdsPercent'] ?? 10}%',
            ),
            trailing: ElevatedButton(
              onPressed: _requestPayoutDialog,
              child: const Text('Request Payout'),
            ),
          ),
        ),
        const SizedBox(height: 16),
        const SectionHeader(title: 'Monthly Revenue Share Ledger'),
        ...earnings.map((e) => Card(
              child: ListTile(
                title: Text('Period ${e['periodKey']} • Net ₹${e['netEarningInr']}'),
                subtitle: Text('Watch sec: ${e['totalWatchSeconds']} • Share: ${e['poolSharePercent']}% • TDS: ₹${e['tdsDeductedInr']}'),
              ),
            )),
        const SizedBox(height: 16),
        const SectionHeader(title: 'Payout Requests'),
        ...payouts.map((p) => Card(
              child: ListTile(
                title: Text('₹${p['amountInr']} (Net ₹${p['netPayableInr']})'),
                subtitle: Text('Status: ${p['status']} • Ref: ${p['bankReference'] ?? 'Pending'}'),
              ),
            )),
      ],
    );
  }

  Widget _buildAnalyticsTab() {
    return ListView(
      padding: const EdgeInsets.all(20),
      children: [
        Wrap(
          spacing: 12,
          runSpacing: 12,
          children: [
            SizedBox(width: 230, child: StatTile(label: 'Total Views', value: '${_analytics?['totalViews'] ?? 0}', icon: Icons.visibility)),
            SizedBox(width: 230, child: StatTile(label: 'Watch Hours', value: '${_analytics?['totalWatchHours'] ?? 0} hrs', icon: Icons.timer)),
            SizedBox(width: 230, child: StatTile(label: 'Retention Est.', value: '${_analytics?['estimatedRetentionPercent'] ?? 0}%', icon: Icons.trending_up)),
          ],
        ),
      ],
    );
  }

  Future<void> _showKycDialog() async {
    final panCtrl = TextEditingController();
    final holderCtrl = TextEditingController();
    final acctCtrl = TextEditingController();
    final ifscCtrl = TextEditingController();
    final gstCtrl = TextEditingController();
    final api = context.read<AuthProvider>().api;

    await showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Creator KYC & Agreement (India)'),
        content: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextField(controller: panCtrl, decoration: const InputDecoration(labelText: 'PAN Number (e.g. ABCDE1234F)')),
              const SizedBox(height: 8),
              TextField(controller: holderCtrl, decoration: const InputDecoration(labelText: 'Bank Account Holder Name')),
              const SizedBox(height: 8),
              TextField(controller: acctCtrl, decoration: const InputDecoration(labelText: 'Bank Account Number')),
              const SizedBox(height: 8),
              TextField(controller: ifscCtrl, decoration: const InputDecoration(labelText: 'IFSC Code')),
              const SizedBox(height: 8),
              TextField(controller: gstCtrl, decoration: const InputDecoration(labelText: 'GSTIN (optional)')),
            ],
          ),
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
          ElevatedButton(
            onPressed: () async {
              try {
                await api.post('/api/v1/creator/kyc', {
                  'panNumber': panCtrl.text.trim(),
                  'bankAccountHolder': holderCtrl.text.trim(),
                  'bankAccountNumber': acctCtrl.text.trim(),
                  'bankIfsc': ifscCtrl.text.trim(),
                  'gstNumber': gstCtrl.text.trim(),
                  'agreementVersion': 'v1.1',
                  'agreementAccepted': true,
                });
                if (ctx.mounted) Navigator.pop(ctx);
                _load();
              } catch (e) {
                if (ctx.mounted) ScaffoldMessenger.of(ctx).showSnackBar(SnackBar(content: Text('$e')));
              }
            },
            child: const Text('Accept Agreement & Submit KYC'),
          ),
        ],
      ),
    );
  }

  Future<void> _showUploadContentDialog() async {
    final titleCtrl = TextEditingController();
    final descCtrl = TextEditingController();
    final videoUrlCtrl = TextEditingController();
    final thumbUrlCtrl = TextEditingController();
    final territoryCtrl = TextEditingController(text: 'IN');
    String contentType = 'MOVIE';
    String ageRating = 'U13';
    String langCode = 'en';
    bool premiumExclusive = false;
    bool submitForReview = true;
    bool rightsDeclared = true;
    final api = context.read<AuthProvider>().api;

    await showDialog(
      context: context,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setD) => AlertDialog(
          title: const Text('Upload Video & Metadata (ImageKit.io)'),
          content: SingleChildScrollView(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                TextField(controller: titleCtrl, decoration: const InputDecoration(labelText: 'Title')),
                const SizedBox(height: 8),
                TextField(controller: descCtrl, maxLines: 2, decoration: const InputDecoration(labelText: 'Description')),
                const SizedBox(height: 8),
                DropdownButtonFormField<String>(
                  initialValue: contentType,
                  items: ['MOVIE', 'WEB_SERIES', 'SHORT_FILM', 'DOCUMENTARY', 'EDUCATIONAL', 'MUSIC_VIDEO']
                      .map((e) => DropdownMenuItem(value: e, child: Text(e)))
                      .toList(),
                  onChanged: (v) => setD(() => contentType = v ?? 'MOVIE'),
                ),
                const SizedBox(height: 8),
                DropdownButtonFormField<String>(
                  initialValue: ageRating,
                  items: ['U', 'U7', 'U13', 'U16', 'A']
                      .map((e) => DropdownMenuItem(value: e, child: Text('Age Rating: $e')))
                      .toList(),
                  onChanged: (v) => setD(() => ageRating = v ?? 'U13'),
                ),
                const SizedBox(height: 8),
                DropdownButtonFormField<String>(
                  initialValue: langCode,
                  items: const [
                    DropdownMenuItem(value: 'en', child: Text('English')),
                    DropdownMenuItem(value: 'hi', child: Text('Hindi')),
                    DropdownMenuItem(value: 'ta', child: Text('Tamil')),
                    DropdownMenuItem(value: 'te', child: Text('Telugu')),
                  ],
                  onChanged: (v) => setD(() => langCode = v ?? 'en'),
                ),
                const SizedBox(height: 8),
                Row(
                  children: [
                    Expanded(child: TextField(controller: videoUrlCtrl, decoration: const InputDecoration(labelText: 'Video URL (ImageKit/HLS)'))),
                    IconButton(
                      tooltip: 'Upload MP4/MOV/MKV to ImageKit.io',
                      icon: const Icon(Icons.upload_file),
                      onPressed: () async {
                        final picked = await FilePicker.platform.pickFiles(withData: true);
                        if (picked != null && picked.files.single.bytes != null) {
                          try {
                            final up = await api.uploadToImageKitOrBackend(
                              bytes: picked.files.single.bytes!,
                              fileName: picked.files.single.name,
                              folder: '/senox/videos',
                            );
                            videoUrlCtrl.text = up['url']?.toString() ?? '';
                          } catch (e) {
                            if (ctx.mounted) ScaffoldMessenger.of(ctx).showSnackBar(SnackBar(content: Text('$e')));
                          }
                        }
                      },
                    ),
                  ],
                ),
                const SizedBox(height: 8),
                Row(
                  children: [
                    Expanded(child: TextField(controller: thumbUrlCtrl, decoration: const InputDecoration(labelText: 'Thumbnail URL'))),
                    IconButton(
                      tooltip: 'Upload Thumbnail to ImageKit.io',
                      icon: const Icon(Icons.image),
                      onPressed: () async {
                        final picked = await FilePicker.platform.pickFiles(withData: true);
                        if (picked != null && picked.files.single.bytes != null) {
                          try {
                            final up = await api.uploadToImageKitOrBackend(
                              bytes: picked.files.single.bytes!,
                              fileName: picked.files.single.name,
                              folder: '/senox/thumbnails',
                            );
                            thumbUrlCtrl.text = up['url']?.toString() ?? '';
                          } catch (e) {
                            if (ctx.mounted) ScaffoldMessenger.of(ctx).showSnackBar(SnackBar(content: Text('$e')));
                          }
                        }
                      },
                    ),
                  ],
                ),
                const SizedBox(height: 8),
                TextField(controller: territoryCtrl, decoration: const InputDecoration(labelText: 'Allowed Territories (e.g. IN or GLOBAL)')),
                CheckboxListTile(
                  value: premiumExclusive,
                  title: const Text('Premium Exclusive'),
                  onChanged: (v) => setD(() => premiumExclusive = v ?? false),
                ),
                CheckboxListTile(
                  value: rightsDeclared,
                  title: const Text('I declare full copyright/distribution rights'),
                  onChanged: (v) => setD(() => rightsDeclared = v ?? false),
                ),
                CheckboxListTile(
                  value: submitForReview,
                  title: const Text('Submit immediately for Moderation'),
                  onChanged: (v) => setD(() => submitForReview = v ?? true),
                ),
              ],
            ),
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
            ElevatedButton(
              onPressed: () async {
                try {
                  await api.post('/api/v1/creator/content', {
                    'title': titleCtrl.text.trim(),
                    'description': descCtrl.text.trim(),
                    'contentType': contentType,
                    'primaryLanguageCode': langCode,
                    'ageRating': ageRating,
                    'premiumExclusive': premiumExclusive,
                    'masterVideoUrl': videoUrlCtrl.text.trim(),
                    'thumbnailUrl': thumbUrlCtrl.text.trim(),
                    'allowedTerritories': territoryCtrl.text.trim(),
                    'rightsDeclared': rightsDeclared,
                    'submitForReview': submitForReview,
                  });
                  if (ctx.mounted) Navigator.pop(ctx);
                  _load();
                } catch (e) {
                  if (ctx.mounted) ScaffoldMessenger.of(ctx).showSnackBar(SnackBar(content: Text('$e')));
                }
              },
              child: const Text('Save Title'),
            ),
          ],
        ),
      ),
    );
  }

  Future<void> _addSubtitleDialog(int contentId) async {
    final urlCtrl = TextEditingController();
    final langCtrl = TextEditingController(text: 'English');
    final codeCtrl = TextEditingController(text: 'en');
    final api = context.read<AuthProvider>().api;

    await showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Attach WebVTT/SRT Subtitle'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(controller: codeCtrl, decoration: const InputDecoration(labelText: 'Language Code (en/hi)')),
            const SizedBox(height: 8),
            TextField(controller: langCtrl, decoration: const InputDecoration(labelText: 'Language Name')),
            const SizedBox(height: 8),
            TextField(controller: urlCtrl, decoration: const InputDecoration(labelText: 'Subtitle File URL')),
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
          ElevatedButton(
            onPressed: () async {
              await api.post('/api/v1/creator/content/$contentId/subtitles', {
                'languageCode': codeCtrl.text.trim(),
                'languageName': langCtrl.text.trim(),
                'format': 'WEBVTT',
                'fileUrl': urlCtrl.text.trim(),
              });
              if (ctx.mounted) Navigator.pop(ctx);
            },
            child: const Text('Add Subtitle'),
          ),
        ],
      ),
    );
  }

  Future<void> _requestPayoutDialog() async {
    final amtCtrl = TextEditingController(text: '1000');
    final api = context.read<AuthProvider>().api;
    await showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Request Creator Payout'),
        content: TextField(controller: amtCtrl, keyboardType: TextInputType.number, decoration: const InputDecoration(labelText: 'Amount (INR)')),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
          ElevatedButton(
            onPressed: () async {
              try {
                await api.post('/api/v1/creator/payouts', {
                  'amountInr': double.tryParse(amtCtrl.text.trim()) ?? 0,
                });
                if (ctx.mounted) Navigator.pop(ctx);
                _load();
              } catch (e) {
                if (ctx.mounted) ScaffoldMessenger.of(ctx).showSnackBar(SnackBar(content: Text('$e')));
              }
            },
            child: const Text('Submit Request'),
          ),
        ],
      ),
    );
  }
}
