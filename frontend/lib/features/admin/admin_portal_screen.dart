import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../../core/auth/auth_provider.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/ott_widgets.dart';

class AdminPortalScreen extends StatefulWidget {
  const AdminPortalScreen({super.key});

  @override
  State<AdminPortalScreen> createState() => _AdminPortalScreenState();
}

class _AdminPortalScreenState extends State<AdminPortalScreen> {
  Map<String, dynamic> _analytics = {};
  List<dynamic> _queue = [];
  List<dynamic> _creators = [];
  List<dynamic> _complaints = [];
  List<dynamic> _payouts = [];
  List<dynamic> _tickets = [];
  List<dynamic> _auditLogs = [];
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
      _analytics = await api.get('/api/v1/admin/analytics') as Map<String, dynamic>;
    } catch (_) {}
    try {
      _queue = await api.get('/api/v1/admin/moderation/queue') as List<dynamic>;
    } catch (_) {}
    try {
      _creators = await api.get('/api/v1/admin/creators') as List<dynamic>;
    } catch (_) {}
    try {
      _complaints = await api.get('/api/v1/admin/copyright/complaints') as List<dynamic>;
    } catch (_) {}
    try {
      _payouts = await api.get('/api/v1/admin/payouts') as List<dynamic>;
    } catch (_) {}
    try {
      _tickets = await api.get('/api/v1/admin/support/tickets') as List<dynamic>;
    } catch (_) {}
    try {
      _auditLogs = await api.get('/api/v1/admin/audit-logs') as List<dynamic>;
    } catch (_) {}
    if (mounted) setState(() => _loading = false);
  }

  @override
  Widget build(BuildContext context) {
    if (_loading) return const Center(child: CircularProgressIndicator());
    return DefaultTabController(
      length: 5,
      child: Column(
        children: [
          const TabBar(
            isScrollable: true,
            tabs: [
              Tab(text: 'Overview & Finance'),
              Tab(text: 'Moderation Queue'),
              Tab(text: 'Creators & KYC'),
              Tab(text: 'Copyright & Support'),
              Tab(text: 'Audit Logs'),
            ],
          ),
          Expanded(
            child: TabBarView(
              children: [
                _overviewTab(),
                _moderationTab(),
                _creatorsTab(),
                _copyrightSupportTab(),
                _auditTab(),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _overviewTab() {
    final api = context.read<AuthProvider>().api;
    return ListView(
      padding: const EdgeInsets.all(20),
      children: [
        Wrap(
          spacing: 12,
          runSpacing: 12,
          children: [
            SizedBox(width: 220, child: StatTile(label: 'Viewers', value: '${_analytics['registeredViewers'] ?? 0}', icon: Icons.people)),
            SizedBox(width: 220, child: StatTile(label: 'Active Subs', value: '${_analytics['activeSubscribers'] ?? 0}', icon: Icons.card_membership, accent: AppTheme.success)),
            SizedBox(width: 220, child: StatTile(label: 'Revenue (INR)', value: '₹${_analytics['totalRevenueInr'] ?? 0}', icon: Icons.currency_rupee, accent: AppTheme.secondary)),
            SizedBox(width: 220, child: StatTile(label: 'Pending Review', value: '${_analytics['pendingModeration'] ?? 0}', icon: Icons.pending_actions, accent: AppTheme.warning)),
          ],
        ),
        const SizedBox(height: 18),
        ElevatedButton.icon(
          onPressed: () async {
            await api.post('/api/v1/admin/monetization/calculate-period');
            if (mounted) {
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('Creator revenue share calculated for current month')),
              );
            }
          },
          icon: const Icon(Icons.calculate),
          label: const Text('Compute Monthly Creator Revenue Share Pool'),
        ),
        const SizedBox(height: 16),
        const SectionHeader(title: 'Creator Payout Requests'),
        ..._payouts.map((p) => Card(
              margin: const EdgeInsets.only(bottom: 8),
              child: ListTile(
                title: Text('Creator #${p['creatorId']} • ₹${p['amountInr']} (Net ₹${p['netPayableInr']})'),
                subtitle: Text('Status: ${p['status']}'),
                trailing: p['status'] == 'PENDING'
                    ? Wrap(
                        spacing: 8,
                        children: [
                          ElevatedButton(
                            onPressed: () async {
                              await api.post('/api/v1/admin/payouts/${p['id']}/process', {'approve': true});
                              _load();
                            },
                            child: const Text('Approve & Pay'),
                          ),
                          OutlinedButton(
                            onPressed: () async {
                              await api.post('/api/v1/admin/payouts/${p['id']}/process', {
                                'approve': false,
                                'rejectionReason': 'Bank verification pending',
                              });
                              _load();
                            },
                            child: const Text('Reject'),
                          ),
                        ],
                      )
                    : null,
              ),
            )),
      ],
    );
  }

  Widget _moderationTab() {
    final api = context.read<AuthProvider>().api;
    return ListView(
      padding: const EdgeInsets.all(20),
      children: [
        if (_queue.isEmpty) const Text('Moderation queue is clear.'),
        ..._queue.map((q) => Card(
              margin: const EdgeInsets.only(bottom: 10),
              child: ListTile(
                title: Text('${q['title']} (${q['contentType']} • ${q['ageRating']})'),
                subtitle: Text('Status: ${q['status']} • Territory: ${q['allowedTerritories']}'),
                trailing: Wrap(
                  spacing: 8,
                  children: [
                    ElevatedButton(
                      onPressed: () async {
                        await api.post('/api/v1/admin/moderation/content/${q['id']}', {
                          'decision': 'APPROVED',
                          'reason': 'Approved by moderator',
                          'featured': true,
                        });
                        _load();
                      },
                      child: const Text('Approve'),
                    ),
                    OutlinedButton(
                      onPressed: () async {
                        await api.post('/api/v1/admin/moderation/content/${q['id']}', {
                          'decision': 'REJECTED',
                          'reason': 'Policy or quality issue',
                        });
                        _load();
                      },
                      child: const Text('Reject'),
                    ),
                  ],
                ),
              ),
            )),
      ],
    );
  }

  Widget _creatorsTab() {
    final api = context.read<AuthProvider>().api;
    return ListView(
      padding: const EdgeInsets.all(20),
      children: _creators
          .map((c) => Card(
                margin: const EdgeInsets.only(bottom: 10),
                child: ListTile(
                  title: Text('${c['channelName']} (KYC: ${c['kycStatus']})'),
                  subtitle: Text('PAN: ${c['panNumber'] ?? '-'} • Bank: ${c['bankAccountNumberMasked'] ?? '-'} • Strikes: ${c['strikeCount']}'),
                  trailing: c['kycStatus'] == 'PENDING'
                      ? Wrap(
                          spacing: 8,
                          children: [
                            ElevatedButton(
                              onPressed: () async {
                                await api.post('/api/v1/admin/creators/${c['id']}/verify-kyc', {'approve': true});
                                _load();
                              },
                              child: const Text('Verify KYC'),
                            ),
                            OutlinedButton(
                              onPressed: () async {
                                await api.post('/api/v1/admin/creators/${c['id']}/verify-kyc', {
                                  'approve': false,
                                  'rejectionReason': 'PAN mismatch',
                                });
                                _load();
                              },
                              child: const Text('Reject'),
                            ),
                          ],
                        )
                      : null,
                ),
              ))
          .toList(),
    );
  }

  Widget _copyrightSupportTab() {
    final api = context.read<AuthProvider>().api;
    return ListView(
      padding: const EdgeInsets.all(20),
      children: [
        const SectionHeader(title: 'Copyright Takedown Complaints'),
        ..._complaints.map((cc) => Card(
              margin: const EdgeInsets.only(bottom: 8),
              child: ListTile(
                title: Text('Title #${cc['contentTitleId']} • ${cc['claimantName']}'),
                subtitle: Text('${cc['claimDetails']} (Status: ${cc['status']})'),
                trailing: Wrap(
                  spacing: 6,
                  children: [
                    ElevatedButton(
                      onPressed: () async {
                        await api.post('/api/v1/admin/copyright/${cc['id']}/resolve', {
                          'status': 'RESOLVED_UPHELD',
                          'issueStrike': true,
                        });
                        _load();
                      },
                      child: const Text('Uphold + Strike'),
                    ),
                    OutlinedButton(
                      onPressed: () async {
                        await api.post('/api/v1/admin/copyright/${cc['id']}/resolve', {
                          'status': 'RESOLVED_DISMISSED',
                          'issueStrike': false,
                        });
                        _load();
                      },
                      child: const Text('Dismiss'),
                    ),
                  ],
                ),
              ),
            )),
        const SizedBox(height: 16),
        const SectionHeader(title: 'Support & Grievance Tickets'),
        ..._tickets.map((t) => Card(
              margin: const EdgeInsets.only(bottom: 8),
              child: ListTile(
                title: Text('[${t['category']}] ${t['subject']}'),
                subtitle: Text('Status: ${t['status']} • Priority: ${t['priority']}'),
                trailing: t['status'] != 'RESOLVED'
                    ? ElevatedButton(
                        onPressed: () async {
                          await api.put('/api/v1/admin/support/tickets/${t['id']}', {
                            'status': 'RESOLVED',
                            'resolutionNotes': 'Resolved by Admin Support',
                          });
                          _load();
                        },
                        child: const Text('Resolve'),
                      )
                    : null,
              ),
            )),
      ],
    );
  }

  Widget _auditTab() {
    return ListView(
      padding: const EdgeInsets.all(20),
      children: _auditLogs
          .map((a) => Card(
                margin: const EdgeInsets.only(bottom: 6),
                child: ListTile(
                  title: Text('${a['action']} (${a['resourceType']} #${a['resourceId']})'),
                  subtitle: Text('Actor #${a['actorUserId']} (${a['actorRole']}) • ${a['details'] ?? ''}'),
                ),
              ))
          .toList(),
    );
  }
}
