import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../models/user.dart';
import '../services/auth_service.dart';

/// Authentication provider
/// Manages authentication state using Provider pattern
class AuthProvider with ChangeNotifier {
  final AuthService _authService = AuthService();

  User? _currentUser;
  String? _token;
  String? _refreshToken;
  bool _isAuthenticated = false;
  bool _isLoading = false;
  String? _errorMessage;

  // Getters
  User? get currentUser => _currentUser;
  String? get token => _token;
  String? get refreshToken => _refreshToken;
  bool get isAuthenticated => _isAuthenticated;
  bool get isLoading => _isLoading;
  String? get errorMessage => _errorMessage;

  /// Initialize provider (check for saved token)
  Future<void> initialize() async {
    _isLoading = true;
    notifyListeners();

    try {
      final prefs = await SharedPreferences.getInstance();
      final savedToken = prefs.getString('token');
      final savedUserJson = prefs.getString('user');

      if (savedToken != null && savedUserJson != null) {
        // Validate saved token
        final result = await _authService.validateToken(savedToken);

        if (result['success'] == true && result['valid'] == true) {
          _token = savedToken;
          // Parse saved user data if needed in the future
          _isAuthenticated = true;
        } else {
          // Token expired, clear storage
          await clearAuth();
        }
      }
    } catch (e) {
      _errorMessage = 'Initialization error: ${e.toString()}';
    }

    _isLoading = false;
    notifyListeners();
  }

  /// Login
  Future<bool> login(String username, String password) async {
    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final result = await _authService.login(username, password);

      if (result['success'] == true) {
        _currentUser = result['user'];
        _token = result['token'];
        _refreshToken = result['refreshToken'];
        _isAuthenticated = true;

        // Save to local storage
        await _saveAuth();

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
      _errorMessage = 'Login error: ${e.toString()}';
      _isLoading = false;
      notifyListeners();
      return false;
    }
  }

  /// Signup
  Future<bool> signup(
    String username,
    String email,
    String password,
    String firstName,
    String lastName,
    String role,
  ) async {
    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final result = await _authService.signup(
        username,
        email,
        password,
        firstName,
        lastName,
        role,
      );

      if (result['success'] == true) {
        _currentUser = result['user'];
        _token = result['token'];
        _isAuthenticated = true;

        // Save to local storage
        await _saveAuth();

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
      _errorMessage = 'Signup error: ${e.toString()}';
      _isLoading = false;
      notifyListeners();
      return false;
    }
  }

  /// Logout
  Future<void> logout() async {
    await clearAuth();
    _currentUser = null;
    _token = null;
    _isAuthenticated = false;
    _errorMessage = null;
    notifyListeners();
  }

  /// Save auth data to local storage
  Future<void> _saveAuth() async {
    try {
      final prefs = await SharedPreferences.getInstance();
      if (_token != null) {
        await prefs.setString('token', _token!);
      }
      if (_refreshToken != null) {
        await prefs.setString('refreshToken', _refreshToken!);
      }
      if (_currentUser != null) {
        await prefs.setString('user', _currentUser.toString());
      }
    } catch (e) {
      _errorMessage = 'Failed to save auth data: ${e.toString()}';
    }
  }

  /// Clear auth data from local storage
  Future<void> clearAuth() async {
    try {
      final prefs = await SharedPreferences.getInstance();
      await prefs.remove('token');
      await prefs.remove('refreshToken');
      await prefs.remove('user');
    } catch (e) {
      _errorMessage = 'Failed to clear auth data: ${e.toString()}';
    }
  }

  /// Clear error message
  void clearError() {
    _errorMessage = null;
    notifyListeners();
  }

  /// Check if user has role
  bool hasRole(String role) {
    return _currentUser?.role == role;
  }

  /// Check if user is admin
  bool get isAdmin => hasRole('ADMIN');

  /// Check if user is doctor
  bool get isDoctor => hasRole('DOCTOR');

  /// Check if user is nurse
  bool get isNurse => hasRole('NURSE');
}
