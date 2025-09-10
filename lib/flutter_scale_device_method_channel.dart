import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';
import 'package:flutter_scale_device/flutter_scale_device_callback.dart';

import 'flutter_scale_device_platform_interface.dart';

/// An implementation of [FlutterScaleDevicePlatform] that uses method channels.
class MethodChannelFlutterScaleDevice extends FlutterScaleDevicePlatform {
  /// The method channel used to interact with the native platform.
  @visibleForTesting
  final methodChannel = const MethodChannel('flutter_scale_device');

  FlutterScaleDeviceCallback? callback;

  MethodChannelFlutterScaleDevice() {
    methodChannel.setMethodCallHandler(callbackListener);
  }

  void addCallback(FlutterScaleDeviceCallback callback) {
    this.callback = callback;
  }

  Future<void> callbackListener(MethodCall call) async {
    String method = call.method.replaceFirst(
      "flutter_scale_device_callback_",
      "",
    );

    if (method == 'error') {
      callback?.onError?.call(call.arguments);
      // debugPrint(call.arguments.toString());
    } else if (method == 'weight') {
      var weight = call.arguments as double;
      callback?.onData?.call(weight * 1000);
      // debugPrint(call.arguments.toString());
    }
  }

  @override
  Future<List<String>> initDevice() async {
    final List<dynamic>? devices = await methodChannel.invokeMethod<List>(
      'init',
    );
    return devices?.cast<String>() ?? [];
  }

  @override
  Future<List<String>> getDeviceList() async {
    final List<dynamic>? devices = await methodChannel.invokeMethod<List>(
      'getDevices',
    );
    return devices?.cast<String>() ?? [];
  }

  @override
  Future<void> connect(String deviceId) async {
    await methodChannel.invokeMethod<void>('selectDevice', deviceId);
  }

  @override
  Future<void> disconnect() async {
    await methodChannel.invokeMethod<void>('stopListen');
  }

  @override
  Future<void> startListen() async {
    await methodChannel.invokeMethod<void>('startListen');
  }
}
