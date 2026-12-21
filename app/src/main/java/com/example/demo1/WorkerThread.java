package com.example.demo1;

import android.os.Handler;
import android.os.Message;
import android.util.Log;

public class WorkerThread extends Thread {

    public static final int MSG_PROGRESS = 1;

    private static final String TAG = "WorkerThread";

    private final Handler handler;
    private boolean isPaused = false;

    public WorkerThread(Handler handler) {
        this.handler = handler;
    }

    @Override
    public void run() {
        int counter = 0;
        try {
            while (true) {
                Thread.sleep(1000);
                checkPause();
                counter++;
                Message msg = Message.obtain();
                msg.what = MSG_PROGRESS;
                msg.arg1 = counter;
                handler.sendMessage(msg);
                Log.d(TAG, "counter = " + counter);
            }
        } catch (InterruptedException e) {
            Log.d(TAG, "Thread interrupted");
        }
    }

    public synchronized void suspendWork() {
        isPaused = true;
    }

    public synchronized void resumeWork() {
        isPaused = false;
        notifyAll();
    }

    private synchronized void checkPause() throws InterruptedException {
        while (isPaused) {
            wait();
        }
    }
}