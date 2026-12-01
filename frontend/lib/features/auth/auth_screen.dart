import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../../core/auth/auth_provider.dart';
import '../../core/theme/app_theme.dart';

class AuthScreen extends StatefulWidget {
  final VoidCallback? onSuccess;
  const AuthScreen({super.key, this.onSuccess});

  @override
  State<AuthScreen> createState() => _AuthScreenState();
}

class _AuthScreenState extends State<AuthScreen> {
  bool _isLogin = true;
  bool _mfaStep = false;
  bool _dpdpConsent = true;
  String _selectedRole = 'VIEWER';
  String? _error;
  String? _info;

  final _emailCtrl = TextEditingController();
  final _mobileCtrl = TextEditingController();
  final _passwordCtrl = TextEditingController();
  final _nameCtrl = TextEditingController();
  final _channelCtrl = TextEditingController();
  final _mfaCtrl = TextEditingController();

  @override
  Widget build(BuildContext context) {
    final auth = context.watch<AuthProvider>();
    return Scaffold(
      appBar: AppBar(title: Text(_isLogin ? 'Sign In to Senox OTT' : 'Create Senox Account')),
      body: Center(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(20),
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 460),
            child: Card(
              child: Padding(
                padding: const EdgeInsets.all(24),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Row(
                      children: [
                        Expanded(
                          child: ChoiceChip(
                            label: const Center(child: Text('Sign In')),
                            selected: _isLogin,
                            onSelected: (_) => setState(() {
                              _isLogin = true;
                              _mfaStep = false;
                              _error = null;
                            }),
                          ),
                        ),
                        const SizedBox(width: 10),
                        Expanded(
                          child: ChoiceChip(
                            label: const Center(child: Text('Register')),
                            selected: !_isLogin,
                            onSelected: (_) => setState(() {
                              _isLogin = false;
                              _mfaStep = false;
                              _error = null;
                            }),
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 20),
                    if (!_isLogin) ...[
                      DropdownButtonFormField<String>(
                        initialValue: _selectedRole,
                        decoration: const InputDecoration(labelText: 'Account Role'),
                        items: const [
                          DropdownMenuItem(value: 'VIEWER', child: Text('Viewer (Watch & Subscribe)')),
                          DropdownMenuItem(value: 'CREATOR', child: Text('Creator (Upload & Monetize)')),
                          DropdownMenuItem(value: 'ADVERTISER', child: Text('Advertiser (VAST Campaigns)')),
                        ],
                        onChanged: (v) => setState(() => _selectedRole = v ?? 'VIEWER'),
                      ),
                      const SizedBox(height: 12),
                      TextField(
                        controller: _nameCtrl,
                        decoration: const InputDecoration(labelText: 'Full Name'),
                      ),
                      const SizedBox(height: 12),
                      if (_selectedRole == 'CREATOR' || _selectedRole == 'ADVERTISER') ...[
                        TextField(
                          controller: _channelCtrl,
                          decoration: InputDecoration(
                            labelText: _selectedRole == 'CREATOR' ? 'Channel / Studio Name' : 'Company Name',
                          ),
                        ),
                        const SizedBox(height: 12),
                      ],
                    ],
                    TextField(
                      controller: _emailCtrl,
                      decoration: InputDecoration(
                        labelText: _isLogin ? 'Email or Mobile (+91...)' : 'Email Address',
                      ),
                    ),
                    if (!_isLogin) ...[
                      const SizedBox(height: 12),
                      TextField(
                        controller: _mobileCtrl,
                        decoration: const InputDecoration(labelText: 'Mobile Number (+91...)'),
                      ),
                    ],
                    const SizedBox(height: 12),
                    TextField(
                      controller: _passwordCtrl,
                      obscureText: true,
                      decoration: const InputDecoration(labelText: 'Password (min 8 characters)'),
                    ),
                    if (_mfaStep) ...[
                      const SizedBox(height: 12),
                      TextField(
                        controller: _mfaCtrl,
                        decoration: const InputDecoration(
                          labelText: 'Admin MFA Code / OTP',
                          helperText: 'Enter the 6-digit OTP or configured MFA code',
                        ),
                      ),
                    ],
                    if (!_isLogin) ...[
                      const SizedBox(height: 12),
                      CheckboxListTile(
                        value: _dpdpConsent,
                        contentPadding: EdgeInsets.zero,
                        controlAffinity: ListTileControlAffinity.leading,
                        title: const Text(
                          'I consent to personal data processing under the DPDP Act 2023 and accept the Terms & Privacy Policy.',
                          style: TextStyle(fontSize: 12),
                        ),
                        onChanged: (v) => setState(() => _dpdpConsent = v ?? false),
                      ),
                    ],
                    if (_error != null) ...[
                      const SizedBox(height: 10),
                      Text(_error!, style: const TextStyle(color: AppTheme.error)),
                    ],
                    if (_info != null) ...[
                      const SizedBox(height: 10),
                      Text(_info!, style: const TextStyle(color: AppTheme.success)),
                    ],
                    const SizedBox(height: 18),
                    ElevatedButton(
                      onPressed: auth.loading ? null : _submit,
                      child: auth.loading
                          ? const SizedBox(height: 18, width: 18, child: CircularProgressIndicator(strokeWidth: 2))
                          : Text(_isLogin ? (_mfaStep ? 'Verify MFA & Sign In' : 'Sign In') : 'Create Account'),
                    ),
                    if (_isLogin) ...[
                      const SizedBox(height: 10),
                      TextButton(
                        onPressed: _showOtpForgotPasswordDialog,
                        child: const Text('Forgot Password / Verify OTP'),
                      ),
                    ],
                  ],
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }

  Future<void> _submit() async {
    setState(() {
      _error = null;
      _info = null;
    });
    final auth = context.read<AuthProvider>();
    try {
      if (_isLogin) {
        final res = await auth.login(
          identifier: _emailCtrl.text.trim(),
          password: _passwordCtrl.text,
          mfaCode: _mfaStep ? _mfaCtrl.text.trim() : null,
        );
        if (res['mfaRequired'] == true) {
          setState(() {
            _mfaStep = true;
            _info = 'MFA required for Admin account. Enter your MFA code or OTP.';
          });
          return;
        }
      } else {
        await auth.register(
          email: _emailCtrl.text.trim(),
          mobile: _mobileCtrl.text.trim().isEmpty ? null : _mobileCtrl.text.trim(),
          password: _passwordCtrl.text,
          fullName: _nameCtrl.text.trim(),
          role: _selectedRole,
          channelName: _selectedRole == 'CREATOR' ? _channelCtrl.text.trim() : null,
          companyName: _selectedRole == 'ADVERTISER' ? _channelCtrl.text.trim() : null,
          dpdpConsentAccepted: _dpdpConsent,
        );
      }
      widget.onSuccess?.call();
      if (mounted && Navigator.canPop(context)) {
        Navigator.pop(context, true);
      }
    } catch (e) {
      setState(() => _error = e.toString());
    }
  }

  Future<void> _showOtpForgotPasswordDialog() async {
    final idCtrl = TextEditingController(text: _emailCtrl.text);
    final otpCtrl = TextEditingController();
    final passCtrl = TextEditingController();
    final auth = context.read<AuthProvider>();

    await showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('OTP Verification & Password Reset'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(controller: idCtrl, decoration: const InputDecoration(labelText: 'Email or Mobile')),
            const SizedBox(height: 8),
            ElevatedButton(
              onPressed: () async {
                try {
                  await auth.api.post('/api/v1/auth/otp/send', {
                    'identifier': idCtrl.text.trim(),
                    'channel': idCtrl.text.contains('@') ? 'EMAIL' : 'SMS',
                    'purpose': 'PASSWORD_RESET',
                  });
                  if (ctx.mounted) {
                    ScaffoldMessenger.of(ctx).showSnackBar(
                      const SnackBar(content: Text('OTP dispatched via Email/DLT SMS')),
                    );
                  }
                } catch (e) {
                  if (ctx.mounted) {
                    ScaffoldMessenger.of(ctx).showSnackBar(SnackBar(content: Text('$e')));
                  }
                }
              },
              child: const Text('Send Reset OTP'),
            ),
            const SizedBox(height: 8),
            TextField(controller: otpCtrl, decoration: const InputDecoration(labelText: 'OTP Code')),
            const SizedBox(height: 8),
            TextField(controller: passCtrl, obscureText: true, decoration: const InputDecoration(labelText: 'New Password')),
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Close')),
          ElevatedButton(
            onPressed: () async {
              try {
                await auth.api.post('/api/v1/auth/password/reset', {
                  'identifier': idCtrl.text.trim(),
                  'otpCode': otpCtrl.text.trim(),
                  'newPassword': passCtrl.text,
                });
                if (ctx.mounted) {
                  Navigator.pop(ctx);
                  ScaffoldMessenger.of(ctx).showSnackBar(
                    const SnackBar(content: Text('Password reset successful')),
                  );
                }
              } catch (e) {
                if (ctx.mounted) {
                  ScaffoldMessenger.of(ctx).showSnackBar(SnackBar(content: Text('$e')));
                }
              }
            },
            child: const Text('Reset Password'),
          ),
        ],
      ),
    );
  }
}
