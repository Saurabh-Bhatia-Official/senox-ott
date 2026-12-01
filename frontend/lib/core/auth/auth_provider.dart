import 'dart:convert';
import 'package:flutter/foundation.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../network/api_client.dart';

class AuthProvider extends ChangeNotifier {
  final ApiClient api = ApiClient();

  String? accessToken;
  String? refreshToken;
  int? userId;
  String? email;
  String? fullName;
  String? role;
  String? adminSubRole;
  String language = 'en';
  int? activeProfileId;
  String? activeProfileName;
  String activeProfileAgeLimit = 'A';
  bool activeProfileKids = false;
  bool loading = false;

  AuthProvider() {
    api.onRefreshToken = _tryRefresh;
  }

  bool get isAuthenticated => accessToken != null && accessToken!.isNotEmpty;
  bool get isCreator => role == 'CREATOR' || role == 'ADMIN';
  bool get isAdmin => role == 'ADMIN';
  bool get isAdvertiser => role == 'ADVERTISER' || role == 'ADMIN';

  Future<void> restoreSession() async {
    final prefs = await SharedPreferences.getInstance();
    accessToken = prefs.getString('senox_access_token');
    refreshToken = prefs.getString('senox_refresh_token');
    userId = prefs.getInt('senox_user_id');
    email = prefs.getString('senox_email');
    fullName = prefs.getString('senox_full_name');
    role = prefs.getString('senox_role');
    adminSubRole = prefs.getString('senox_admin_sub_role');
    language = prefs.getString('senox_lang') ?? 'en';
    api.accessToken = accessToken;
    api.refreshToken = refreshToken;
    notifyListeners();
  }

  Future<void> setLanguage(String lang) async {
    language = lang;
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString('senox_lang', lang);
    if (isAuthenticated) {
      try {
        await api.put('/api/v1/account/me', {'preferredLanguage': lang});
      } catch (_) {}
    }
    notifyListeners();
  }

  void setActiveProfile(Map<String, dynamic> profile) {
    activeProfileId = profile['id'] as int?;
    activeProfileName = profile['profileName']?.toString();
    activeProfileAgeLimit = profile['ageLimit']?.toString() ?? 'A';
    activeProfileKids = profile['kidsProfile'] == true;
    notifyListeners();
  }

  Future<Map<String, dynamic>> login({
    required String identifier,
    required String password,
    String? mfaCode,
  }) async {
    loading = true;
    notifyListeners();
    try {
      final data = await api.post('/api/v1/auth/login', {
        'identifier': identifier,
        'password': password,
        if (mfaCode != null && mfaCode.isNotEmpty) 'mfaCode': mfaCode,
        'deviceId': 'flutter-${defaultTargetPlatform.name}',
        'deviceName': 'Senox ${defaultTargetPlatform.name}',
        'platform': kIsWeb ? 'WEB' : defaultTargetPlatform.name.toUpperCase(),
      }) as Map<String, dynamic>;

      if (data['mfaRequired'] == true) {
        return data;
      }
      await _persistAuth(data);
      return data;
    } finally {
      loading = false;
      notifyListeners();
    }
  }

  Future<void> register({
    required String email,
    String? mobile,
    required String password,
    required String fullName,
    required String role,
    String? channelName,
    String? companyName,
    required bool dpdpConsentAccepted,
  }) async {
    loading = true;
    notifyListeners();
    try {
      final data = await api.post('/api/v1/auth/register', {
        'email': email,
        'mobile': mobile,
        'password': password,
        'fullName': fullName,
        'role': role,
        'channelName': channelName,
        'companyName': companyName,
        'preferredLanguage': language,
        'dpdpConsentAccepted': dpdpConsentAccepted,
      }) as Map<String, dynamic>;
      await _persistAuth(data);
    } finally {
      loading = false;
      notifyListeners();
    }
  }

  Future<void> logout() async {
    accessToken = null;
    refreshToken = null;
    userId = null;
    email = null;
    fullName = null;
    role = null;
    adminSubRole = null;
    activeProfileId = null;
    api.accessToken = null;
    api.refreshToken = null;
    final prefs = await SharedPreferences.getInstance();
    await prefs.clear();
    await prefs.setString('senox_lang', language);
    notifyListeners();
  }

  Future<bool> _tryRefresh() async {
    if (refreshToken == null || refreshToken!.isEmpty) return false;
    try {
      final data = await api.post('/api/v1/auth/refresh', {'refreshToken': refreshToken})
          as Map<String, dynamic>;
      await _persistAuth(data);
      return true;
    } catch (_) {
      await logout();
      return false;
    }
  }

  Future<void> _persistAuth(Map<String, dynamic> data) async {
    accessToken = data['accessToken']?.toString();
    refreshToken = data['refreshToken']?.toString();
    userId = (data['userId'] as num?)?.toInt();
    email = data['email']?.toString();
    fullName = data['fullName']?.toString();
    role = data['role']?.toString();
    adminSubRole = data['adminSubRole']?.toString();
    language = data['preferredLanguage']?.toString() ?? language;

    api.accessToken = accessToken;
    api.refreshToken = refreshToken;

    final prefs = await SharedPreferences.getInstance();
    if (accessToken != null) await prefs.setString('senox_access_token', accessToken!);
    if (refreshToken != null) await prefs.setString('senox_refresh_token', refreshToken!);
    if (userId != null) await prefs.setInt('senox_user_id', userId!);
    if (email != null) await prefs.setString('senox_email', email!);
    if (fullName != null) await prefs.setString('senox_full_name', fullName!);
    if (role != null) await prefs.setString('senox_role', role!);
    if (adminSubRole != null) await prefs.setString('senox_admin_sub_role', adminSubRole!);
    await prefs.setString('senox_lang', language);

    try {
      final profiles = await api.get('/api/v1/account/profiles') as List<dynamic>;
      if (profiles.isNotEmpty) {
        setActiveProfile(profiles.first as Map<String, dynamic>);
      }
    } catch (_) {}
  }

  String prettyJson(Object obj) => const JsonEncoder.withIndent('  ').convert(obj);
}
