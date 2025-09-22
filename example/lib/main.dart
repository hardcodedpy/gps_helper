import 'package:flutter/material.dart';
import 'package:google_maps_flutter/google_maps_flutter.dart';
import 'package:gps_helper/gps_helper.dart';

void main() => runApp(const MyApp());

class MyApp extends StatefulWidget {
  const MyApp({super.key});
  @override
  State<MyApp> createState() => _MyAppState();
}

class _MyAppState extends State<MyApp> {
  GoogleMapController? mapController;
  List<LatLng> routePoints = [];
  String info = "Esperando localização...";

  @override
  void initState() {
    super.initState();

    GpsHelper.requestPermissions().then((r) {
      GpsHelper.start(interval: 1000, distanceFilter: 3);

      GpsHelper.onLocationChanged.listen((loc) {
        setState(() {
          info =
              "Distância: ${loc['distanceMeters'].toStringAsFixed(1)} m | Tempo: ${loc['elapsedTimeSec']}s";

          // Atualiza lista de pontos da rota
          final List route = loc['route'];
          routePoints = route
              .map(
                (p) =>
                    LatLng(p['latitude'] as double, p['longitude'] as double),
              )
              .toList();

          // Centraliza a câmera no ponto mais recente
          if (routePoints.isNotEmpty && mapController != null) {
            mapController!.animateCamera(
              CameraUpdate.newLatLng(routePoints.last),
            );
          }
        });
      });
    });
  }

  @override
  void dispose() {
    GpsHelper.stop();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final polyline = Polyline(
      polylineId: const PolylineId('route'),
      points: routePoints,
      color: Colors.blue,
      width: 5,
    );

    return MaterialApp(
      home: Scaffold(
        appBar: AppBar(title: const Text('Rota no Mapa')),
        body: Column(
          children: [
            Container(
              padding: const EdgeInsets.all(8),
              child: Text(info, style: const TextStyle(fontSize: 16)),
            ),
            Expanded(
              child: GoogleMap(
                initialCameraPosition: const CameraPosition(
                  target: LatLng(-23.55052, -46.633308), // São Paulo fallback
                  zoom: 15,
                ),
                polylines: {polyline},
                myLocationEnabled: true,
                onMapCreated: (controller) => mapController = controller,
              ),
            ),
          ],
        ),
      ),
    );
  }
}
