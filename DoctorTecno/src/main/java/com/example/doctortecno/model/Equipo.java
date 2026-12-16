package com.example.doctortecno.model;
/**
 * Representa a cualquier equipo ingresado a reparación en DoctorTecno.
 * Define los datos comunes de la orden y delega en cada tipo de equipo el cálculo
 * del costo total, los días de garantía y el detalle técnico.
 * <p>
 * El identificador ({@code id}) permite distinguir a cada orden registrada,
 * incluso si comparten cliente o modelo. Mientras la orden no ha sido
 * almacenada en la base de datos, su identificador es 0.
 */
public abstract class Equipo {

    private int id;
    private Cliente cliente;
    private String codigo;
    private String numeroSerie;
    private String marca;
    private String modelo;
    private String falla;
    private double costoRepuestos;
    private String estado;

    protected Equipo() {
    }
    /** Constructor base que asigna y valida los atributos comunes mediante sus setters. */
    protected Equipo(Cliente cliente, String codigo, String numeroSerie, String marca,
                     String modelo, String falla, double costoRepuestos, String estado) {
        setCliente(cliente);
        setCodigo(codigo);
        setNumeroSerie(numeroSerie);
        setMarca(marca);
        setModelo(modelo);
        setFalla(falla);
        setCostoRepuestos(costoRepuestos);
        setEstado(estado);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    /** Valida que la orden tenga un cliente asociado. */
    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente: debe ingresar los datos del cliente.");
        }
        this.cliente = cliente;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        // Valida si el codigo es vacio y tiene que el usuario ingresar un codigo
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Código: es obligatorio.");
        }
        String limpio = codigo.trim();
        // Valida el prefijo 'DT-' y el largo total de 7 caracteres (DT-XXXX)
        if (limpio.length() != 7 || !limpio.startsWith("DT-")) {
            throw new IllegalArgumentException("Código: debe tener el formato DT-XXXX (ejemplo: DT-0001).");
        }

        for (int i = 3; i < limpio.length(); i++) {
            // Verifica que los últimos 4 caracteres sean numéricos
            if (!Character.isDigit(limpio.charAt(i))) {
                throw new IllegalArgumentException("Código: debe terminar en 4 números (ejemplo: DT-0001).");
            }
        }
        this.codigo = limpio;
    }

    public String getNumeroSerie() {
        return numeroSerie;
    }

    /** Valida que el número de serie no esté vacío. */
    public void setNumeroSerie(String numeroSerie) {
        if (numeroSerie == null || numeroSerie.trim().isEmpty()) {
            throw new IllegalArgumentException("Número de serie: es obligatorio.");
        }
        this.numeroSerie = numeroSerie.trim();
    }

    public String getMarca() {
        return marca;
    }
    /** Valida que la marca no esté vacía. */
    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("Marca: es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }
    /** Valida que el modelo no esté vacío. */
    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("Modelo: es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public String getFalla() {
        return falla;
    }
    /** Valida que la descripción de la falla no esté vacía. */
    public void setFalla(String falla) {
        if (falla == null || falla.trim().isEmpty()) {
            throw new IllegalArgumentException("Falla: debe describir el problema del equipo.");
        }
        this.falla = falla.trim();
    }

    public double getCostoRepuestos() {
        return costoRepuestos;
    }
    /** Valida que el costo de repuestos no sea negativo. */
    public void setCostoRepuestos(double costoRepuestos) {
        if (costoRepuestos < 0) {
            throw new IllegalArgumentException("Costo de repuestos: no puede ser negativo.");
        }
        this.costoRepuestos = costoRepuestos;
    }

    public String getEstado() {
        return estado;
    }
    /** Valida que el estado de la orden no esté vacío. */
    public void setEstado(String estado) {
        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("Estado: es obligatorio.");
        }
        this.estado = estado.trim();
    }

    // ----------------------------------------------------------------------
    // Métodos propios de cada tipo de equipo
    // ----------------------------------------------------------------------

    public abstract double calcularCostoTotal();

    public abstract int getDiasGarantia();

    public abstract String getTipo();

    public abstract String getDetalleTecnico();
}