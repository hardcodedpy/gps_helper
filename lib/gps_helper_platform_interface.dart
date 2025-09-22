import 'package:plugin_platform_interface/plugin_platform_interface.dart';

import 'gps_helper_method_channel.dart';

abstract class GpsHelperPlatform extends PlatformInterface {
  /// Constructs a GpsHelperPlatform.
  GpsHelperPlatform() : super(token: _token);

  static final Object _token = Object();

  static GpsHelperPlatform _instance = MethodChannelGpsHelper();

  /// The default instance of [GpsHelperPlatform] to use.
  ///
  /// Defaults to [MethodChannelGpsHelper].
  static GpsHelperPlatform get instance => _instance;

  /// Platform-specific implementations should set this with their own
  /// platform-specific class that extends [GpsHelperPlatform] when
  /// they register themselves.
  static set instance(GpsHelperPlatform instance) {
    PlatformInterface.verifyToken(instance, _token);
    _instance = instance;
  }

  Future<String?> getPlatformVersion() {
    throw UnimplementedError('platformVersion() has not been implemented.');
  }
}
