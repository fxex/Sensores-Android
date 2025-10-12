package com.example.sensore_android;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistorialAdapter extends RecyclerView.Adapter<HistorialAdapter.ViewHolder> {
    private List<LecturaItem> datos;

    public HistorialAdapter(List<LecturaItem> datos) {
        this.datos = datos;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textValor;
        TextView textFecha;

        public ViewHolder(View itemView) {
            super(itemView);
            textValor = itemView.findViewById(R.id.textValor);
            textFecha = itemView.findViewById(R.id.textFecha);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_historial, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        LecturaItem lectura = datos.get(position);
        holder.textValor.setText("Valor: " + lectura.valor);
        String fechaLegible = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                .format(new Date(lectura.timestamp));
        holder.textFecha.setText(fechaLegible);
    }

    @Override
    public int getItemCount() {
        return datos.size();
    }
}
