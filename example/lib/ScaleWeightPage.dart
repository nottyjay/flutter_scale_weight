import 'package:flutter/material.dart';
import 'package:flutter_scale_device/flutter_scale_device.dart';
import 'package:flutter_scale_device/flutter_scale_device_callback.dart';
import 'dart:async';

class ScaleWeightPage extends StatefulWidget {
  const ScaleWeightPage({super.key});

  @override
  State<ScaleWeightPage> createState() => _ScaleWeightPageState();
}

class _ScaleWeightPageState extends State<ScaleWeightPage> {
  final _flutterScaleDevicePlugin = FlutterScaleDevice();

  List<String> devices = [];
  String? selectedDevice;
  double weight = 0.0;
  String weightUnit = 'kg';
  bool isReading = false;

  @override
  void initState() {
    super.initState();
    _flutterScaleDevicePlugin.addCallback(
      new FlutterScaleDeviceCallback(
        onError: (error) {
          print('onError: $error');
        },
        onData: (data) {
          setState(() {
            weight = data;
          });
        },
      ),
    );
    _flutterScaleDevicePlugin.initDevice().then((value) {
      setState(() {
        devices = List<String>.from(value);
        // 在获取设备列表后更新selectedDevice
        selectedDevice = devices.isNotEmpty ? devices[0] : null;
      });
    });
    // 初始化时不设置selectedDevice，等待设备列表加载完成后再设置
  }

  @override
  void dispose() {
    stopReading();
    super.dispose();
  }

  void connectDevice() {
    if (selectedDevice == null) return;

    _flutterScaleDevicePlugin.connect(selectedDevice!);
    // 这里实现连接设备的逻辑
    ScaffoldMessenger.of(
      context,
    ).showSnackBar(SnackBar(content: Text('正在连接设备: $selectedDevice')));
  }

  void startReading() {
    if (isReading) return;

    setState(() {
      isReading = true;
    });
    _flutterScaleDevicePlugin.startListen();
  }

  void stopReading() {
    setState(() {
      isReading = false;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Scale Weight Page')),
      body: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          children: [
            // 上方控制区域
            Card(
              elevation: 4,
              child: Padding(
                padding: const EdgeInsets.all(16.0),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                  children: [
                    // 下拉选择框
                    Expanded(
                      flex: 2,
                      child: DropdownButton<String>(
                        isExpanded: true,
                        hint: Text('请选择设备'),
                        value: devices.isEmpty ? null : selectedDevice,
                        onChanged: (String? newValue) {
                          setState(() {
                            selectedDevice = newValue;
                          });
                        },
                        items: devices.isEmpty
                            ? []
                            : devices.map<DropdownMenuItem<String>>((
                                String value,
                              ) {
                                return DropdownMenuItem<String>(
                                  value: value,
                                  child: Text(value),
                                );
                              }).toList(),
                      ),
                    ),
                    SizedBox(width: 8),
                    // 连接设备按钮
                    Expanded(
                      flex: 1,
                      child: ElevatedButton(
                        onPressed: connectDevice,
                        child: Text('连接设备'),
                      ),
                    ),
                    SizedBox(width: 8),
                    // 读数按钮
                    Expanded(
                      flex: 1,
                      child: ElevatedButton(
                        onPressed: isReading ? null : startReading,
                        child: Text('读数'),
                      ),
                    ),
                    SizedBox(width: 8),
                    // 停止读数按钮
                    Expanded(
                      flex: 1,
                      child: ElevatedButton(
                        onPressed: isReading ? stopReading : null,
                        child: Text('停止读数'),
                      ),
                    ),
                  ],
                ),
              ),
            ),

            SizedBox(height: 32),

            // 下方称重显示区域
            Expanded(
              child: Center(
                child: Column(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Text(
                      '净重($weightUnit)',
                      style: TextStyle(
                        fontSize: 18,
                        fontWeight: FontWeight.bold,
                      ),
                    ),
                    SizedBox(height: 16),
                    Text(
                      weight.toString(),
                      style: TextStyle(
                        fontSize: 48,
                        fontWeight: FontWeight.bold,
                      ),
                    ),
                    SizedBox(height: 8),
                    Text(
                      weight.toString(),
                      style: TextStyle(fontSize: 16, color: Colors.grey),
                    ),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
