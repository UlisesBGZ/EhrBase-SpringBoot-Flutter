/// Composition model
class Composition {
  final String? compositionId;
  final String? ehrId;
  final String? templateId;
  final String? startTime;
  final String? compositionName;
  final String? language;
  final String? territory;
  final Map<String, dynamic>? content;
  final String? status;
  final String? message;

  Composition({
    this.compositionId,
    this.ehrId,
    this.templateId,
    this.startTime,
    this.compositionName,
    this.language,
    this.territory,
    this.content,
    this.status,
    this.message,
  });

  /// Create Composition from JSON
  factory Composition.fromJson(Map<String, dynamic> json) {
    return Composition(
      compositionId: json['compositionId'],
      ehrId: json['ehrId'],
      templateId: json['templateId'],
      startTime: json['startTime'],
      compositionName: json['compositionName'],
      language: json['language'],
      territory: json['territory'],
      content: json['content'] as Map<String, dynamic>?,
      status: json['status'],
      message: json['message'],
    );
  }

  /// Convert Composition to JSON
  Map<String, dynamic> toJson() {
    return {
      'compositionId': compositionId,
      'ehrId': ehrId,
      'templateId': templateId,
      'startTime': startTime,
      'compositionName': compositionName,
      'language': language,
      'territory': territory,
      'content': content,
      'status': status,
      'message': message,
    };
  }

  /// Check if composition is valid
  bool get isValid => compositionId != null && status == 'success';

  @override
  String toString() {
    return 'Composition{compositionId: $compositionId, ehrId: $ehrId, templateId: $templateId, status: $status}';
  }
}
