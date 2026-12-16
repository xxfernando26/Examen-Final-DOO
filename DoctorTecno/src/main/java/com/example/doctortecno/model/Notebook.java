package com.example.doctortecno.model;
/**
 * Notebook ingresado a servicio técnico en DoctorTecno.
 * Registra la capacidad de memoria RAM (GB) y si incluye cargador.
 */
public class Notebook extends Equipo {
    // Constantes de negocio para tarifas, recargo por repuestos y garantía de notebooks
    private static final double COSTO_BASE = 15000;
    private static final double RECARGO_REPUESTOS = 0.10;
    private static final int DIAS_GARANTIA = 90;

    private boolean incluyeCargador;
    private int ramGb;
    /**
     * Constructor sin parámetros, requerido para reconstruir objetos.
     */
    public Notebook() {
    }
    /** Constructor completo: asigna los datos generales y propios del notebook validándolos con los setters. */    public Notebook(Cliente cliente, String codigo, String numeroSerie, String marca,
                    String modelo, String falla, double costoRepuestos, String estado,
                    boolean incluyeCargador, int ramGb) {
        setCliente(cliente);
        setCodigo(codigo);
        setNumeroSerie(numeroSerie);
        setMarca(marca);
        setModelo(modelo);
        setFalla(falla);
        setCostoRepuestos(costoRepuestos);
        setEstado(estado);
        setIncluyeCargador(incluyeCargador);
        setRamGb(ramGb);
    }

    public boolean isIncluyeCargador() {
        return incluyeCargador;
    }

    public void setIncluyeCargador(boolean incluyeCargador) {
        this.incluyeCargador = incluyeCargador;
    }

    public int getRamGb() {
        return ramGb;
    }
    /** Valida que la memoria RAM esté entre 4 y 64 GB. */
    public void setRamGb(int ramGb) {
        if (ramGb < 4 || ramGb > 64) {
            throw new IllegalArgumentException("RAM (GB): debe estar entre 4 y 64 GB.");
        }
        this.ramGb = ramGb;
    }
    /** Calcula el costo total: $15.000 base más repuestos y 10% de recargo sobre los repuestos. */
    @Override
    public double calcularCostoTotal() {
        return COSTO_BASE + getCostoRepuestos() + (getCostoRepuestos() * RECARGO_REPUESTOS);
    }
    /** Retorna los 90 días de garantía para notebooks. */
    @Override
    public int getDiasGarantia() {
        return DIAS_GARANTIA;
    }

    /** Retorna el tipo de equipo ("Notebook"). */
    @Override
    public String getTipo() {
        return "Notebook";
    }

    /** Retorna el detalle técnico con la RAM y si incluye cargador. */
    @Override
    public String getDetalleTecnico() {
        String cargador = "No";
        if (incluyeCargador) {
            cargador = "Sí";
        }
        return "RAM: " + ramGb + " GB | Cargador: " + cargador;
    }
}