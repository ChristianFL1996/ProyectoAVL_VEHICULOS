package com.avltree.model;

import org.bson.Document;

public class Vehiculo implements Comparable<Vehiculo> {
    private String nombreVehiculo;
    private String marca;
    private int anio;
    private String placa;

    public Vehiculo(String nombreVehiculo, String marca, int anio, String placa) {
        this.nombreVehiculo = nombreVehiculo;
        this.marca = marca;
        this.anio = anio;
        this.placa = placa;
    }

    public String getNombreVehiculo() { return nombreVehiculo; }
    public String getMarca() { return marca; }
    public int getAnio() { return anio; }
    public String getPlaca() { return placa; }

    public String getDetalle() {
        return String.format("%s - %s (%d) | Placa: %s", nombreVehiculo, marca, anio, placa);
    }

    public boolean isValid() {
        return nombreVehiculo != null && !nombreVehiculo.isBlank()
            && marca != null && !marca.isBlank()
            && anio >= 1900 && anio <= java.time.Year.now().getValue()
            && placa != null && placa.length() >= 5;
    }

    @Override
    public int compareTo(Vehiculo other) {
        if (other == null || other.getPlaca() == null) return 1;
        if (this.placa == null) return -1;
        return this.placa.compareToIgnoreCase(other.getPlaca());
    }

    /** Conversión a Document para MongoDB */
    public Document toDocument() {
        return new Document()
                .append("nombre", nombreVehiculo)
                .append("marca", marca)
                .append("anio", anio)
                .append("placa", placa);
    }

    /** Crear Vehiculo desde Document */
    public static Vehiculo fromDocument(Document doc) {
        return new Vehiculo(
            doc.getString("nombre"),
            doc.getString("marca"),
            doc.getInteger("anio", 0),
            doc.getString("placa")
        );
    }
}
