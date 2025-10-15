package edu.usal.jdbc.dominio;

public class Usuario {
    private Integer id;
    private String username;
    private String password;
    private RolUsuario rol;

    public Usuario() {
    }

    // Constructor sin id para realizar inserciones ya que en SQL coloque id como auto_increment
    public Usuario(String username, String password, RolUsuario rol) {
        this.username = username;
        this.password = password;
        this.rol = rol;
    }

    // Constructor con id para lectura
    public Usuario(Integer id, String username, String password, RolUsuario rol) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.rol = rol;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public void setRol(RolUsuario rol) {
        this.rol = rol;
    }
}