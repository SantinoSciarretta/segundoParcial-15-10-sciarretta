package edu.usal.jdbc.dominio;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Viaje {
    private Integer id;
    private Chofer chofer;
    private Camion camion;
    private Recorrido recorrido;

    //Datos del viaje
    private EstadoViaje estado;
    private LocalDateTime fechaAsignacion;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;

    //Calculados al asignar
    private Integer kmEstimados;
    private Integer diasEstimados;
    private Integer tanquesEstimados;

    public Viaje() {
    }

    // Constructor sin id para realizar inserciones ya que en SQL coloque id como auto_increment
    public Viaje(Chofer chofer, Camion camion, Recorrido recorrido, EstadoViaje estado, LocalDateTime fechaAsignacion, LocalDateTime fechaInicio, LocalDateTime fechaFin, Integer kmEstimados, Integer diasEstimados, Integer tanquesEstimados) {
        this.chofer = chofer;
        this.camion = camion;
        this.recorrido = recorrido;
        this.estado = EstadoViaje.PENDIENTE;
        this.fechaAsignacion = LocalDateTime.now();
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.kmEstimados = recorrido != null ? recorrido.getKm() : 0;
        this.diasEstimados = calcularDias(this.kmEstimados);
        this.tanquesEstimados = calcularTanques(this.kmEstimados, camion);
    }

    // Constructor con id para lectura
    public Viaje(Integer id, Chofer chofer, Camion camion, Recorrido recorrido, EstadoViaje estado, LocalDateTime fechaAsignacion, LocalDateTime fechaInicio, LocalDateTime fechaFin, Integer kmEstimados, Integer diasEstimados, Integer tanquesEstimados) {
        this.id = id;
        this.chofer = chofer;
        this.camion = camion;
        this.recorrido = recorrido;
        this.estado = estado;
        this.fechaAsignacion = fechaAsignacion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.kmEstimados = kmEstimados;
        this.diasEstimados = diasEstimados;
        this.tanquesEstimados = tanquesEstimados;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Chofer getChofer() {
        return chofer;
    }

    public void setChofer(Chofer chofer) {
        this.chofer = chofer;
    }

    public Camion getCamion() {
        return camion;
    }

    public void setCamion(Camion camion) {
        this.camion = camion;
    }

    public Recorrido getRecorrido() {
        return recorrido;
    }

    public void setRecorrido(Recorrido recorrido) {
        this.recorrido = recorrido;
    }

    public EstadoViaje getEstado() {
        return estado;
    }

    public void setEstado(EstadoViaje estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(LocalDateTime fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDateTime fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDateTime getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDateTime fechaFin) {
        this.fechaFin = fechaFin;
    }

    public Integer getKmEstimados() {
        return kmEstimados;
    }

    public void setKmEstimados(Integer kmEstimados) {
        this.kmEstimados = kmEstimados;
    }

    public Integer getDiasEstimados() {
        return diasEstimados;
    }

    public void setDiasEstimados(Integer diasEstimados) {
        this.diasEstimados = diasEstimados;
    }

    public Integer getTanquesEstimados() {
        return tanquesEstimados;
    }

    public void setTanquesEstimados(Integer tanquesEstimados) {
        this.tanquesEstimados = tanquesEstimados;
    }

    public void iniciar() {
        if (estado != EstadoViaje.PENDIENTE) {
            throw new IllegalStateException("Solo se puede iniciar un viaje PENDIENTE");
        }
        this.estado = EstadoViaje.EN_CURSO;
        this.fechaInicio = LocalDateTime.now();
    }

    public void finalizar() {
        if (estado != EstadoViaje.EN_CURSO) {
            throw new IllegalStateException("Solo se puede finalizar un viaje EN_CURSO");
        }
        this.estado = EstadoViaje.FINALIZADO;
        this.fechaFin = LocalDateTime.now();
    }

    public void cancelar() {
        if (estado == EstadoViaje.FINALIZADO) {
            throw new IllegalStateException("No se puede cancelar un viaje FINALIZADO");
        }
        this.estado = EstadoViaje.CANCELADO;
    }

    // --- Cálculos (snapshots) ---
    private int calcularDias(int km) {
        final int KM_POR_DIA = 200;
        return (int) Math.ceil(km / (double) KM_POR_DIA);
    }

    private int calcularTanques(int km, Camion camion) {
        if (camion == null) return 0;
        double autonomiaKm = camion.calcularAutonomiaKm(); // tanque / consumo (L/km)
        if (autonomiaKm <= 0) return 0;
        return (int) Math.ceil(km / autonomiaKm); // incluye tanque inicial
    }
}