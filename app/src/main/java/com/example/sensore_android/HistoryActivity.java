package com.example.sensore_android;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {
    private RecyclerView recyclerHistorial;
    private Button btnEnviar;
    private List<LecturaItem> listaLecturas;
    private HistorialAdapter adapter;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        dbHelper = new DBHelper(this);

        recyclerHistorial = findViewById(R.id.recyclerHistorial);
        btnEnviar = findViewById(R.id.btnEnviar);
        TextView tvNoRecords = findViewById(R.id.tvNoRecords);

        recyclerHistorial.setLayoutManager(new LinearLayoutManager(this));
        List<LecturaItem> listaLecturas = new ArrayList<>();
        Cursor cursor = dbHelper.obtenerLecturas();
        while(cursor.moveToNext()) {
            float valor = cursor.getFloat(cursor.getColumnIndex("valor"));
            long timestamp = cursor.getLong(cursor.getColumnIndex("timestamp"));
            listaLecturas.add(new LecturaItem(valor, timestamp));
        }
        cursor.close();
        dbHelper.close();

        if (listaLecturas.isEmpty()){
            tvNoRecords.setVisibility(View.VISIBLE);
            recyclerHistorial.setVisibility(View.GONE);
            btnEnviar.setVisibility(View.GONE);
        } else {
            tvNoRecords.setVisibility(View.GONE);
            recyclerHistorial.setVisibility(View.VISIBLE);
            btnEnviar.setVisibility(View.VISIBLE);
            adapter = new HistorialAdapter(listaLecturas);
            recyclerHistorial.setAdapter(adapter);
        }


        btnEnviar.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(
                            new String[]{Manifest.permission.POST_NOTIFICATIONS},
                            1001
                    );
                    return;
                }
            }

            Intent serviceIntent = new Intent(this, DataUploadService.class);
            ContextCompat.startForegroundService(this, serviceIntent);
        });
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1001) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Intent serviceIntent = new Intent(this, DataUploadService.class);
                ContextCompat.startForegroundService(this, serviceIntent);
            } else {
                Toast.makeText(this, "Permiso de notificaciones denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
