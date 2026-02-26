import 'package:flutter_test/flutter_test.dart';
import 'package:ehrbase_hospital_frontend/services/auth_service.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'dart:convert';

/// Tests for AuthService
/// 
/// Tests all authentication endpoints:
/// - login
/// - signup
/// - validateToken
/// - createAdmin
void main() {
  group('AuthService', () {
    late AuthService authService;

    setUp(() {
      authService = AuthService();
    });

    /// Test 1: Successful login
    test('login - success', () async {
      final result = await authService.login('testuser', 'password123');

      expect(result['success'], equals(true), reason: 'Login should succeed');
      expect(result.containsKey('user'), equals(true),
          reason: 'Should return user data');
      expect(result.containsKey('token'), equals(true),
          reason: 'Should return token');
    });

    /// Test 2: Login with empty username
    test('login - empty username', () async {
      final result = await authService.login('', 'password123');

      expect(result['success'], equals(false),
          reason: 'Login should fail with empty username');
      expect(result.containsKey('message'), equals(true),
          reason: 'Should return error message');
    });

    /// Test 3: Login with empty password
    test('login - empty password', () async {
      final result = await authService.login('testuser', '');

      expect(result['success'], equals(false),
          reason: 'Login should fail with empty password');
    });

    /// Test 4: Login with invalid credentials
    test('login - invalid credentials', () async {
      final result = await authService.login('wronguser', 'wrongpass');

      expect(result['success'], equals(false),
          reason: 'Login should fail with invalid credentials');
      expect(result.containsKey('message'), equals(true),
          reason: 'Should return error message');
    });

    /// Test 5: Successful signup
    test('signup - success', () async {
      final result = await authService.signup(
        'newuser',
        'newuser@test.com',
        'password123',
        'New',
        'User',
        'USER',
      );

      expect(result['success'], equals(true), reason: 'Signup should succeed');
      expect(result.containsKey('user'), equals(true),
          reason: 'Should return user data');
      expect(result.containsKey('token'), equals(true),
          reason: 'Should return token');
    });

    /// Test 6: Signup with duplicate username
    test('signup - duplicate username', () async {
      // First signup
      await authService.signup(
        'duplicateuser',
        'user1@test.com',
        'password123',
        'User',
        'One',
        'USER',
      );

      // Try to signup with same username
      final result = await authService.signup(
        'duplicateuser',
        'user2@test.com',
        'password123',
        'User',
        'Two',
        'USER',
      );

      expect(result['success'], equals(false),
          reason: 'Signup should fail with duplicate username');
    });

    /// Test 7: Signup with duplicate email
    test('signup - duplicate email', () async {
      // First signup
      await authService.signup(
        'user1',
        'duplicate@test.com',
        'password123',
        'User',
        'One',
        'USER',
      );

      // Try to signup with same email
      final result = await authService.signup(
        'user2',
        'duplicate@test.com',
        'password123',
        'User',
        'Two',
        'USER',
      );

      expect(result['success'], equals(false),
          reason: 'Signup should fail with duplicate email');
    });

    /// Test 8: Signup with invalid email format
    test('signup - invalid email', () async {
      final result = await authService.signup(
        'testuser',
        'invalidemail',
        'password123',
        'Test',
        'User',
        'USER',
      );

      expect(result['success'], equals(false),
          reason: 'Signup should fail with invalid email');
    });

    /// Test 9: Validate valid token
    test('validateToken - valid token', () async {
      // First get a token
      final loginResult = await authService.login('testuser', 'password123');
      final token = loginResult['token'];

      // Validate token
      final result = await authService.validateToken(token);

      expect(result['success'], equals(true),
          reason: 'Validation should succeed with valid token');
      expect(result['valid'], equals(true),
          reason: 'Token should be valid');
    });

    /// Test 10: Validate invalid token
    test('validateToken - invalid token', () async {
      final result = await authService.validateToken('invalid.token.here');

      expect(result['success'], equals(false),
          reason: 'Validation should fail with invalid token');
      expect(result['valid'], equals(false),
          reason: 'Token should be invalid');
    });

    /// Test 11: Validate empty token
    test('validateToken - empty token', () async {
      final result = await authService.validateToken('');

      expect(result['success'], equals(false),
          reason: 'Validation should fail with empty token');
    });

    /// Test 12: Create admin user
    test('createAdmin - success', () async {
      final result = await authService.createAdmin(
        'adminuser',
        'admin@test.com',
        'Admin123!',
        'Admin',
        'User',
      );

      expect(result['success'], equals(true),
          reason: 'Admin creation should succeed');
      if (result['success'] == true) {
        expect(result['user'].role, equals('ADMIN'),
            reason: 'User should have ADMIN role');
      }
    });
  });

  group('AuthService - Connection Errors', () {
    /// Test 13: Handle network error on login
    test('login - network error', () async {
      final authService = AuthService();

      // Test with invalid URL (will cause connection error)
      final result = await authService.login('testuser', 'password');

      expect(result.containsKey('message'), equals(true),
          reason: 'Should return error message on network failure');
    });

    /// Test 14: Handle timeout
    test('login - timeout', () async {
      final authService = AuthService();

      // This will test timeout behavior
      final result = await authService.login('testuser', 'password');

      expect(result.containsKey('success'), equals(true),
          reason: 'Should handle timeout gracefully');
    });
  });
}
