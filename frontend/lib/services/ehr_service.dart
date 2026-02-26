import 'dart:convert';
import 'package:http/http.dart' as http;
import '../config/api_config.dart';
import '../models/ehr.dart';
import '../models/composition.dart';

/// EHR service
/// Handles HTTP requests for EHR and Composition endpoints
class EhrService {
  final String? token;

  EhrService({this.token});

  /// Get headers with authorization
  Map<String, String> get _headers => {
        'Content-Type': 'application/json',
        if (token != null) 'Authorization': 'Bearer $token',
      };

  /// Create a new EHR
  Future<Map<String, dynamic>> createEhr(String subjectId) async {
    try {
      final url = Uri.parse(ApiConfig.getUrl(ApiConfig.ehrCreate));
      final response = await http.post(
        url,
        headers: _headers,
        body: jsonEncode({
          'subjectId': subjectId,
          'subjectNamespace': 'hospital',
        }),
      );

      if (response.statusCode == 201 || response.statusCode == 200) {
        final data = jsonDecode(response.body);
        return {
          'success': true,
          'ehr': Ehr.fromJson(data),
          'message': 'EHR created successfully',
        };
      } else {
        final data = jsonDecode(response.body);
        return {
          'success': false,
          'message': data['message'] ?? 'Failed to create EHR',
        };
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
      final response = await http.get(url, headers: _headers);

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

  /// Get EHR by subject ID
  Future<Map<String, dynamic>> getEhrBySubject(String subjectId) async {
    try {
      final url = Uri.parse(
          ApiConfig.getUrl(ApiConfig.ehrBySubject(subjectId)) +
              '?namespace=hospital');
      final response = await http.get(url, headers: _headers);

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
      final response = await http.post(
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
      final response = await http.get(url, headers: _headers);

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
      final response = await http.get(url, headers: _headers);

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
