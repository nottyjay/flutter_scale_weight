package com.d3code.flutter.plugin.flutter_scale_device.utils;

import android.app.Activity;
import android.content.res.Configuration;
import android.hardware.display.DisplayManager;
import android.util.Log;
import android.view.Display;

import java.io.File;
import java.io.IOException;
import java.security.InvalidParameterException;

import android_serialport_api.SerialParam;
import android_serialport_api.SerialPort;
import android_serialport_api.SerialPortOperaion;

/**
 * Created by admin on 2019/6/24.
 */

public class SerialportUtil {
    private static SerialPort mSerialPort = null;

    //获取电子秤端口的数据
    public static SerialPort getSerialPort(String path) throws SecurityException, IOException, InvalidParameterException {
        if (mSerialPort == null) {
            /* Read serial port parameters */
//            String path ;
//                if (SaveUtils.getString("SerialPort")!=null&&!SaveUtils.getString("SerialPort").equals("")){
//                    path="/dev/"+SaveUtils.getString("SerialPort");
//                }else {
//                        path = "/dev/ttyS1";
//                }
            int baudrate = 9600;
            /* Check parameters */
            if ( (path.length() == 0) || (baudrate == -1)) {
                throw new InvalidParameterException();
            }
            /* Open the serial port */
            try {
                mSerialPort = new SerialPort(new File(path), baudrate, 0);
            }catch (Exception e) {
                e.printStackTrace();
            }
            if (mSerialPort==null){
                return null;
            }
        }
        return mSerialPort;
    }

    public static void closeSerialPort() {
        if (mSerialPort != null) {
            mSerialPort.close();
            mSerialPort = null;
        }
    }


    public static SerialPortOperaion setSecondaryscreen(String path,int baud){
//        DisplayManager displayManager;
//        Display[] displays;
//        displayManager = (DisplayManager) activity.getSystemService(Activity.DISPLAY_SERVICE);
//        displays = displayManager.getDisplays();
//        if (SaveUtils.getfalseBoolean("Sub_screen")&&isPad(activity)){
//            String path="/dev/ttyS2";
//            if (SaveUtils.getString("ledPort")!=null&&!SaveUtils.getString("ledPort").equals("")){
//                path="/dev/"+SaveUtils.getString("ledPort");
//            }
//            int baud=2400;//Baud_rate
//            if (SaveUtils.getString("Baud_rate")!=null&&!SaveUtils.getString("Baud_rate").equals("")){
//                baud=Integer.parseInt(SaveUtils.getString("Baud_rate"));
//            }

        SerialPortOperaion mSerialPortOperaion = new SerialPortOperaion(null,
                new SerialParam(baud,path,0));
//                    new SerialParam(2400,"/dev/ttyS3",0));
        try {
            mSerialPortOperaion.StartSerial();
        }catch (Exception e) {
        }
        return mSerialPortOperaion;
    }


    public static boolean isPad(Activity context) {
        return (context.getResources().getConfiguration().screenLayout
                & Configuration.SCREENLAYOUT_SIZE_MASK)
                >= Configuration.SCREENLAYOUT_SIZE_LARGE;
    }

}
