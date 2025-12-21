package com.d3code.flutter.plugin.flutter_scale_device;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.d3code.flutter.plugin.flutter_scale_device.utils.SerialportUtil;
import com.d3code.flutter.plugin.flutter_scale_device.utils.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.InvalidParameterException;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import android_serialport_api.SerialPort;
import android_serialport_api.SerialPortFinder;
import io.flutter.plugin.common.MethodCall;
import io.flutter.plugin.common.MethodChannel;

public class FlutterScaleDeviceService implements MethodChannel.MethodCallHandler {

  private MethodChannel channel;
  private String[] devices = null;
  private String device;
  private SerialPort mSerialPort = null;
  private OutputStream mOutputStream = null;
  private InputStream mInputStream = null;
  private Thread mReadThread; // 在子线程获取串口数据
  private boolean mWorking = false;
  private String rawdata;
  private String finalStr = "0";
  private Handler mainHandler = new Handler(Looper.getMainLooper());
  private final String CALLBACK_PREFIX = "flutter_scale_device_callback_";

  public FlutterScaleDeviceService(MethodChannel channel) {
    this.channel = channel;
    devices = new SerialPortFinder().getAllDevicesPath();
  }

  @Override
  public void onMethodCall(@NonNull MethodCall call, @NonNull MethodChannel.Result result) {
    String method = call.method;
    switch (method) {
      case "init":
        init();
        result.success(Arrays.asList(devices));
        break;
      case "getDevices":
        result.success(Arrays.asList(devices));
        break;
      case "selectDevice":
        this.device = String.valueOf(call.arguments);
        result.success(true);
        break;
      case "startListen":
        startListen();
        result.success(true);
        break;
      case "stopListen":
        stopListen();
        result.success(true);
        break;
      default:
        result.error("ERROR", "No such method: " + method, null);
    }
  }

  private void callback(String method, Object data) {
    channel.invokeMethod(CALLBACK_PREFIX + method, data);
  }

  private void init() {
    devices = new SerialPortFinder().getAllDevicesPath();
  }

  private void startListen() {
    stopListen();
    if (this.device == null || this.device.trim().length() == 0) {
      callback(
              "error",
              Map.<String, String>of("msg", "You must execute the selectDevice method first."));
    }
    try {
      this.mSerialPort = SerialportUtil.getSerialPort(this.device);
      if (mSerialPort != null) {
        mOutputStream = mSerialPort.getOutputStream();
        mInputStream = mSerialPort.getInputStream();
      }
      start();
    } catch (SecurityException e) {

    } catch (IOException e) {
    } catch (InvalidParameterException e) {
    }
  }

  public void start() {
    mWorking = true;
    //        && mReadThread.isAlive()
    if (mReadThread != null) {
    } else {
      mReadThread =
              new Thread(
                      new Runnable() {
                        @Override
                        public void run() {
                          while (mWorking) {
                            int size;
                            try {
                              byte[] buffer = new byte[512];
                              if (mInputStream == null) {
                                return;
                              }
                              size = mInputStream.read(buffer);
                              if (size > 0) {
                                getport(buffer, size);
                              }
                              try {
                                Thread.sleep(50);
                              } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                e.printStackTrace();
                              }
                            } catch (IOException e) {
                              e.printStackTrace();
                              return;
                            }
                          }
                        }
                      });
      mReadThread.start();
    }
  }

  private void getport(byte[] buffer, int size) {
    final String result = new String(buffer, 0, size);
    String str = "";
    if (result.length() > 15 && result.indexOf("-") == -1 && result.indexOf("+") != -1) {
      str = result.substring(result.indexOf("+"));
      if (result.indexOf("+") < result.indexOf("kg")) {
        finalStr = str;
        mainHandler.post(
                () -> {
                  // 更新UI
                  if (finalStr.indexOf("kg") > 4) {
                    if (StringUtils.isNumber1(
                            finalStr.substring(1, finalStr.indexOf("kg")).replace("$", ""))) {
                      callback(
                              "weight",
                              Double.parseDouble(
                                      finalStr.substring(1, finalStr.indexOf("kg")).replace("$", "")));
                    }
                  }
                });
      }
    } else if (StringUtils.isNumber1(result)) {
      if (result.trim().length() == 5 || result.trim().length() == 4) {
        mainHandler.post(
                () -> {
                  double weight = 0;
                  weight = Double.parseDouble(result.trim()) / 1000;
                  callback("weight", weight);
                });
      }
    } else if (StringUtils.isstable(result)) {
      final String[] all = result.trim().split(" ");
      mainHandler.post(
              () -> {
                double weight = 0;
                if (StringUtils.isNumber1(all[0])) {
                  weight = Double.parseDouble(all[0]) / 1000;
                } else {
                  weight = -1;
                }
                String alls = all[1];
                if (!StringUtils.isNumber1(alls)) {
                  return;
                }
                callback("weight", weight);
              });
    } else if (result.indexOf("S") == -1 && result.indexOf("kgc") != -1) {
      str = result.substring(result.indexOf("S"));
      final String finalStr1 = str;
      mainHandler.post(
              () -> {
                callback(
                        "weight",
                        Double.parseDouble(
                                finalStr1.substring(1, finalStr1.indexOf("kgc")).replace("$", "")));
              });
    }
  }

  public void stopListen() {
    if (mWorking) {
      mWorking = false;
    }
    if (mReadThread != null) {
      mReadThread.interrupt();
      mReadThread = null;
    }
    SerialportUtil.closeSerialPort();
  }
}
