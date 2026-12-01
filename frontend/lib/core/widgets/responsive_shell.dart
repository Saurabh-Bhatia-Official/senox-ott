import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../../features/admin/admin_portal_screen.dart';
import '../../features/advertiser/advertiser_portal_screen.dart';
import '../../features/auth/auth_screen.dart';
import '../../features/creator/creator_portal_screen.dart';
import '../../features/viewer/discover_screen.dart';
import '../../features/viewer/plans_screen.dart';
import '../../features/viewer/profile_screen.dart';
import '../../features/viewer/viewer_home_screen.dart';
import '../auth/auth_provider.dart';
import '../localization/app_strings.dart';
import '../theme/app_theme.dart';

class _NavDest {
  final String key;
  final IconData icon;
  final Widget screen;
  const _NavDest(this.key, this.icon, this.screen);
}

class ResponsiveShell extends StatefulWidget {
  const ResponsiveShell({super.key});

  @override
  State<ResponsiveShell> createState() => _ResponsiveShellState();
}

class _ResponsiveShellState extends State<ResponsiveShell> {
  int _selectedIndex = 0;

  @override
  Widget build(BuildContext context) {
    final auth = context.watch<AuthProvider>();
    final lang = auth.language;

    final destinations = <_NavDest>[
      const _NavDest('home', Icons.home_rounded, ViewerHomeScreen()),
      const _NavDest('discover', Icons.explore_rounded, DiscoverScreen()),
      const _NavDest('watchlist', Icons.bookmark_rounded, DiscoverScreen(watchlistOnly: true)),
      const _NavDest('plans', Icons.workspace_premium_rounded, PlansScreen()),
      const _NavDest('profile', Icons.person_rounded, ProfileScreen()),
      if (auth.isCreator)
        const _NavDest('creator_studio', Icons.video_call_rounded, CreatorPortalScreen()),
      if (auth.isAdmin)
        const _NavDest('admin_panel', Icons.admin_panel_settings_rounded, AdminPortalScreen()),
      if (auth.isAdvertiser)
        const _NavDest('advertiser_portal', Icons.campaign_rounded, AdvertiserPortalScreen()),
    ];

    final safeIdx = _selectedIndex >= destinations.length ? 0 : _selectedIndex;
    final current = destinations[safeIdx];
    final isMobile = ResponsiveBreakpoints.isMobile(context);
    final isDesktop = ResponsiveBreakpoints.isDesktop(context);

    return Scaffold(
      appBar: AppBar(
        title: Row(
          children: [
            const Icon(Icons.play_circle_filled, color: AppTheme.primary),
            const SizedBox(width: 8),
            Text(AppStrings.tr(lang, 'app_title'), style: const TextStyle(fontWeight: FontWeight.bold)),
          ],
        ),
        actions: [
          DropdownButton<String>(
            value: lang,
            underline: const SizedBox.shrink(),
            items: const [
              DropdownMenuItem(value: 'en', child: Text('EN')),
              DropdownMenuItem(value: 'hi', child: Text('हिन्दी')),
            ],
            onChanged: (v) {
              if (v != null) auth.setLanguage(v);
            },
          ),
          const SizedBox(width: 8),
          if (!auth.isAuthenticated)
            Padding(
              padding: const EdgeInsets.only(right: 12),
              child: ElevatedButton(
                onPressed: () => Navigator.push(context, MaterialPageRoute(builder: (_) => const AuthScreen())),
                child: Text(AppStrings.tr(lang, 'login')),
              ),
            )
          else
            Padding(
              padding: const EdgeInsets.only(right: 12),
              child: Chip(label: Text('${auth.fullName ?? 'User'} (${auth.role})')),
            ),
        ],
      ),
      body: Row(
        children: [
          if (!isMobile)
            NavigationRail(
              extended: isDesktop,
              backgroundColor: AppTheme.surface,
              selectedIndex: safeIdx,
              onDestinationSelected: (i) => setState(() => _selectedIndex = i),
              destinations: destinations
                  .map((d) => NavigationRailDestination(
                        icon: Icon(d.icon),
                        label: Text(AppStrings.tr(lang, d.key)),
                      ))
                  .toList(),
            ),
          Expanded(child: current.screen),
        ],
      ),
      bottomNavigationBar: isMobile
          ? NavigationBar(
              selectedIndex: safeIdx > 4 ? 0 : safeIdx,
              onDestinationSelected: (i) => setState(() => _selectedIndex = i),
              destinations: destinations
                  .take(5)
                  .map((d) => NavigationDestination(
                        icon: Icon(d.icon),
                        label: AppStrings.tr(lang, d.key),
                      ))
                  .toList(),
            )
          : null,
    );
  }
}
