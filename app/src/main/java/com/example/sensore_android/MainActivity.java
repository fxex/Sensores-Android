package com.example.sensore_android;

import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor sensorAcelerometro;
    private TextView textoAcelerometro;
    private Button btnVerHistorial;
    private Button btnRegistrar;
    private DBHelper dbHelper;
    private float valorSensor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        dbHelper = new DBHelper(this);

        textoAcelerometro = findViewById(R.id.textProximidad);
        btnVerHistorial = findViewById(R.id.btnVerHistorial);
        btnRegistrar = findViewById(R.id.btnRegistrar);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        sensorAcelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        if (sensorAcelerometro == null) {
            textoAcelerometro.setText("Sensor de acelerometro no disponible");
        }

        btnVerHistorial.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        btnRegistrar.setOnClickListener(v -> {
            long tiempo = System.currentTimeMillis();
            dbHelper.insertarLectura(valorSensor, tiempo);
            Toast.makeText(this, "Lectura registrada", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorAcelerometro != null)
            sensorManager.registerListener(this, sensorAcelerometro, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        valorSensor = event.values[0];
        String textoFormateado = String.format("%.4f m/s²", valorSensor);
        textoAcelerometro.setText(textoFormateado);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // no usado
    }
}