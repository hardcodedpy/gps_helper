// import 'gps_helper_platform_interface.dart';

// class GpsHelper {
//   Future<String?> getPlatformVersion() {
//     return GpsHelperPlatform.instance.getPlatformVersion();
//   }
// }

import 'dart:async';
import 'package:flutter/services.dart';

class GpsHelper {
  static const MethodChannel _channel = MethodChannel('gps_helper');
  static const EventChannel _eventChannel = EventChannel('gps_helper/events');

  static Stream<Map<String, dynamic>>? _locationStream;

  /// Inicia localização com intervalo (ms), distância mínima (m) e provedor (gps ou network)
  static Future<void> start({
    int interval = 3000,
    double distanceFilter = 5.0,
    String provider = "gps", // pode ser "gps" ou "network"
  }) async {
    await _channel.invokeMethod('start', {
      "interval": interval,
      "distanceFilter": distanceFilter,
      "provider": provider == "network"
          ? "network"
          : "gps", // fallback para GPS se valor inválido
    });
  }

  static Future<void> requestPermissions() async {
    await _channel.invokeMethod('requestPermissions');
    // final result = await _channel.invokeMethod('requestPermissions');
    // if (result is bool) return result;
    // return false;
  }

  static Future<void> stop() async {
    await _channel.invokeMethod('stop');
  }

  static Stream<Map<String, dynamic>> get onLocationChanged {
    _locationStream ??= _eventChannel.receiveBroadcastStream().map(
      (event) => Map<String, dynamic>.from(event),
    );
    return _locationStream!;
  }
}
