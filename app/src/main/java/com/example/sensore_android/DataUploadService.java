package com.example.sensore_android;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DataUploadService extends Service {
    public static final String CHANNEL_ID = "UploadServiceChannel";

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "Data Upload Service Channel",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) manager.createNotificationChannel(serviceChannel);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_upload)
                .setContentTitle("Enviando datos...")
                .setContentText("0/0")
                .setOngoing(true)
                .setOnlyAlertOnce(true);

        startForeground(1, builder.build());

        new Thread(() -> uploadData(builder)).start();
        return START_NOT_STICKY;
    }

    private File convertirADatosArchivo(List<LecturaItem> registros) {
        File file = new File(getExternalFilesDir(null), "lecturas.csv");
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("valor,timestamp\n");
            for (LecturaItem item : registros) {
                writer.write(item.getValor() + "," + item.getTimestamp() + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return file;
    }

    private void uploadData(NotificationCompat.Builder builder) {
        DBHelper dbHelper = new DBHelper(this);
        List<LecturaItem> registros = new ArrayList<>();
        Cursor cursor = dbHelper.obtenerLecturas();
        while(cursor.moveToNext()) {
            float valor = cursor.getFloat(cursor.getColumnIndex("valor"));
            long timestamp = cursor.getLong(cursor.getColumnIndex("timestamp"));
            registros.add(new LecturaItem(valor, timestamp));
        }
        cursor.close();
        dbHelper.close();

        if (registros.isEmpty()) {
            stopSelf();
            return;
        }
        File archivo = convertirADatosArchivo(registros);


        for (int i = 0; i < registros.size(); i++) {

            try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
            builder.setContentText((i + 1) + "/" + registros.size());
            NotificationManagerCompat.from(this).notify(1, builder.build());
        }

        stopForeground(true);
        stopSelf();

        NotificationCompat.Builder finalNotification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_upload)
                .setContentTitle("Subida completa")
                .setContentText("Se finalizó la carga de los registros al servidor")
                .setAutoCancel(true);

        NotificationManagerCompat.from(this).notify(2, finalNotification.build());
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}

