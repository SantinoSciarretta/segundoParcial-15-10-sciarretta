package edu.usal.jdbc.dominio;

public class Camion {
    private Integer id;
    private String dominio;
    private String marca;
    private String modelo;
    private double toneladasmax;
    private double tanqueLitros;
    private double consumoLitrosPorKm;
    private EstadoCamion estado;

    public Camion() {
    }

    // Constructor sin id para realizar inserciones ya que en SQL coloque id como auto_increment
    public Camion(String dominio, String marca, String modelo, double toneladasmax, double tanqueLitros, double consumoLitrosPorKm, EstadoCamion estado) {
        this.dominio = dominio;
        this.marca = marca;
        this.modelo = modelo;
        this.toneladasmax = toneladasmax;
        this.tanqueLitros = tanqueLitros;
        this.consumoLitrosPorKm = consumoLitrosPorKm;
        this.estado = estado;
    }

    // Constructor con id para lectura
    public Camion(Integer id, String dominio, String marca, String modelo, double toneladasmax, double tanqueLitros, double consumoLitrosPorKm, EstadoCamion estado) {
        this.id = id;
        this.dominio = dominio;
        this.marca = marca;
        this.modelo = modelo;
        this.toneladasmax = toneladasmax;
        this.tanqueLitros = tanqueLitros;
        this.consumoLitrosPorKm = consumoLitrosPorKm;
        this.estado = estado;
    }

    public double calcularAutonomiaKm() {
        if (consumoLitrosPorKm <= 0) {
            return 0; // Evitamos división por cero
        }
        return tanqueLitros / consumoLitrosPorKm;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDominio() {
        return dominio;
    }

    public void setDominio(String dominio) {
        this.dominio = dominio;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public double getToneladasmax() {
        return toneladasmax;
    }

    public void setToneladasmax(double toneladasmax) {
        this.toneladasmax = toneladasmax;
    }

    public double getTanqueLitros() {
        return tanqueLitros;
    }

    public void setTanqueLitros(double tanqueLitros) {
        this.tanqueLitros = tanqueLitros;
    }

    public double getConsumoLitrosPorKm() {
        return consumoLitrosPorKm;
    }

    public void setConsumoLitrosPorKm(double consumoLitrosPorKm) {
        this.consumoLitrosPorKm = consumoLitrosPorKm;
    }

    public EstadoCamion getEstado() {
        return estado;
    }

    public void setEstado(EstadoCamion estado) {
        this.estado = estado;
    }
}