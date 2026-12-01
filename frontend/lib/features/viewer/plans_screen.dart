import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../../core/auth/auth_provider.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/ott_widgets.dart';
import '../auth/auth_screen.dart';

class PlansScreen extends StatefulWidget {
  const PlansScreen({super.key});

  @override
  State<PlansScreen> createState() => _PlansScreenState();
}

class _PlansScreenState extends State<PlansScreen> {
  List<dynamic> _plans = [];
  Map<String, dynamic>? _mySub;
  List<dynamic> _transactions = [];
  String _paymentMethod = 'UPI';
  bool _autoRenew = true;
  final _couponCtrl = TextEditingController();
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
      final plans = await auth.api.get('/api/v1/plans') as List<dynamic>;
      Map<String, dynamic>? sub;
      List<dynamic> txns = [];
      if (auth.isAuthenticated) {
        sub = await auth.api.get('/api/v1/subscriptions/my') as Map<String, dynamic>;
        txns = await auth.api.get('/api/v1/payments/transactions') as List<dynamic>;
      }
      if (mounted) {
        setState(() {
          _plans = plans;
          _mySub = sub;
          _transactions = txns;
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
    final effectivePlan = _mySub?['effectivePlan'] as Map<String, dynamic>?;

    return Scaffold(
      appBar: Navigator.canPop(context) ? AppBar(title: const Text('Subscriptions & Billing')) : null,
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : ListView(
              padding: const EdgeInsets.all(20),
              children: [
                if (effectivePlan != null)
                  Card(
                    color: AppTheme.surfaceElevated,
                    child: ListTile(
                      leading: const Icon(Icons.verified, color: AppTheme.secondary),
                      title: Text('Active Plan: ${effectivePlan['name']} (${effectivePlan['maxResolution']})'),
                      subtitle: Text('Max concurrent streams: ${effectivePlan['maxConcurrentStreams']}'),
                      trailing: (effectivePlan['code'] != 'FREE')
                          ? OutlinedButton(
                              onPressed: _cancelSubscription,
                              child: const Text('Cancel Auto-Renew'),
                            )
                          : null,
                    ),
                  ),
                const SizedBox(height: 16),
                const SectionHeader(title: 'Choose Your Plan (INR + 18% GST)'),
                Wrap(
                  spacing: 12,
                  runSpacing: 8,
                  crossAxisAlignment: WrapCrossAlignment.center,
                  children: [
                    SizedBox(
                      width: 200,
                      child: DropdownButtonFormField<String>(
                        initialValue: _paymentMethod,
                        decoration: const InputDecoration(labelText: 'Payment Method'),
                        items: const [
                          DropdownMenuItem(value: 'UPI', child: Text('UPI / UPI AutoPay')),
                          DropdownMenuItem(value: 'CARD', child: Text('Credit / Debit Card')),
                          DropdownMenuItem(value: 'NET_BANKING', child: Text('Net Banking')),
                          DropdownMenuItem(value: 'WALLET', child: Text('Wallet')),
                        ],
                        onChanged: (v) => setState(() => _paymentMethod = v ?? 'UPI'),
                      ),
                    ),
                    SizedBox(
                      width: 200,
                      child: TextField(
                        controller: _couponCtrl,
                        decoration: const InputDecoration(labelText: 'Coupon Code (Optional)'),
                      ),
                    ),
                    FilterChip(
                      label: const Text('RBI E-Mandate Auto-Renew'),
                      selected: _autoRenew,
                      onSelected: (v) => setState(() => _autoRenew = v),
                    ),
                  ],
                ),
                const SizedBox(height: 16),
                Wrap(
                  spacing: 14,
                  runSpacing: 14,
                  children: _plans.map((p) {
                    final plan = p as Map<String, dynamic>;
                    return SizedBox(
                      width: 290,
                      child: Card(
                        child: Padding(
                          padding: const EdgeInsets.all(18),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(plan['name'].toString(),
                                  style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
                              const SizedBox(height: 6),
                              Text('₹${plan['priceInr']} / ${plan['billingCycle']}',
                                  style: const TextStyle(fontSize: 22, color: AppTheme.secondary, fontWeight: FontWeight.bold)),
                              const SizedBox(height: 8),
                              Text(plan['description']?.toString() ?? '',
                                  style: const TextStyle(color: AppTheme.textSecondary, fontSize: 13)),
                              const SizedBox(height: 10),
                              Text('• Resolution: ${plan['maxResolution']}'),
                              Text('• Streams: ${plan['maxConcurrentStreams']} concurrent'),
                              Text('• Premium Exclusive: ${plan['includesPremiumExclusive'] == true ? 'Yes' : 'No'}'),
                              const SizedBox(height: 14),
                              SizedBox(
                                width: double.infinity,
                                child: ElevatedButton(
                                  onPressed: () => _subscribe(plan['id'] as int),
                                  child: Text(auth.isAuthenticated ? 'Activate Plan' : 'Sign In to Subscribe'),
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    );
                  }).toList(),
                ),
                if (_transactions.isNotEmpty) ...[
                  const SizedBox(height: 24),
                  const SectionHeader(title: 'GST Invoices & Transaction History'),
                  ..._transactions.map((t) => Card(
                        margin: const EdgeInsets.only(bottom: 8),
                        child: ListTile(
                          title: Text('${t['orderType']} • ₹${t['totalAmountInr']} (GST ₹${t['gstAmountInr']})'),
                          subtitle: Text('Invoice: ${t['gstInvoiceNumber'] ?? '-'} • ${t['paymentMethod']} • ${t['status']}'),
                          trailing: t['status'] == 'SUCCESS'
                              ? TextButton(
                                  onPressed: () => _requestRefund(t['id'] as int),
                                  child: const Text('Request Refund'),
                                )
                              : null,
                        ),
                      )),
                ],
              ],
            ),
    );
  }

  Future<void> _subscribe(int planId) async {
    final auth = context.read<AuthProvider>();
    if (!auth.isAuthenticated) {
      await Navigator.push(context, MaterialPageRoute(builder: (_) => const AuthScreen()));
      return;
    }
    try {
      await auth.api.post('/api/v1/subscriptions/checkout', {
        'planId': planId,
        'paymentMethod': _paymentMethod,
        'couponCode': _couponCtrl.text.trim().isEmpty ? null : _couponCtrl.text.trim(),
        'autoRenew': _autoRenew,
      });
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Subscription activated & GST invoice issued!')),
        );
      }
      _load();
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
    }
  }

  Future<void> _cancelSubscription() async {
    final auth = context.read<AuthProvider>();
    try {
      await auth.api.post('/api/v1/subscriptions/cancel');
      _load();
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
    }
  }

  Future<void> _requestRefund(int txnId) async {
    final auth = context.read<AuthProvider>();
    try {
      await auth.api.post('/api/v1/payments/refunds', {
        'transactionId': txnId,
        'reason': 'Viewer requested refund via billing portal',
      });
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Refund request submitted')));
      }
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
    }
  }
}
