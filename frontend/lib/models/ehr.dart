/// EHR (Electronic Health Record) model
class Ehr {
  final String? ehrId;
  final String? subjectId;
  final String? subjectNamespace;
  final String? timeCreated;
  final String? systemId;
  final String? status;
  final String? message;

  Ehr({
    this.ehrId,
    this.subjectId,
    this.subjectNamespace,
    this.timeCreated,
    this.systemId,
    this.status,
    this.message,
  });

  /// Create EHR from JSON
  factory Ehr.fromJson(Map<String, dynamic> json) {
    return Ehr(
      ehrId: json['ehrId'],
      subjectId: json['subjectId'],
      subjectNamespace: json['subjectNamespace'],
      timeCreated: json['timeCreated'],
      systemId: json['systemId'],
      status: json['status'],
      message: json['message'],
    );
  }

  /// Convert EHR to JSON
  Map<String, dynamic> toJson() {
    return {
      'ehrId': ehrId,
      'subjectId': subjectId,
      'subjectNamespace': subjectNamespace,
      'timeCreated': timeCreated,
      'systemId': systemId,
      'status': status,
      'message': message,
    };
  }

  /// Check if EHR is valid
  bool get isValid => ehrId != null && status == 'success';

  @override
  String toString() {
    return 'Ehr{ehrId: $ehrId, subjectId: $subjectId, status: $status}';
  }
}
