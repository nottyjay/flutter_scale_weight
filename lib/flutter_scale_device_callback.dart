class FlutterScaleDeviceCallback {
  FlutterScaleDeviceCallback({this.onError, this.onData});

  final void Function(dynamic error)? onError;
  final void Function(dynamic data)? onData;
}
