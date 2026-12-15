package com.example.doctortecno.model;
/**
 * Representa al cliente propietario del equipo ingresado a servicio técnico.
 * <p>
 * El identificador ({@code id}) distingue a cada cliente almacenado en la base
 * de datos; mientras no haya sido registrado, su valor es 0.
 */
public class Cliente {

    private int id;
    private String rut;
    private String nombre;
    private String telefono;

    public Cliente() {
    }

    public Cliente(String rut, String nombre, String telefono) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("RUT del cliente: es obligatorio.");
        }
        this.rut = rut.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Nombre del cliente: es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("Teléfono: es obligatorio.");
        }
        String limpio = telefono.trim();
        if (limpio.length() != 9 || !sonSoloNumeros(limpio)) {
            throw new IllegalArgumentException("Teléfono: debe tener exactamente 9 dígitos");
        }
        this.telefono = limpio;
    }

    private boolean sonSoloNumeros(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}