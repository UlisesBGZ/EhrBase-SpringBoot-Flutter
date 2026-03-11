import 'package:http/http.dart' as http;
import 'package:shared_preferences/shared_preferences.dart';
import 'dart:convert';

/// HTTP Interceptor for automatic token refresh
///
/// Intercepts all HTTP requests and automatically refreshes
/// the access token when it expires (401/403 response)
///
/// @author Ulises BGZ
class AuthHttpClient extends http.BaseClient {
  final http.Client _inner;
  final String baseUrl;

  AuthHttpClient(this._inner, {required this.baseUrl});

  @override
  Future<http.StreamedResponse> send(http.BaseRequest request) async {
    // Add access token to request
    final token = await _getAccessToken();
    if (token != null) {
      request.headers['Authorization'] = 'Bearer $token';
    }

    // Send the request
    var response = await _inner.send(request);

    // If 401 Unauthorized or 403 Forbidden, try to refresh the token
    if (response.statusCode == 401 || response.statusCode == 403) {
      print('Token expired (${response.statusCode}), attempting refresh...');

      final refreshSuccess = await _refreshAccessToken();

      if (refreshSuccess) {
        print('Token refreshed successfully, retrying request');

        // Retry the original request with the new token
        final newToken = await _getAccessToken();
        if (newToken != null) {
          final newRequest = _copyRequest(request);
          newRequest.headers['Authorization'] = 'Bearer $newToken';
          response = await _inner.send(newRequest);
        }
      } else {
        print('Token refresh failed, user needs to login again');
        // Token refresh failed, user will need to login again
        await _clearAuth();
      }
    }

    return response;
  }

  /// Get access token from SharedPreferences
  Future<String?> _getAccessToken() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString('token');
  }

  /// Get refresh token from SharedPreferences
  Future<String?> _getRefreshToken() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString('refreshToken');
  }

  /// Refresh the access token using the refresh token
  Future<bool> _refreshAccessToken() async {
    try {
      final refreshToken = await _getRefreshToken();
      if (refreshToken == null) {
        print('No refresh token available');
        return false;
      }

      final response = await http.post(
        Uri.parse('$baseUrl/auth/refresh'),
        headers: {'Content-Type': 'application/json'},
        body: jsonEncode({'refreshToken': refreshToken}),
      );

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        final newAccessToken = data['token'];
        final newRefreshToken = data['refreshToken'];

        // Save the new tokens
        final prefs = await SharedPreferences.getInstance();
        await prefs.setString('token', newAccessToken);

        if (newRefreshToken != null) {
          await prefs.setString('refreshToken', newRefreshToken);
        }

        print('Access token refreshed successfully');
        return true;
      } else {
        print('Token refresh failed with status: ${response.statusCode}');
        return false;
      }
    } catch (e) {
      print('Error refreshing token: $e');
      return false;
    }
  }

  /// Clear authentication data
  Future<void> _clearAuth() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove('token');
    await prefs.remove('refreshToken');
    await prefs.remove('user');
  }

  /// Copy a request (for retrying after token refresh)
  http.BaseRequest _copyRequest(http.BaseRequest request) {
    http.BaseRequest requestCopy;

    if (request is http.Request) {
      requestCopy = http.Request(request.method, request.url)
        ..encoding = request.encoding
        ..bodyBytes = request.bodyBytes;
    } else if (request is http.MultipartRequest) {
      requestCopy = http.MultipartRequest(request.method, request.url)
        ..fields.addAll(request.fields)
        ..files.addAll(request.files);
    } else if (request is http.StreamedRequest) {
      throw Exception('Cannot copy StreamedRequest');
    } else {
      throw Exception('Unknown request type');
    }

    requestCopy
      ..persistentConnection = request.persistentConnection
      ..followRedirects = request.followRedirects
      ..maxRedirects = request.maxRedirects
      ..headers.addAll(request.headers);

    return requestCopy;
  }
}
