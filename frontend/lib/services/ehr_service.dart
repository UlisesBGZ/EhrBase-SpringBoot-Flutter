import 'dart:convert';
import 'package:http/http.dart' as http;
import '../config/api_config.dart';
import '../models/ehr.dart';
import '../models/composition.dart';
import './api_client.dart';

/// EHR service
/// Handles HTTP requests for EHR and Composition endpoints
/// Uses ApiClient with automatic token refresh
class EhrService {
  /// Get HTTP client with automatic token refresh
  http.Client get _client => ApiClient.instance.client;

  /// Get headers for requests
  Map<String, String> get _headers => {
        'Content-Type': 'application/json',
      };

  /// Create a new EHR
  Future<Map<String, dynamic>> createEhr(String subjectId) async {
    try {
      final url = Uri.parse(ApiConfig.getUrl(ApiConfig.ehrCreate));
      final response = await _client.post(
        url,
        headers: _headers,
        body: jsonEncode({
          'subjectId': subjectId,
          'subjectNamespace': 'hospital',
        }),
      );

      if (response.statusCode == 201 || response.statusCode == 200) {
        if (response.body.isEmpty) {
          return {
            'success': false,
            'message': 'Server returned empty response',
          };
        }
        final data = jsonDecode(response.body);
        return {
          'success': true,
          'ehr': Ehr.fromJson(data),
          'message': 'EHR created successfully',
        };
      } else {
        try {
          final data = jsonDecode(response.body);
          return {
            'success': false,
            'message': data['message'] ??
                'Failed to create EHR (${response.statusCode})',
          };
        } catch (e) {
          return {
            'success': false,
            'message': 'Server error: ${response.statusCode}',
          };
        }
      }
    } catch (e) {
      return {
        'success': false,
        'message': 'Connection error: ${e.toString()}',
      };
    }
  }

  /// Get EHR by ID
  Future<Map<String, dynamic>> getEhrById(String ehrId) async {
    try {
      final url = Uri.parse(ApiConfig.getUrl(ApiConfig.ehrById(ehrId)));
      final response = await _client.get(url, headers: _headers);

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        return {
          'success': true,
          'ehr': Ehr.fromJson(data),
          'message': 'EHR retrieved successfully',
        };
      } else {
        final data = jsonDecode(response.body);
        return {
          'success': false,
          'message': data['message'] ?? 'EHR not found',
        };
      }
    } catch (e) {
      return {
        'success': false,
        'message': 'Connection error: ${e.toString()}',
      };
    }
  }

  /// Get all EHRs
  Future<Map<String, dynamic>> getAllEhrs() async {
    try {
      final url = Uri.parse(ApiConfig.getUrl('/ehr/all'));
      final response = await _client.get(url, headers: _headers);

      if (response.statusCode == 200) {
        final List<dynamic> data = jsonDecode(response.body);
        final List<Ehr> ehrs = data.map((json) => Ehr.fromJson(json)).toList();
        return {
          'success': true,
          'ehrs': ehrs,
          'message': 'EHRs retrieved successfully',
        };
      } else {
        return {
          'success': false,
          'message': 'Failed to retrieve EHRs (${response.statusCode})',
        };
      }
    } catch (e) {
      return {
        'success': false,
        'message': 'Connection error: ${e.toString()}',
      };
    }
  }

  /// Delete an EHR (admin only - for testing/development)
  Future<Map<String, dynamic>> deleteEhr(String ehrId) async {
    try {
      final url = Uri.parse(ApiConfig.getUrl('/ehr/$ehrId'));
      final response = await _client.delete(url, headers: _headers);

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        return {
          'success': true,
          'message': data['message'] ?? 'EHR deleted successfully',
        };
      } else if (response.statusCode == 403) {
        return {
          'success': false,
          'message': 'Permission denied. Admin role required.',
        };
      } else if (response.statusCode == 404) {
        return {
          'success': false,
          'message': 'EHR not found',
        };
      } else {
        final data = jsonDecode(response.body);
        return {
          'success': false,
          'message': data['message'] ?? 'Failed to delete EHR',
        };
      }
    } catch (e) {
      return {
        'success': false,
        'message': 'Connection error: ${e.toString()}',
      };
    }
  }

  /// Get EHR by subject ID
  Future<Map<String, dynamic>> getEhrBySubject(String subjectId) async {
    try {
      final url = Uri.parse(
          ApiConfig.getUrl(ApiConfig.ehrBySubject(subjectId)) +
              '?namespace=hospital');
      final response = await _client.get(url, headers: _headers);

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        return {
          'success': true,
          'ehr': Ehr.fromJson(data),
          'message': 'EHR found successfully',
        };
      } else {
        final data = jsonDecode(response.body);
        return {
          'success': false,
          'message': data['message'] ?? 'No EHR found for subject',
        };
      }
    } catch (e) {
      return {
        'success': false,
        'message': 'Connection error: ${e.toString()}',
      };
    }
  }

  /// Save a composition
  Future<Map<String, dynamic>> saveComposition(
    String ehrId,
    String templateId,
    Map<String, dynamic> content,
  ) async {
    try {
      final url = Uri.parse(ApiConfig.getUrl(ApiConfig.ehrComposition));
      final response = await _client.post(
        url,
        headers: _headers,
        body: jsonEncode({
          'ehrId': ehrId,
          'templateId': templateId,
          'content': content,
          'language': 'en',
          'territory': 'US',
        }),
      );

      if (response.statusCode == 201 || response.statusCode == 200) {
        final data = jsonDecode(response.body);
        return {
          'success': true,
          'composition': Composition.fromJson(data),
          'message': 'Composition saved successfully',
        };
      } else {
        final data = jsonDecode(response.body);
        return {
          'success': false,
          'message': data['message'] ?? 'Failed to save composition',
        };
      }
    } catch (e) {
      return {
        'success': false,
        'message': 'Connection error: ${e.toString()}',
      };
    }
  }

  /// Get composition by ID
  Future<Map<String, dynamic>> getComposition(
    String ehrId,
    String compositionId,
  ) async {
    try {
      final url = Uri.parse(
          ApiConfig.getUrl(ApiConfig.ehrCompositionById(ehrId, compositionId)));
      final response = await _client.get(url, headers: _headers);

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        return {
          'success': true,
          'composition': Composition.fromJson(data),
          'message': 'Composition retrieved successfully',
        };
      } else {
        final data = jsonDecode(response.body);
        return {
          'success': false,
          'message': data['message'] ?? 'Composition not found',
        };
      }
    } catch (e) {
      return {
        'success': false,
        'message': 'Connection error: ${e.toString()}',
      };
    }
  }

  /// Check EHR service health
  Future<Map<String, dynamic>> checkHealth() async {
    try {
      final url = Uri.parse(ApiConfig.getUrl('/ehr/health'));
      final response = await _client.get(url, headers: _headers);

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        return {
          'success': true,
          'data': data,
          'message': 'EHR service is healthy',
        };
      } else {
        return {
          'success': false,
          'message': 'EHR service is unavailable',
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
