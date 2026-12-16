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
    /**
     * Constructor principal: recibe los datos y los pasa por los setters para validarlos.
     */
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
    // Valida que el RUT no venga vacío y guarda el texto sin espacios en los bordes
    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("RUT del cliente: es obligatorio.");
        }
        this.rut = rut.trim();
    }

    public String getNombre() {
        return nombre;
    }

    // Valida que el nombre no venga vacío y guarda el texto sin espacios en los bordes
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
        // Valida que el teléfono no esté vacío, tenga 9 caracteres y sean solo números
        if (limpio.length() != 9 || !sonSoloNumeros(limpio)) {
            throw new IllegalArgumentException("Teléfono: debe tener exactamente 9 dígitos");
        }
        this.telefono = limpio;
    }
    /** Verifica carácter por carácter que la cadena contenga únicamente números. */
    private boolean sonSoloNumeros(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}