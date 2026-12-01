import 'dart:convert';
import 'dart:typed_data';
import 'package:http/http.dart' as http;
import '../config/app_config.dart';

class ApiException implements Exception {
  final int statusCode;
  final String message;
  ApiException(this.statusCode, this.message);

  @override
  String toString() => message;
}

class ApiClient {
  String? accessToken;
  String? refreshToken;
  Future<bool> Function()? onRefreshToken;

  Uri _uri(String path, [Map<String, String>? query]) {
    final base = AppConfig.apiBaseUrl.endsWith('/')
        ? AppConfig.apiBaseUrl.substring(0, AppConfig.apiBaseUrl.length - 1)
        : AppConfig.apiBaseUrl;
    return Uri.parse('$base$path').replace(queryParameters: query);
  }

  Map<String, String> _headers() {
    final h = <String, String>{'Content-Type': 'application/json'};
    if (accessToken != null && accessToken!.isNotEmpty) {
      h['Authorization'] = 'Bearer $accessToken';
    }
    return h;
  }

  Future<dynamic> get(String path, {Map<String, String>? query}) async {
    return _execute(() => http.get(_uri(path, query), headers: _headers()));
  }

  Future<dynamic> post(String path, [Object? body]) async {
    return _execute(() => http.post(
          _uri(path),
          headers: _headers(),
          body: body == null ? null : jsonEncode(body),
        ));
  }

  Future<dynamic> put(String path, [Object? body]) async {
    return _execute(() => http.put(
          _uri(path),
          headers: _headers(),
          body: body == null ? null : jsonEncode(body),
        ));
  }

  Future<dynamic> patch(String path, [Object? body]) async {
    return _execute(() => http.patch(
          _uri(path),
          headers: _headers(),
          body: body == null ? null : jsonEncode(body),
        ));
  }

  Future<dynamic> delete(String path) async {
    return _execute(() => http.delete(_uri(path), headers: _headers()));
  }

  Future<Map<String, dynamic>> uploadToImageKitOrBackend({
    required Uint8List bytes,
    required String fileName,
    String folder = '/senox/media',
  }) async {
    final authData = await get('/api/v1/media/imagekit-auth') as Map<String, dynamic>;
    final bool liveConfigured = authData['liveConfigured'] == true;
    if (liveConfigured) {
      final req = http.MultipartRequest('POST', Uri.parse(authData['uploadUrl'] as String));
      req.fields['publicKey'] = authData['publicKey'] as String;
      req.fields['signature'] = authData['signature'] as String;
      req.fields['expire'] = authData['expire'].toString();
      req.fields['token'] = authData['token'] as String;
      req.fields['fileName'] = fileName;
      req.fields['folder'] = folder;
      req.fields['useUniqueFileName'] = 'true';
      req.files.add(http.MultipartFile.fromBytes('file', bytes, filename: fileName));
      final streamed = await req.send();
      final body = await streamed.stream.bytesToString();
      if (streamed.statusCode >= 200 && streamed.statusCode < 300) {
        return jsonDecode(body) as Map<String, dynamic>;
      }
      throw ApiException(streamed.statusCode, 'ImageKit upload error: $body');
    }

    // Backend proxy fallback
    final req = http.MultipartRequest('POST', _uri('/api/v1/media/upload'));
    if (accessToken != null && accessToken!.isNotEmpty) {
      req.headers['Authorization'] = 'Bearer $accessToken';
    }
    req.fields['folder'] = folder;
    req.files.add(http.MultipartFile.fromBytes('file', bytes, filename: fileName));
    final streamed = await req.send();
    final body = await streamed.stream.bytesToString();
    final parsed = jsonDecode(body) as Map<String, dynamic>;
    if (streamed.statusCode >= 200 && streamed.statusCode < 300 && parsed['success'] == true) {
      return parsed['data'] as Map<String, dynamic>;
    }
    throw ApiException(streamed.statusCode, parsed['message']?.toString() ?? 'Upload failed');
  }

  Future<dynamic> _execute(Future<http.Response> Function() call) async {
    var response = await call();
    if (response.statusCode == 401 && onRefreshToken != null) {
      final refreshed = await onRefreshToken!();
      if (refreshed) {
        response = await call();
      }
    }
    if (response.body.isEmpty) {
      if (response.statusCode >= 200 && response.statusCode < 300) return null;
      throw ApiException(response.statusCode, 'HTTP ${response.statusCode}');
    }
    final decoded = jsonDecode(response.body);
    if (decoded is Map<String, dynamic> && decoded.containsKey('success')) {
      if (decoded['success'] == true && response.statusCode < 400) {
        return decoded['data'];
      }
      throw ApiException(
        response.statusCode,
        decoded['message']?.toString() ?? 'Request failed',
      );
    }
    if (response.statusCode >= 200 && response.statusCode < 300) {
      return decoded;
    }
    throw ApiException(response.statusCode, response.body);
  }
}
