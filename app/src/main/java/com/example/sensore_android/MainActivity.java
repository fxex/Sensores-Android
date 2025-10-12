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

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor sensorProximidad;
    private TextView textoProximidad;
    private Button btnVerHistorial;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textoProximidad = findViewById(R.id.textProximidad);
        btnVerHistorial = findViewById(R.id.btnVerHistorial);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        sensorProximidad = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);

        if (sensorProximidad == null) {
            textoProximidad.setText("Sensor de proximidad no disponible");
        }

        btnVerHistorial.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorProximidad != null)
            sensorManager.registerListener(this, sensorProximidad, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float valor = event.values[0];
        textoProximidad.setText(valor + " cm");
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // no usado
    }
}