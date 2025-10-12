package com.example.sensore_android;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import java.util.List;

public class SensorList {
    public static void listarSensores(Context context) {
        SensorManager sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        List<Sensor> listaSensores = sensorManager.getSensorList(Sensor.TYPE_ALL);

        for (Sensor sensor : listaSensores) {
            System.out.println("Nombre: " + sensor.getName());
            System.out.println("Tipo: " + sensor.getType());
            System.out.println("Proveedor: " + sensor.getVendor());
            System.out.println("Versión: " + sensor.getVersion());
            System.out.println("Resolución: " + sensor.getResolution());
            System.out.println("Rango máximo: " + sensor.getMaximumRange());
            System.out.println("Power: " + sensor.getPower() + " mA");
            System.out.println("-----------------------------");
        }
    }
}
