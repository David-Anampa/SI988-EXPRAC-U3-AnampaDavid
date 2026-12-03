import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:package_info_plus/package_info_plus.dart';
import 'package:sitra_luz/features/acerca_de/presentation/views/acerca_de_view.dart';

void main() {
  testWidgets(
    'AcercaDeView muestra versionName y buildNumber leídos en tiempo de ejecución',
    (WidgetTester tester) async {
      PackageInfo.setMockInitialValues(
        appName: 'SITRA-Luz',
        packageName: 'ap.sitra.luz.clinica',
        version: '1.0.1',
        buildNumber: '7',
        buildSignature: '',
      );

      await tester.pumpWidget(const MaterialApp(home: AcercaDeView()));
      await tester.pumpAndSettle();

      expect(find.text('Versión 1.0.1 (Compilación #7)'), findsOneWidget);
      expect(find.text('1.0.1'), findsOneWidget);
      expect(find.text('7'), findsOneWidget);
      expect(find.text('ap.sitra.luz.clinica'), findsOneWidget);
    },
  );
}
