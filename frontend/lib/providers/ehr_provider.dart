import 'package:flutter/material.dart';
import '../models/ehr.dart';
import '../services/ehr_service.dart';

/// EHR provider
/// Manages EHR state using Provider pattern
class EhrProvider with ChangeNotifier {
  final EhrService _ehrService = EhrService();
  List<Ehr> _ehrs = [];
  Ehr? _selectedEhr;
  bool _isLoading = false;
  String? _errorMessage;

  // Getters
  List<Ehr> get ehrs => _ehrs;
  Ehr? get selectedEhr => _selectedEhr;
  bool get isLoading => _isLoading;
  String? get errorMessage => _errorMessage;

  /// Create a new EHR
  Future<bool> createEhr(String subjectId) async {
    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final result = await _ehrService.createEhr(subjectId);

      if (result['success'] == true) {
        final newEhr = result['ehr'] as Ehr;
        _ehrs.add(newEhr);
        _selectedEhr = newEhr;
        _isLoading = false;
        notifyListeners();
        return true;
      } else {
        _errorMessage = result['message'];
        _isLoading = false;
        notifyListeners();
        return false;
      }
    } catch (e) {
      _errorMessage = 'Error creating EHR: ${e.toString()}';
      _isLoading = false;
      notifyListeners();
      return false;
    }
  }

  /// Get EHR by ID
  Future<bool> getEhrById(String ehrId) async {
    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final result = await _ehrService.getEhrById(ehrId);

      if (result['success'] == true) {
        _selectedEhr = result['ehr'] as Ehr;

        // Add to list if not already there
        final existingIndex = _ehrs.indexWhere((e) => e.ehrId == ehrId);
        if (existingIndex == -1) {
          _ehrs.add(_selectedEhr!);
        } else {
          _ehrs[existingIndex] = _selectedEhr!;
        }

        _isLoading = false;
        notifyListeners();
        return true;
      } else {
        _errorMessage = result['message'];
        _isLoading = false;
        notifyListeners();
        return false;
      }
    } catch (e) {
      _errorMessage = 'Error fetching EHR: ${e.toString()}';
      _isLoading = false;
      notifyListeners();
      return false;
    }
  }

  /// Clear selected EHR
  void clearSelectedEhr() {
    _selectedEhr = null;
    notifyListeners();
  }

  /// Clear all EHRs
  void clearAllEhrs() {
    _ehrs.clear();
    _selectedEhr = null;
    _errorMessage = null;
    notifyListeners();
  }

  /// Refresh EHRs list from backend
  Future<void> refreshEhrs() async {
    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final result = await _ehrService.getAllEhrs();

      if (result['success'] == true) {
        _ehrs = result['ehrs'] as List<Ehr>;
        _isLoading = false;
        notifyListeners();
      } else {
        _errorMessage = result['message'];
        _isLoading = false;
        notifyListeners();
      }
    } catch (e) {
      _errorMessage = 'Error loading EHRs: ${e.toString()}';
      _isLoading = false;
      notifyListeners();
    }
  }

  /// Delete an EHR (admin only)
  Future<bool> deleteEhr(String ehrId) async {
    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final result = await _ehrService.deleteEhr(ehrId);

      if (result['success'] == true) {
        // Remove from local list
        _ehrs.removeWhere((ehr) => ehr.ehrId == ehrId);

        // Clear selected if it was the deleted one
        if (_selectedEhr?.ehrId == ehrId) {
          _selectedEhr = null;
        }

        _isLoading = false;
        notifyListeners();
        return true;
      } else {
        _errorMessage = result['message'];
        _isLoading = false;
        notifyListeners();
        return false;
      }
    } catch (e) {
      _errorMessage = 'Error deleting EHR: ${e.toString()}';
      _isLoading = false;
      notifyListeners();
      return false;
    }
  }
}
