package edu.usal.jdbc.dominio;

public class Ciudad {
    private Integer id;
    private String nombre;

    public Ciudad() {
    }

    // Constructor sin id para realizar inserciones ya que en SQL coloque id como auto_increment
    public Ciudad(String nombre) {
        this.nombre = nombre;
    }

    // Constructor con id para lectura
    public Ciudad(Integer id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
