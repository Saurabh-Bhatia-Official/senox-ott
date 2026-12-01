import 'package:flutter_test/flutter_test.dart';
import 'package:senox_ott/core/auth/auth_provider.dart';
import 'package:senox_ott/main.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() {
  testWidgets('SenoxOttApp renders responsive navigation and sign in button', (WidgetTester tester) async {
    SharedPreferences.setMockInitialValues({});
    final auth = AuthProvider();
    await auth.restoreSession();

    await tester.pumpWidget(SenoxOttApp(authProvider: auth));
    await tester.pump();

    expect(find.text('Senox OTT'), findsOneWidget);
    expect(find.text('Sign In'), findsOneWidget);
  });
}
