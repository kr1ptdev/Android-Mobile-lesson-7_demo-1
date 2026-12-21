package com.example.demo1;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvState;
    private TextView tvCounter;

    private static Handler sHandler;
    private static WorkerThread sWorker;
    private static MainActivity sCurrentActivity;

    private static class MainHandler extends Handler {
        MainHandler() {
            super(Looper.getMainLooper());
        }

        @Override
        public void handleMessage(Message msg) {
            if (msg.what == WorkerThread.MSG_PROGRESS) {
                MainActivity act = sCurrentActivity;
                if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                    TextView tv = act.findViewById(R.id.tvCounter);
                    tv.setText(act.getString(R.string.counter_format, msg.arg1));
                }
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sCurrentActivity = this;
        tvState = findViewById(R.id.tvState);
        tvCounter = findViewById(R.id.tvCounter);

        if (sHandler == null) {
            sHandler = new MainHandler();
        }

        Button btnStart = findViewById(R.id.btnStart);
        Button btnPause = findViewById(R.id.btnPause);
        Button btnResume = findViewById(R.id.btnResume);
        Button btnInterrupt = findViewById(R.id.btnInterrupt);

        btnStart.setOnClickListener(v -> {
            if (sWorker == null || !sWorker.isAlive()) {
                sWorker = new WorkerThread(sHandler);
                sWorker.start();
                tvState.setText(R.string.state_running);
            }
        });

        btnPause.setOnClickListener(v -> {
            if (sWorker != null && sWorker.isAlive()) {
                sWorker.suspendWork();
                tvState.setText(R.string.state_paused);
            }
        });

        btnResume.setOnClickListener(v -> {
            if (sWorker != null && sWorker.isAlive()) {
                sWorker.resumeWork();
                tvState.setText(R.string.state_running);
            }
        });

        btnInterrupt.setOnClickListener(v -> {
            if (sWorker != null && sWorker.isAlive()) {
                sWorker.interrupt();
                tvState.setText(R.string.state_interrupted);
                tvCounter.setText(R.string.counter_zero);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sWorker != null && sWorker.isAlive()) {
            sWorker.resumeWork();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sWorker != null && sWorker.isAlive()) {
            sWorker.suspendWork();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (sCurrentActivity == this) {
            sCurrentActivity = null;
        }
    }
}