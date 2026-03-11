import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../providers/ehr_provider.dart';
import 'bmi_screen.dart';

/// Screen to create a new EHR
class CreateEhrScreen extends StatefulWidget {
  const CreateEhrScreen({super.key});

  @override
  State<CreateEhrScreen> createState() => _CreateEhrScreenState();
}

class _CreateEhrScreenState extends State<CreateEhrScreen> {
  final _formKey = GlobalKey<FormState>();
  final _subjectIdController = TextEditingController();
  final _patientNameController = TextEditingController();
  final _patientAgeController = TextEditingController();
  String? _selectedGender;

  @override
  void dispose() {
    _subjectIdController.dispose();
    _patientNameController.dispose();
    _patientAgeController.dispose();
    super.dispose();
  }

  Future<void> _handleCreateEhr() async {
    if (_formKey.currentState!.validate()) {
      final ehrProvider = Provider.of<EhrProvider>(context, listen: false);

      // Generate a UUID for subject ID (in production, this would come from patient system)
      final subjectId = _subjectIdController.text.trim();

      final success = await ehrProvider.createEhr(subjectId);

      if (!mounted) return;

      if (success) {
        if (!mounted) return;

        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(
            content: Text('EHR created successfully!'),
            backgroundColor: Colors.green,
          ),
        );

        // Preguntar si quiere registrar BMI
        final shouldRegisterBmi = await showDialog<bool>(
          context: context,
          builder: (context) => AlertDialog(
            title: const Text('Register BMI'),
            content: const Text(
                'Would you like to register BMI for this patient now?'),
            actions: [
              TextButton(
                onPressed: () => Navigator.pop(context, false),
                child: const Text('LATER'),
              ),
              FilledButton.icon(
                onPressed: () => Navigator.pop(context, true),
                icon: const Icon(Icons.monitor_weight),
                label: const Text('YES, REGISTER'),
              ),
            ],
          ),
        );

        if (mounted) {
          if (shouldRegisterBmi == true &&
              ehrProvider.selectedEhr?.ehrId != null) {
            // Navegar a pantalla BMI
            Navigator.of(context).pushReplacement(
              MaterialPageRoute(
                builder: (context) => BmiScreen(
                  ehrId: ehrProvider.selectedEhr!.ehrId.toString(),
                ),
              ),
            );
          } else {
            Navigator.of(context).pop(true); // Return true to indicate success
          }
        }
      } else {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(ehrProvider.errorMessage ?? 'Failed to create EHR'),
            backgroundColor: Colors.red,
          ),
        );
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Create New EHR'),
        elevation: 0,
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16.0),
        child: Form(
          key: _formKey,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // Info card
              Card(
                color: Colors.blue[50],
                child: Padding(
                  padding: const EdgeInsets.all(16.0),
                  child: Row(
                    children: [
                      Icon(Icons.info_outline, color: Colors.blue[700]),
                      const SizedBox(width: 12),
                      Expanded(
                        child: Text(
                          'Create a new Electronic Health Record for a patient',
                          style: TextStyle(color: Colors.blue[900]),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 24),

              // Patient Information Section
              Text(
                'Patient Information',
                style: Theme.of(context).textTheme.titleLarge?.copyWith(
                      fontWeight: FontWeight.bold,
                    ),
              ),
              const SizedBox(height: 16),

              // Subject ID field
              TextFormField(
                controller: _subjectIdController,
                decoration: InputDecoration(
                  labelText: 'Patient ID',
                  hintText: 'Enter unique patient identifier',
                  helperText:
                      'UUID format recommended (e.g., 550e8400-e29b-41d4)',
                  prefixIcon: const Icon(Icons.fingerprint),
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                ),
                validator: (value) {
                  if (value == null || value.isEmpty) {
                    return 'Please enter patient ID';
                  }
                  if (value.length < 3) {
                    return 'Patient ID must be at least 3 characters';
                  }
                  return null;
                },
              ),
              const SizedBox(height: 16),

              // Patient Name field
              TextFormField(
                controller: _patientNameController,
                decoration: InputDecoration(
                  labelText: 'Patient Name',
                  hintText: 'Enter patient full name',
                  prefixIcon: const Icon(Icons.person),
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                ),
                validator: (value) {
                  if (value == null || value.isEmpty) {
                    return 'Please enter patient name';
                  }
                  return null;
                },
              ),
              const SizedBox(height: 16),

              // Age field
              TextFormField(
                controller: _patientAgeController,
                keyboardType: TextInputType.number,
                decoration: InputDecoration(
                  labelText: 'Age',
                  hintText: 'Enter patient age',
                  prefixIcon: const Icon(Icons.cake),
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                ),
                validator: (value) {
                  if (value == null || value.isEmpty) {
                    return 'Please enter age';
                  }
                  final age = int.tryParse(value);
                  if (age == null || age < 0 || age > 150) {
                    return 'Please enter a valid age';
                  }
                  return null;
                },
              ),
              const SizedBox(height: 16),

              // Gender field - Dropdown
              DropdownButtonFormField<String>(
                value: _selectedGender,
                decoration: InputDecoration(
                  labelText: 'Gender',
                  prefixIcon: const Icon(Icons.wc),
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                ),
                hint: const Text('Select gender'),
                items: const [
                  DropdownMenuItem(
                    value: 'Male',
                    child: Text('Male'),
                  ),
                  DropdownMenuItem(
                    value: 'Female',
                    child: Text('Female'),
                  ),
                  DropdownMenuItem(
                    value: 'Other',
                    child: Text('Other'),
                  ),
                ],
                onChanged: (value) {
                  setState(() {
                    _selectedGender = value;
                  });
                },
                validator: (value) {
                  if (value == null || value.isEmpty) {
                    return 'Please select gender';
                  }
                  return null;
                },
              ),
              const SizedBox(height: 24),

              // EHR Settings Section
              Text(
                'EHR Settings',
                style: Theme.of(context).textTheme.titleLarge?.copyWith(
                      fontWeight: FontWeight.bold,
                    ),
              ),
              const SizedBox(height: 16),

              // Namespace info
              Card(
                child: ListTile(
                  leading: const Icon(Icons.domain),
                  title: const Text('Namespace'),
                  subtitle: const Text('hospital'),
                  trailing: Chip(
                    label: const Text('Default'),
                    backgroundColor: Colors.grey[200],
                  ),
                ),
              ),
              const SizedBox(height: 32),

              // Create button
              Consumer<EhrProvider>(
                builder: (context, ehrProvider, child) {
                  return SizedBox(
                    width: double.infinity,
                    height: 50,
                    child: ElevatedButton.icon(
                      onPressed:
                          ehrProvider.isLoading ? null : _handleCreateEhr,
                      icon: ehrProvider.isLoading
                          ? const SizedBox(
                              width: 20,
                              height: 20,
                              child: CircularProgressIndicator(
                                strokeWidth: 2,
                                color: Colors.white,
                              ),
                            )
                          : const Icon(Icons.add_circle_outline),
                      label: Text(
                        ehrProvider.isLoading ? 'Creating...' : 'CREATE EHR',
                        style: const TextStyle(
                          fontSize: 16,
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                      style: ElevatedButton.styleFrom(
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(12),
                        ),
                      ),
                    ),
                  );
                },
              ),
            ],
          ),
        ),
      ),
    );
  }
}
