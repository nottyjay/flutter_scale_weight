import 'package:flutter_scale_device/flutter_scale_device_callback.dart';
import 'package:plugin_platform_interface/plugin_platform_interface.dart';

import 'flutter_scale_device_method_channel.dart';

abstract class FlutterScaleDevicePlatform extends PlatformInterface {
  /// Constructs a FlutterScaleDevicePlatform.
  FlutterScaleDevicePlatform() : super(token: _token);

  static final Object _token = Object();

  static FlutterScaleDevicePlatform _instance =
      MethodChannelFlutterScaleDevice();

  /// The default instance of [FlutterScaleDevicePlatform] to use.
  ///
  /// Defaults to [MethodChannelFlutterScaleDevice].
  static FlutterScaleDevicePlatform get instance => _instance;

  /// Platform-specific implementations should set this with their own
  /// platform-specific class that extends [FlutterScaleDevicePlatform] when
  /// they register themselves.
  static set instance(FlutterScaleDevicePlatform instance) {
    PlatformInterface.verifyToken(instance, _token);
    _instance = instance;
  }

  void addCallback(FlutterScaleDeviceCallback callback) {
    throw UnimplementedError('addCallback() has not been implemented.');
  }

  Future<List<String>> initDevice() {
    throw UnimplementedError('initDevice() has not been implemented.');
  }

  Future<List<String>> getDeviceList() {
    throw UnimplementedError('getDeviceList() has not been implemented.');
  }

  Future<void> connect(String deviceId) {
    throw UnimplementedError('connect() has not been implemented.');
  }

  Future<void> disconnect() {
    throw UnimplementedError('disconnect() has not been implemented.');
  }

  Future<void> startListen() {
    throw UnimplementedError('startListen() has not been implemented.');
  }
}
