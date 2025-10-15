package edu.usal.jdbc.dominio;

public class Chofer extends Usuario {
    private String dni;
    private String nombre;
    private String apellido;
    private String telefono;
    private Categoria categoria;

    public Chofer() {
    }

    // Constructor sin id para realizar inserciones ya que en SQL coloque id como auto_increment
    public Chofer(String username, String password, RolUsuario rol, String dni, String nombre, String apellido, String telefono, Categoria categoria) {
        super(username, password, rol);
        this.dni = dni;
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.categoria = categoria;
    }

    // Constructor con id para lectura
    public Chofer(Integer id, String username, String password, RolUsuario rol, String dni, String nombre, String apellido, String telefono, Categoria categoria) {
        super(id, username, password, rol);
        this.dni = dni;
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.categoria = categoria;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    // --- Métodos de negocio ---
    public boolean puedeConducir(double toneladasCamion) {
        return categoria != null && categoria.permite(toneladasCamion);
    }

}