package edu.usal.jdbc.dominio;

public class Categoria {
    private Integer id;
    private String codigo;
    private double toneladasHasta;

    public Categoria() {
    }

    // Constructor sin id para realizar inserciones ya que en SQL coloque id como auto_increment
    public Categoria(String codigo, double toneladasHasta) {
        this.codigo = codigo;
        this.toneladasHasta = toneladasHasta;
    }

    // Constructor con id para lectura
    public Categoria(Integer id, String codigo, double toneladasHasta) {
        this.id = id;
        this.codigo = codigo;
        this.toneladasHasta = toneladasHasta;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public double getToneladasHasta() {
        return toneladasHasta;
    }

    public void setToneladasHasta(double toneladasHasta) {
        this.toneladasHasta = toneladasHasta;
    }

    // --- Lógica de negocio simple ---
    public boolean permite(double toneladasCamion) {
        return toneladasCamion <= toneladasHasta;
    }

}