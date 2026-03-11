/// EHR (Electronic Health Record) model
class Ehr {
  final String ehrId;
  final String subjectId;
  final String subjectNamespace;
  final DateTime timeCreated;
  final String? systemId;
  final String status;
  final String? message;

  Ehr({
    required this.ehrId,
    required this.subjectId,
    required this.subjectNamespace,
    required this.timeCreated,
    this.systemId,
    required this.status,
    this.message,
  });

  /// Create EHR from JSON
  factory Ehr.fromJson(Map<String, dynamic> json) {
    // Parse timeCreated - can be ISO string or OffsetDateTime string
    DateTime parsedTime;
    try {
      if (json['timeCreated'] != null) {
        parsedTime = DateTime.parse(json['timeCreated'].toString());
      } else {
        parsedTime = DateTime.now();
      }
    } catch (e) {
      parsedTime = DateTime.now();
    }

    return Ehr(
      ehrId: json['ehrId']?.toString() ?? '',
      subjectId: json['subjectId']?.toString() ?? '',
      subjectNamespace: json['subjectNamespace']?.toString() ?? 'hospital',
      timeCreated: parsedTime,
      systemId: json['systemId']?.toString(),
      status: json['status']?.toString() ?? 'pending',
      message: json['message']?.toString(),
    );
  }

  /// Convert EHR to JSON
  Map<String, dynamic> toJson() {
    return {
      'ehrId': ehrId,
      'subjectId': subjectId,
      'subjectNamespace': subjectNamespace,
      'timeCreated': timeCreated.toIso8601String(),
      'systemId': systemId,
      'status': status,
      'message': message,
    };
  }

  /// Check if EHR is valid
  bool get isValid => ehrId.isNotEmpty && status == 'success';

  @override
  String toString() {
    return 'Ehr{ehrId: $ehrId, subjectId: $subjectId, status: $status}';
  }
}
