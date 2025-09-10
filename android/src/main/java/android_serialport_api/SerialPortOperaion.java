package android_serialport_api;

import android.os.Handler;
import android.os.Message;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by admin on 2018/8/6.
 */

public class SerialPortOperaion {

    public static final int SERIAL_RECEIVED_DATA_MSG = 1;
    private static final String TAG = "SerialPortOperaion";
    private Handler mHandler;
    private SerialParam mSerialParam;
    private SerialPort mSerialPort;
    private OutputStream mOutputStream = null;
    private InputStream mInputStream = null;
    private ReadThread mReadThread;

    public SerialPortOperaion(Handler callback, SerialParam param) {
        this.mHandler = callback;
        this.mSerialParam = param;
    }

    public void StartSerial() throws IOException {
        this.mSerialPort = new SerialPort(this.mSerialParam.device, this.mSerialParam.baudrate, this.mSerialParam.openFlag);
        this.mOutputStream = this.mSerialPort.getOutputStream();
        this.mInputStream = this.mSerialPort.getInputStream();
        this.mReadThread = new ReadThread();
        this.mReadThread.start();
    }

    public void StopSerial() {
        try {
            this.mInputStream.close();
            this.mOutputStream.close();
            this.mSerialPort.close();
        } catch (IOException var3) {
            var3.printStackTrace();
        }catch (NullPointerException e){
            e.fillInStackTrace();
        }
        this.mInputStream = null;
        this.mOutputStream = null;
        try {
            this.mReadThread.join(5000L);
        } catch (Exception var2) {
        }

    }


    public void Showtotal(String string, String type){
        List<Integer> listInt = SetAdats(string,type);
        if (listInt.size()==15){
            WriteData(listInt.get(0),listInt.get(1),listInt.get(2),listInt.get(3),listInt.get(4),
                    listInt.get(5),listInt.get(6),listInt.get(7),listInt.get(8),listInt.get(9),listInt.get(10),
                    listInt.get(11),listInt.get(12),listInt.get(13),listInt.get(14));
        }
    }

    public List<Integer> SetAdats(String string, String type){
        int command;
        List<Integer> comm=new ArrayList<>();
        for (int i=0;i<string.length();i++){
            String str=string.substring(i,i+1);
            if (str.equals("0")){
                command=0x30;
                comm.add(command);
            }
            if (str.equals("1")){
                command=0x31;
                comm.add(command);
            }
            if (str.equals("2")){
                command=0x32;
                comm.add(command);
            }
            if (str.equals("3")){
                command=0x33;
                comm.add(command);
            }
            if (str.equals("4")){
                command=0x34;
                comm.add(command);
            }
            if (str.equals("5")){
                command=0x35;
                comm.add(command);
            }
            if (str.equals("6")){
                command=0x36;
                comm.add(command);
            }
            if (str.equals("7")){
                command=0x37;
                comm.add(command);
            }
            if (str.equals("8")){
                command=0x38;
                comm.add(command);
            }
            if (str.equals("9")){
                command=0x39;
                comm.add(command);
            }
            if (str.equals(".")){
                command=0x2E;
                comm.add(command);
            }
        }
        int j=comm.size();
        for (;j<8;j++){
            comm.add(0x20);
        }

        if (comm.size()==8){
            comm.add(0,27);
            comm.add(1,115);
            if (type.equals("")){
                comm.add(2,48);
            }else if (type.equals("price")){
                comm.add(2,49);
            }else if (type.equals("total")){
                comm.add(2,50);
            }else if (type.equals("collection")){
                comm.add(2,51);
            }else if (type.equals("change")){
                comm.add(2,52);
            }
            comm.add(3,27);
            comm.add(4,81);
            comm.add(5,65);
            comm.add(13);
        }
        return comm;
    }

    public void closeSerialPort() {
        if ( mSerialPort!= null) {
            mSerialPort.close();
            mSerialPort = null;
        }
    }

    public void WriteData(int... data) {
        if (mOutputStream!=null){
            try {
                for(int i = 0; i < data.length; ++i) {
                    this.mOutputStream.write(data[i]);
                }
                this.mOutputStream.flush();
            } catch (IOException var3) {
                var3.printStackTrace();
            }
        }
    }

    public void WriteData(byte[] data) {
        if (mOutputStream!=null) {
            try {
                this.mOutputStream.write(data);
                this.mOutputStream.flush();
            } catch (IOException var3) {
                var3.printStackTrace();
            }
        }
    }

    class ReadThread extends Thread {
        ReadThread() {
        }
        public void run() {
            super.run();

            while(!this.isInterrupted()) {
                try {
                    byte[] buffer = new byte[1024];
                    if(SerialPortOperaion.this.mInputStream == null) {
                        return;
                    }

                    int size = SerialPortOperaion.this.mInputStream.read(buffer);
                    if(size > 0 && SerialPortOperaion.this.mHandler != null) {
                        Message msg = SerialPortOperaion.this.mHandler.obtainMessage(1, SerialPortOperaion.this.new SerialReadData(buffer, size));
                        SerialPortOperaion.this.mHandler.sendMessage(msg);
                    }
                } catch (IOException var4) {
                    var4.printStackTrace();
                    return;
                }
            }

        }
    }

    public class SerialReadData {
        public byte[] data;
        public int size;

        SerialReadData(byte[] buf, int n) {
            this.data = buf;
            this.size = n;
        }
    }

}
