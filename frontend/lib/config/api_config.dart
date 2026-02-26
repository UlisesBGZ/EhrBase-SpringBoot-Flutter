import 'dart:io' show Platform;
import 'package:flutter/foundation.dart' show kIsWeb;

/// API Configuration
/// Handles different base URLs for web and mobile platforms
class ApiConfig {
  // Default IP for local development
  static String _localIp = '192.168.1.100';

  /// Get the base URL based on the platform
  static String get baseUrl {
    if (kIsWeb) {
      // Web: use localhost
      return 'http://localhost:8081/api';
    } else {
      // Mobile: use local network IP
      return 'http://$_localIp:8081/api';
    }
  }

  /// Get EHRBase URL
  static String get ehrbaseUrl {
    if (kIsWeb) {
      return 'http://localhost:8080/ehrbase';
    } else {
      return 'http://$_localIp:8080/ehrbase';
    }
  }

  /// Update the local IP address (for mobile development)
  static void updateLocalIp(String ip) {
    _localIp = ip;
  }

  /// Get current local IP
  static String get localIp => _localIp;

  // API Endpoints
  static const String authLogin = '/auth/login';
  static const String authSignup = '/auth/signup';
  static const String authValidate = '/auth/validate';
  static const String authCreateAdmin = '/auth/create-admin';

  static const String users = '/users';
  static String userById(int id) => '/users/$id';
  static String toggleUserStatus(int id) => '/users/$id/toggle-status';

  static const String ehrCreate = '/ehr/create';
  static String ehrById(String id) => '/ehr/$id';
  static String ehrBySubject(String subjectId) => '/ehr/subject/$subjectId';
  static const String ehrComposition = '/ehr/composition';
  static String ehrCompositionById(String ehrId, String compositionId) =>
      '/ehr/$ehrId/composition/$compositionId';

  /// Get full URL for an endpoint
  static String getUrl(String endpoint) {
    return '$baseUrl$endpoint';
  }

  /// Print current configuration
  static void printConfig() {
    print('========================================');
    print('API Configuration');
    print('========================================');
    print('Platform: ${kIsWeb ? 'Web' : 'Mobile'}');
    print('Base URL: $baseUrl');
    print('EHRBase URL: $ehrbaseUrl');
    print('Local IP: $_localIp');
    print('========================================');
  }
}
