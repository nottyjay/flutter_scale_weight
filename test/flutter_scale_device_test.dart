import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_scale_device/flutter_scale_device.dart';
import 'package:flutter_scale_device/flutter_scale_device_platform_interface.dart';
import 'package:flutter_scale_device/flutter_scale_device_method_channel.dart';
import 'package:plugin_platform_interface/plugin_platform_interface.dart';

class MockFlutterScaleDevicePlatform
    with MockPlatformInterfaceMixin
    implements FlutterScaleDevicePlatform {

  @override
  Future<String?> getPlatformVersion() => Future.value('42');
}

void main() {
  final FlutterScaleDevicePlatform initialPlatform = FlutterScaleDevicePlatform.instance;

  test('$MethodChannelFlutterScaleDevice is the default instance', () {
    expect(initialPlatform, isInstanceOf<MethodChannelFlutterScaleDevice>());
  });

  test('getPlatformVersion', () async {
    FlutterScaleDevice flutterScaleDevicePlugin = FlutterScaleDevice();
    MockFlutterScaleDevicePlatform fakePlatform = MockFlutterScaleDevicePlatform();
    FlutterScaleDevicePlatform.instance = fakePlatform;

    expect(await flutterScaleDevicePlugin.getPlatformVersion(), '42');
  });
}
