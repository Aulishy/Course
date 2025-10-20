package com.example.application;

import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Message;

import java.util.Timer;
import java.util.TimerTask;

public class MyService extends Service {
    private MediaPlayer mediaPlayer;// 媒体播放器
    private Timer timer;// 定时器
    public MyService() {
    }

    @Override
    public IBinder onBind(Intent intent) {
        // TODO: Return the communication channel to the service.
        throw new UnsupportedOperationException("Not yet implemented");
    }
    public void addTimer(){
        if(timer==null){
            timer = new Timer();// 创建定时器
            TimerTask task=new TimerTask();
            @Override
            public void run() {
                if(mediaPlayer==null){
                   return ;
                }
                int duration= mediaPlayer.getDuration();// 获取音乐总时长
                int currentPosition= mediaPlayer.getCurrentPosition();// 获取当前播放位置
                Message msg=MainActivity.handler.obtainMessage();
                Bundle bundle=new Bundle();
                bundle.putInt("duration",duration);
                bundle.putInt("currentPosition",currentPosition);
                msg.setData(bundle);
                MainActivity.handler.sendMessage(msg);
            }
        }
    }
}