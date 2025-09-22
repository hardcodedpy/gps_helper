import 'package:flutter_test/flutter_test.dart';
import 'package:gps_helper/gps_helper.dart';
import 'package:gps_helper/gps_helper_platform_interface.dart';
import 'package:gps_helper/gps_helper_method_channel.dart';
import 'package:plugin_platform_interface/plugin_platform_interface.dart';

class MockGpsHelperPlatform
    with MockPlatformInterfaceMixin
    implements GpsHelperPlatform {

  @override
  Future<String?> getPlatformVersion() => Future.value('42');
}

void main() {
  final GpsHelperPlatform initialPlatform = GpsHelperPlatform.instance;

  test('$MethodChannelGpsHelper is the default instance', () {
    expect(initialPlatform, isInstanceOf<MethodChannelGpsHelper>());
  });

  test('getPlatformVersion', () async {
    GpsHelper gpsHelperPlugin = GpsHelper();
    MockGpsHelperPlatform fakePlatform = MockGpsHelperPlatform();
    GpsHelperPlatform.instance = fakePlatform;

    expect(await gpsHelperPlugin.getPlatformVersion(), '42');
  });
}
