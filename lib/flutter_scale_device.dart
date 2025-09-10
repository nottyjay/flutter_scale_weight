import 'package:flutter_scale_device/flutter_scale_device_callback.dart';

import 'flutter_scale_device_platform_interface.dart';

class FlutterScaleDevice {
  void addCallback(FlutterScaleDeviceCallback callback) {
    FlutterScaleDevicePlatform.instance.addCallback(callback);
  }

  Future<List<String>> initDevice() {
    return FlutterScaleDevicePlatform.instance.initDevice();
  }

  Future<List<String>> getDeviceList() {
    return FlutterScaleDevicePlatform.instance.getDeviceList();
  }

  Future<void> connect(String deviceId) {
    return FlutterScaleDevicePlatform.instance.connect(deviceId);
  }

  Future<void> disconnect() {
    return FlutterScaleDevicePlatform.instance.disconnect();
  }

  Future<void> startListen() {
    return FlutterScaleDevicePlatform.instance.startListen();
  }
}
