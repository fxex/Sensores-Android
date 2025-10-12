package com.example.sensore_android;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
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
            // Aquí iría la lógica para enviar datos al servidor
            System.out.println("Enviando registros al servidor...");
        });
    }
}
