import 'package:http/http.dart' as http;
import './http_interceptor.dart';
import '../config/api_config.dart';

/// API Client singleton with automatic token refresh
///
/// Use this client for all HTTP requests to automatically
/// handle token refresh on 401 errors
///
/// @author Ulises BGZ
class ApiClient {
  static ApiClient? _instance;
  late AuthHttpClient _httpClient;

  ApiClient._internal() {
    _httpClient = AuthHttpClient(
      http.Client(),
      baseUrl: ApiConfig.baseUrl,
    );
  }

  /// Get singleton instance
  static ApiClient get instance {
    _instance ??= ApiClient._internal();
    return _instance!;
  }

  /// HTTP Client with automatic token refresh
  AuthHttpClient get client => _httpClient;

  /// Reset the client (useful for testing or forcing recreation)
  static void reset() {
    _instance?._httpClient.close();
    _instance = null;
  }
}
