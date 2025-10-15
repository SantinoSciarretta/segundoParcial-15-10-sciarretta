package edu.usal.jdbc.dominio;

public class Recorrido {
    private Integer id;
    private Ciudad origen;
    private Ciudad destino;
    private Integer km;

    public Recorrido() {
    }

    // Constructor sin id para realizar inserciones ya que en SQL coloque id como auto_increment
    public Recorrido(Ciudad origen, Ciudad destino, Integer km) {
        this.origen = origen;
        this.destino = destino;
        this.km = km;
    }

    // Constructor con id para lectura
    public Recorrido(Integer id, Ciudad origen, Ciudad destino, Integer km) {
        this.id = id;
        this.origen = origen;
        this.destino = destino;
        this.km = km;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Ciudad getOrigen() {
        return origen;
    }

    public void setOrigen(Ciudad origen) {
        this.origen = origen;
    }

    public Ciudad getDestino() {
        return destino;
    }

    public void setDestino(Ciudad destino) {
        this.destino = destino;
    }

    public Integer getKm() {
        return km;
    }

    public void setKm(Integer km) {
        this.km = km;
    }

    // --- Métodos de dominio ---
    public boolean esValido() {
        // Regla básica: no puede tener mismo origen y destino
        return origen != null && destino != null && origen.getId() != destino.getId();
    }
}
