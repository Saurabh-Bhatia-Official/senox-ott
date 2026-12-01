import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'core/auth/auth_provider.dart';
import 'core/theme/app_theme.dart';
import 'core/widgets/responsive_shell.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  final auth = AuthProvider();
  await auth.restoreSession();
  runApp(SenoxOttApp(authProvider: auth));
}

class SenoxOttApp extends StatelessWidget {
  final AuthProvider authProvider;
  const SenoxOttApp({super.key, required this.authProvider});

  @override
  Widget build(BuildContext context) {
    return ChangeNotifierProvider.value(
      value: authProvider,
      child: MaterialApp(
        title: 'Senox OTT',
        debugShowCheckedModeBanner: false,
        theme: AppTheme.darkTheme(),
        home: const ResponsiveShell(),
      ),
    );
  }
}
