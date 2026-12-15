package com.example.doctortecno.model;
/**
 * Celular ingresado a servicio técnico en DoctorTecno.
 * Registra el número IMEI del dispositivo y si presenta solo falla de software.
 */
public class Celular extends Equipo {

    private static final double COSTO_BASE = 10000;
    private static final double DESCUENTO_SOFTWARE = 0.05;
    private static final int DIAS_GARANTIA = 30;

    private String imei;
    private boolean soloSoftware;

    public Celular() {
    }

    public Celular(Cliente cliente, String codigo, String numeroSerie, String marca,
                   String modelo, String falla, double costoRepuestos, String estado,
                   String imei, boolean soloSoftware) {
        setCliente(cliente);
        setCodigo(codigo);
        setNumeroSerie(numeroSerie);
        setMarca(marca);
        setModelo(modelo);
        setFalla(falla);
        setCostoRepuestos(costoRepuestos);
        setEstado(estado);
        setImei(imei);
        setSoloSoftware(soloSoftware);
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        if (imei == null || imei.trim().isEmpty()) {
            throw new IllegalArgumentException("IMEI: es obligatorio.");
        }
        String limpio = imei.trim();
        if (limpio.length() != 15 || !sonSoloNumeros(limpio)) {
            throw new IllegalArgumentException("IMEI: debe tener exactamente 15 dígitos.");
        }
        this.imei = limpio;
    }

    public boolean isSoloSoftware() {
        return soloSoftware;
    }

    public void setSoloSoftware(boolean soloSoftware) {
        this.soloSoftware = soloSoftware;
    }

    @Override
    public double calcularCostoTotal() {
        double base = COSTO_BASE;
        if (soloSoftware) {
            base = COSTO_BASE - (COSTO_BASE * DESCUENTO_SOFTWARE);
        }
        return base + getCostoRepuestos();
    }

    @Override
    public int getDiasGarantia() {
        return DIAS_GARANTIA;
    }

    @Override
    public String getTipo() {
        return "Celular";
    }

    @Override
    public String getDetalleTecnico() {
        String tipoFalla = "Hardware";
        if (soloSoftware) {
            tipoFalla = "Solo software";
        }
        return "IMEI: " + imei + " | " + tipoFalla;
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