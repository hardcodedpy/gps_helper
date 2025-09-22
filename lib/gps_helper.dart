
import 'gps_helper_platform_interface.dart';

class GpsHelper {
  Future<String?> getPlatformVersion() {
    return GpsHelperPlatform.instance.getPlatformVersion();
  }
}
