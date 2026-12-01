import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../../core/auth/auth_provider.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/ott_widgets.dart';
import '../auth/auth_screen.dart';

class ProfileScreen extends StatefulWidget {
  const ProfileScreen({super.key});

  @override
  State<ProfileScreen> createState() => _ProfileScreenState();
}

class _ProfileScreenState extends State<ProfileScreen> {
  List<dynamic> _profiles = [];
  List<dynamic> _devices = [];
  List<dynamic> _tickets = [];
  List<dynamic> _notifications = [];
  Map<String, dynamic> _publicConfig = {};
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    setState(() => _loading = true);
    final auth = context.read<AuthProvider>();
    try {
      final cfg = await auth.api.get('/api/v1/platform/public') as Map<String, dynamic>;
      _publicConfig = cfg;
      if (auth.isAuthenticated) {
        _profiles = await auth.api.get('/api/v1/account/profiles') as List<dynamic>;
        _devices = await auth.api.get('/api/v1/account/devices') as List<dynamic>;
        _tickets = await auth.api.get('/api/v1/support/tickets/my') as List<dynamic>;
        _notifications = await auth.api.get('/api/v1/account/notifications') as List<dynamic>;
      }
    } catch (_) {}
    if (mounted) setState(() => _loading = false);
  }

  @override
  Widget build(BuildContext context) {
    final auth = context.watch<AuthProvider>();
    if (_loading) return const Center(child: CircularProgressIndicator());

    if (!auth.isAuthenticated) {
      return Center(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            const Text('Sign in to manage profiles, devices, support tickets, and DPDP privacy.'),
            const SizedBox(height: 12),
            ElevatedButton(
              onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => const AuthScreen())).then((_) => _load()),
              child: const Text('Sign In / Register'),
            ),
          ],
        ),
      );
    }

    return ListView(
      padding: const EdgeInsets.all(20),
      children: [
        Card(
          child: ListTile(
            leading: const CircleAvatar(child: Icon(Icons.person)),
            title: Text('${auth.fullName} (${auth.role})'),
            subtitle: Text('${auth.email} • Active Profile: ${auth.activeProfileName ?? 'Default'} (${auth.activeProfileAgeLimit})'),
            trailing: OutlinedButton(
              onPressed: () => auth.logout(),
              child: const Text('Sign Out'),
            ),
          ),
        ),
        const SizedBox(height: 16),
        SectionHeader(
          title: 'Viewer Profiles & Parental Controls',
          trailing: ElevatedButton.icon(
            onPressed: _createProfileDialog,
            icon: const Icon(Icons.add),
            label: const Text('Add Profile'),
          ),
        ),
        Wrap(
          spacing: 10,
          runSpacing: 10,
          children: _profiles.map((p) {
            final prof = p as Map<String, dynamic>;
            final active = prof['id'] == auth.activeProfileId;
            return ChoiceChip(
              label: Text('${prof['profileName']} (${prof['kidsProfile'] == true ? 'Kids U7' : prof['ageLimit']})'),
              selected: active,
              onSelected: (_) => auth.setActiveProfile(prof),
            );
          }).toList(),
        ),
        const SizedBox(height: 20),
        const SectionHeader(title: 'Active Devices'),
        ..._devices.map((d) => Card(
              margin: const EdgeInsets.only(bottom: 8),
              child: ListTile(
                leading: const Icon(Icons.devices),
                title: Text('${d['deviceName']} (${d['platform']})'),
                subtitle: Text('IP: ${d['ipAddress'] ?? 'N/A'}'),
                trailing: TextButton(
                  onPressed: () async {
                    await auth.api.delete('/api/v1/account/devices/${d['id']}');
                    _load();
                  },
                  child: const Text('Remove'),
                ),
              ),
            )),
        const SizedBox(height: 20),
        SectionHeader(
          title: 'Support & IT Rules 2021 Grievance Redressal',
          trailing: ElevatedButton.icon(
            onPressed: _createTicketDialog,
            icon: const Icon(Icons.support_agent),
            label: const Text('New Ticket / Grievance'),
          ),
        ),
        Card(
          color: AppTheme.surfaceElevated,
          child: Padding(
            padding: const EdgeInsets.all(14),
            child: Text(
              'Grievance Officer: ${_publicConfig['legal.grievance_officer_name'] ?? 'Grievance Officer'} | '
              'Email: ${_publicConfig['legal.grievance_officer_email'] ?? 'grievance@senox.in'} | '
              'Address: ${_publicConfig['legal.grievance_officer_address'] ?? 'Bengaluru, India'}',
              style: const TextStyle(fontSize: 12, color: AppTheme.textSecondary),
            ),
          ),
        ),
        const SizedBox(height: 8),
        ..._tickets.map((t) => Card(
              margin: const EdgeInsets.only(bottom: 8),
              child: ListTile(
                title: Text('[${t['category']}] ${t['subject']}'),
                subtitle: Text('Status: ${t['status']} • Priority: ${t['priority']}'),
              ),
            )),
        const SizedBox(height: 20),
        const SectionHeader(title: 'Notifications'),
        ..._notifications.take(8).map((n) => Card(
              margin: const EdgeInsets.only(bottom: 6),
              child: ListTile(
                title: Text(n['title'].toString()),
                subtitle: Text('${n['channel']} • ${n['body']}'),
              ),
            )),
        const SizedBox(height: 20),
        const SectionHeader(title: 'DPDP Act 2023 Privacy Controls'),
        Wrap(
          spacing: 12,
          children: [
            OutlinedButton.icon(
              onPressed: _exportData,
              icon: const Icon(Icons.download),
              label: const Text('Export My Data (DPDP)'),
            ),
            OutlinedButton.icon(
              style: OutlinedButton.styleFrom(foregroundColor: AppTheme.error),
              onPressed: _deleteAccount,
              icon: const Icon(Icons.delete_forever),
              label: const Text('Delete Account'),
            ),
          ],
        ),
      ],
    );
  }

  Future<void> _createProfileDialog() async {
    final nameCtrl = TextEditingController();
    final pinCtrl = TextEditingController();
    bool kids = false;
    String ageLimit = 'A';
    final auth = context.read<AuthProvider>();

    await showDialog(
      context: context,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setD) => AlertDialog(
          title: const Text('Create Viewer Profile'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextField(controller: nameCtrl, decoration: const InputDecoration(labelText: 'Profile Name')),
              const SizedBox(height: 8),
              SwitchListTile(
                value: kids,
                title: const Text('Kids Profile (U7)'),
                onChanged: (v) => setD(() => kids = v),
              ),
              if (!kids)
                DropdownButtonFormField<String>(
                  initialValue: ageLimit,
                  items: ['U', 'U7', 'U13', 'U16', 'A']
                      .map((a) => DropdownMenuItem(value: a, child: Text('Max Age: $a')))
                      .toList(),
                  onChanged: (v) => setD(() => ageLimit = v ?? 'A'),
                ),
              const SizedBox(height: 8),
              TextField(controller: pinCtrl, obscureText: true, decoration: const InputDecoration(labelText: 'Parental PIN (optional)')),
            ],
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
            ElevatedButton(
              onPressed: () async {
                await auth.api.post('/api/v1/account/profiles', {
                  'profileName': nameCtrl.text.trim(),
                  'kidsProfile': kids,
                  'ageLimit': ageLimit,
                  'parentalPin': pinCtrl.text.trim(),
                });
                if (ctx.mounted) Navigator.pop(ctx);
                _load();
              },
              child: const Text('Save'),
            ),
          ],
        ),
      ),
    );
  }

  Future<void> _createTicketDialog() async {
    final subjCtrl = TextEditingController();
    final descCtrl = TextEditingController();
    String category = 'GRIEVANCE';
    final auth = context.read<AuthProvider>();

    await showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Raise Support / Grievance Ticket'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            DropdownButtonFormField<String>(
              initialValue: category,
              items: ['GRIEVANCE', 'BILLING', 'PLAYBACK', 'CONTENT', 'ACCOUNT']
                  .map((c) => DropdownMenuItem(value: c, child: Text(c)))
                  .toList(),
              onChanged: (v) => category = v ?? 'GRIEVANCE',
            ),
            const SizedBox(height: 8),
            TextField(controller: subjCtrl, decoration: const InputDecoration(labelText: 'Subject')),
            const SizedBox(height: 8),
            TextField(controller: descCtrl, maxLines: 3, decoration: const InputDecoration(labelText: 'Details')),
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
          ElevatedButton(
            onPressed: () async {
              await auth.api.post('/api/v1/support/tickets', {
                'category': category,
                'subject': subjCtrl.text.trim(),
                'description': descCtrl.text.trim(),
                'priority': 'HIGH',
              });
              if (ctx.mounted) Navigator.pop(ctx);
              _load();
            },
            child: const Text('Submit'),
          ),
        ],
      ),
    );
  }

  Future<void> _exportData() async {
    final auth = context.read<AuthProvider>();
    final json = await auth.api.post('/api/v1/account/dpdp/export');
    if (!mounted) return;
    showDialog(
      context: context,
      builder: (_) => AlertDialog(
        title: const Text('DPDP Data Export'),
        content: SingleChildScrollView(child: SelectableText(json.toString())),
        actions: [TextButton(onPressed: () => Navigator.pop(context), child: const Text('Close'))],
      ),
    );
  }

  Future<void> _deleteAccount() async {
    final auth = context.read<AuthProvider>();
    await auth.api.delete('/api/v1/account/dpdp/delete');
    await auth.logout();
  }
}
