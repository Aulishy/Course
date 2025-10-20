package com.example.application;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    // 声明控件变量
    private Button btnPlay, btnPause, btnContinue, btnExit;
    private SeekBar seekBar;
    private TextView tvProgress, tvTotal, tvTitle, tvType;

    // 媒体播放器和进度更新相关变量
    private MediaPlayer mediaPlayer;//媒体播放器
    private Handler handler = new Handler(Looper.getMainLooper());
    private int totalDuration;  // 音乐总时长
    private Runnable updateProgressRunnable;


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        EdgeToEdge.enable(this);

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);


        // 初始化窗口边距
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 初始化控件
        initViews();

        // 初始化媒体播放器
        initMediaPlayer();

        // 设置进度条更新任务
        setupProgressUpdate();

    }

    // 初始化控件
    private void initViews() {
        // 绑定XML中的控件ID
        btnPlay = findViewById(R.id.btn_play);
        btnPause = findViewById(R.id.btn_pause);
        btnContinue = findViewById(R.id.btn_continue_play);
        btnExit = findViewById(R.id.btn_exit);
        seekBar = findViewById(R.id.sb);
        tvProgress = findViewById(R.id.tv_progress);
        tvTotal = findViewById(R.id.tv_total);
        tvTitle = findViewById(R.id.tv_music_title);
        tvType = findViewById(R.id.tv_type);

        // 设置按钮点击监听
        btnPlay.setOnClickListener(this);
        btnPause.setOnClickListener(this);
        btnContinue.setOnClickListener(this);
        btnExit.setOnClickListener(this);

        // 设置进度条拖动监听
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // 如果是用户拖动进度条，更新播放位置
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}

        });
    }

    // 初始化媒体播放器
    private void initMediaPlayer() {
        try {
            // 从raw目录加载音乐文件（需先将音乐文件放入res/raw目录，命名为music_sample.mp3）
            mediaPlayer = MediaPlayer.create(this, R.raw.music_sample);
            mediaPlayer.setLooping(true);  // 循环播放

            // 获取音乐总时长并设置进度条最大值
            totalDuration = mediaPlayer.getDuration();
            seekBar.setMax(totalDuration);

            // 显示总时长
            tvTotal.setText(formatTime(totalDuration));

        } catch (Exception e) {
            Toast.makeText(this, "初始化播放器失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    // 设置进度条更新任务
    private void setupProgressUpdate() {
        updateProgressRunnable = new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    // 获取当前播放位置
                    int currentPosition = mediaPlayer.getCurrentPosition();

                    // 更新进度条和当前时间显示
                    seekBar.setProgress(currentPosition);
                    tvProgress.setText(formatTime(currentPosition));
                }
                // 每1秒更新一次
                handler.postDelayed(this, 1000);
            }
        };
    }

    // 格式化时间（毫秒 -> mm:ss）
    private String formatTime(int milliseconds) {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(milliseconds);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(milliseconds) -
                TimeUnit.MINUTES.toSeconds(minutes);
        return String.format("%02d:%02d", minutes, seconds);
    }

    // 按钮点击事件处理
    @Override
    public void onClick(View v) {
        if (mediaPlayer == null) return;

        if (v.getId() == R.id.btn_play) {
            if (!mediaPlayer.isPlaying()) {
                mediaPlayer.start();
                handler.post(updateProgressRunnable);
                Toast.makeText(this, "开始播放", Toast.LENGTH_SHORT).show();
            }
        } else if (v.getId() == R.id.btn_pause) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                Toast.makeText(this, "已暂停", Toast.LENGTH_SHORT).show();
            }
        } else if (v.getId() == R.id.btn_continue_play) {
            if (!mediaPlayer.isPlaying()) {
                mediaPlayer.start();
                handler.post(updateProgressRunnable);
                Toast.makeText(this, "继续播放", Toast.LENGTH_SHORT).show();
            }
        } else if (v.getId() == R.id.btn_exit) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            finish();
        }
    }

    // Activity销毁时释放资源
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        // 移除进度更新任务
        handler.removeCallbacks(updateProgressRunnable);
    }
}
