package com.example.sensore_android;

public class LecturaItem {
    public float valor;
    public long timestamp;

    public LecturaItem(float valor, long timestamp) {
        this.valor = valor;
        this.timestamp = timestamp;
    }

    public float getValor() {
        return valor;
    }

    public void setValor(float valor) {
        this.valor = valor;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
