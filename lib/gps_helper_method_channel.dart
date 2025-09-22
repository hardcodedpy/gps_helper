import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';

import 'gps_helper_platform_interface.dart';

/// An implementation of [GpsHelperPlatform] that uses method channels.
class MethodChannelGpsHelper extends GpsHelperPlatform {
  /// The method channel used to interact with the native platform.
  @visibleForTesting
  final methodChannel = const MethodChannel('gps_helper');

  @override
  Future<String?> getPlatformVersion() async {
    final version = await methodChannel.invokeMethod<String>('getPlatformVersion');
    return version;
  }
}
