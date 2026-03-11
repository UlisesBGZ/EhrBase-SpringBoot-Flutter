import 'dart:convert';
import 'package:http/http.dart' as http;
import '../config/api_config.dart';
import '../models/user.dart';

/// Authentication service
/// Handles HTTP requests for authentication endpoints
class AuthService {
  /// Login user
  /// Returns a map with user data, access token, and refresh token on success
  Future<Map<String, dynamic>> login(String username, String password) async {
    try {
      final url = Uri.parse(ApiConfig.getUrl(ApiConfig.authLogin));
      final response = await http.post(
        url,
        headers: {'Content-Type': 'application/json'},
        body: jsonEncode({
          'username': username,
          'password': password,
        }),
      );

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        return {
          'success': true,
          'user': User.fromJson(data),
          'token': data['token'],
          'refreshToken': data['refreshToken'],
          'message': 'Login successful',
        };
      } else {
        final data = jsonDecode(response.body);
        return {
          'success': false,
          'message': data['message'] ?? 'Authentication failed',
        };
      }
    } catch (e) {
      return {
        'success': false,
        'message': 'Connection error: ${e.toString()}',
      };
    }
  }

  /// Register new user
  /// Returns a map with user data and token on success
  Future<Map<String, dynamic>> signup(
    String username,
    String email,
    String password,
    String firstName,
    String lastName,
    String role,
  ) async {
    try {
      final url = Uri.parse(ApiConfig.getUrl(ApiConfig.authSignup));
      final response = await http.post(
        url,
        headers: {'Content-Type': 'application/json'},
        body: jsonEncode({
          'username': username,
          'email': email,
          'password': password,
          'firstName': firstName,
          'lastName': lastName,
          'role': role,
        }),
      );

      if (response.statusCode == 201 || response.statusCode == 200) {
        final data = jsonDecode(response.body);
        return {
          'success': true,
          'user': User.fromJson(data),
          'token': data['token'],
          'message': 'Registration successful',
        };
      } else {
        final data = jsonDecode(response.body);
        return {
          'success': false,
          'message': data['message'] ?? 'Registration failed',
        };
      }
    } catch (e) {
      return {
        'success': false,
        'message': 'Connection error: ${e.toString()}',
      };
    }
  }

  /// Validate JWT token
  /// Returns true if token is valid
  Future<Map<String, dynamic>> validateToken(String token) async {
    try {
      final url = Uri.parse(ApiConfig.getUrl(ApiConfig.authValidate));
      final response = await http.get(
        url,
        headers: {
          'Content-Type': 'application/json',
          'Authorization': 'Bearer $token',
        },
      );

      if (response.statusCode == 200) {
        return {
          'success': true,
          'valid': true,
          'message': 'Token is valid',
        };
      } else {
        return {
          'success': false,
          'valid': false,
          'message': 'Invalid or expired token',
        };
      }
    } catch (e) {
      return {
        'success': false,
        'valid': false,
        'message': 'Connection error: ${e.toString()}',
      };
    }
  }

  /// Create admin user (for testing)
  Future<Map<String, dynamic>> createAdmin(
    String username,
    String email,
    String password,
    String firstName,
    String lastName,
  ) async {
    try {
      final url = Uri.parse(ApiConfig.getUrl(ApiConfig.authCreateAdmin));
      final response = await http.post(
        url,
        headers: {'Content-Type': 'application/json'},
        body: jsonEncode({
          'username': username,
          'email': email,
          'password': password,
          'firstName': firstName,
          'lastName': lastName,
        }),
      );

      if (response.statusCode == 201 || response.statusCode == 200) {
        final data = jsonDecode(response.body);
        return {
          'success': true,
          'user': User.fromJson(data),
          'token': data['token'],
          'message': 'Admin created successfully',
        };
      } else {
        final data = jsonDecode(response.body);
        return {
          'success': false,
          'message': data['message'] ?? 'Admin creation failed',
        };
      }
    } catch (e) {
      return {
        'success': false,
        'message': 'Connection error: ${e.toString()}',
      };
    }
  }
}
