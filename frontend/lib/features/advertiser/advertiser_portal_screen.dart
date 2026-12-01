import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../../core/auth/auth_provider.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/ott_widgets.dart';

class AdvertiserPortalScreen extends StatefulWidget {
  const AdvertiserPortalScreen({super.key});

  @override
  State<AdvertiserPortalScreen> createState() => _AdvertiserPortalScreenState();
}

class _AdvertiserPortalScreenState extends State<AdvertiserPortalScreen> {
  Map<String, dynamic>? _account;
  List<dynamic> _reports = [];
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
      _account = await api.get('/api/v1/advertiser/account') as Map<String, dynamic>;
      _reports = await api.get('/api/v1/advertiser/reports') as List<dynamic>;
    } catch (_) {}
    if (mounted) setState(() => _loading = false);
  }

  @override
  Widget build(BuildContext context) {
    if (_loading) return const Center(child: CircularProgressIndicator());
    final api = context.read<AuthProvider>().api;
    return ListView(
      padding: const EdgeInsets.all(20),
      children: [
        Card(
          child: ListTile(
            leading: const Icon(Icons.campaign, color: AppTheme.secondary),
            title: Text('${_account?['companyName'] ?? 'Advertiser'} • Approved: ${_account?['approved'] == true}'),
            subtitle: Text('Wallet Balance: ₹${_account?['walletBalanceInr'] ?? 0}'),
            trailing: Wrap(
              spacing: 8,
              children: [
                OutlinedButton(
                  onPressed: () async {
                    await api.post('/api/v1/advertiser/wallet/fund', {'amountInr': 10000});
                    _load();
                  },
                  child: const Text('+ ₹10,000 Wallet'),
                ),
                ElevatedButton(
                  onPressed: _createCampaignDialog,
                  child: const Text('New Campaign'),
                ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 16),
        const SectionHeader(title: 'VAST Ad Campaigns & Performance'),
        ..._reports.map((r) {
          final c = r['campaign'] as Map<String, dynamic>;
          return Card(
            margin: const EdgeInsets.only(bottom: 10),
            child: ListTile(
              title: Text('${c['name']} (${c['status']})'),
              subtitle: Text('Budget: ₹${c['budgetInr']} • Spent: ₹${c['spentInr']} • Impressions: ${r['impressions']} • Clicks: ${r['clicks']}'),
              trailing: TextButton(
                onPressed: () => _addCreativeDialog(c['id'] as int),
                child: const Text('+ Add VAST Creative'),
              ),
            ),
          );
        }),
      ],
    );
  }

  Future<void> _createCampaignDialog() async {
    final nameCtrl = TextEditingController();
    final budgetCtrl = TextEditingController(text: '25000');
    final cpmCtrl = TextEditingController(text: '120');
    final api = context.read<AuthProvider>().api;

    await showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Create Ad Campaign'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(controller: nameCtrl, decoration: const InputDecoration(labelText: 'Campaign Name')),
            const SizedBox(height: 8),
            TextField(controller: budgetCtrl, decoration: const InputDecoration(labelText: 'Budget (INR)')),
            const SizedBox(height: 8),
            TextField(controller: cpmCtrl, decoration: const InputDecoration(labelText: 'CPM (INR)')),
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
          ElevatedButton(
            onPressed: () async {
              await api.post('/api/v1/advertiser/campaigns', {
                'name': nameCtrl.text.trim(),
                'budgetInr': double.tryParse(budgetCtrl.text) ?? 5000,
                'cpmInr': double.tryParse(cpmCtrl.text) ?? 100,
                'dailyFrequencyCap': 5,
              });
              if (ctx.mounted) Navigator.pop(ctx);
              _load();
            },
            child: const Text('Create'),
          ),
        ],
      ),
    );
  }

  Future<void> _addCreativeDialog(int campaignId) async {
    final titleCtrl = TextEditingController();
    final videoCtrl = TextEditingController();
    final clickCtrl = TextEditingController(text: 'https://senox.in');
    String placement = 'PRE_ROLL';
    final api = context.read<AuthProvider>().api;

    await showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Add VAST Video Creative'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(controller: titleCtrl, decoration: const InputDecoration(labelText: 'Creative Title')),
            const SizedBox(height: 8),
            DropdownButtonFormField<String>(
              initialValue: placement,
              items: ['PRE_ROLL', 'MID_ROLL', 'POST_ROLL']
                  .map((p) => DropdownMenuItem(value: p, child: Text(p)))
                  .toList(),
              onChanged: (v) => placement = v ?? 'PRE_ROLL',
            ),
            const SizedBox(height: 8),
            TextField(controller: videoCtrl, decoration: const InputDecoration(labelText: 'Ad MP4 URL')),
            const SizedBox(height: 8),
            TextField(controller: clickCtrl, decoration: const InputDecoration(labelText: 'Click-Through URL')),
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
          ElevatedButton(
            onPressed: () async {
              await api.post('/api/v1/advertiser/creatives', {
                'campaignId': campaignId,
                'title': titleCtrl.text.trim(),
                'placement': placement,
                'videoUrl': videoCtrl.text.trim(),
                'clickThroughUrl': clickCtrl.text.trim(),
                'durationSeconds': 15,
                'skipAfterSeconds': 5,
              });
              if (ctx.mounted) Navigator.pop(ctx);
              _load();
            },
            child: const Text('Save Creative'),
          ),
        ],
      ),
    );
  }
}
