package com.cursosent.inventario;

public class Devolucion {
    private String id;
    private String solicitudId;
    private String nombreInstructor;
    private String codigoInstructor;
    private String emailInstructor;
    private String tipoEquipo;
    private String marcaEquipo;
    private String modeloEquipo;
    private int cantidadDevuelta;
    private String fechaSolicitud;
    private String fechaDevolucion;
    private String observaciones;
    private String equipoId;

    public Devolucion() {
    }

    public Devolucion(String id, String solicitudId, String nombreInstructor,
                      String codigoInstructor, String emailInstructor, String tipoEquipo,
                      String marcaEquipo, String modeloEquipo, int cantidadDevuelta,
                      String fechaSolicitud, String fechaDevolucion, String observaciones,
                      String equipoId) {
        this.id = id;
        this.solicitudId = solicitudId;
        this.nombreInstructor = nombreInstructor;
        this.codigoInstructor = codigoInstructor;
        this.emailInstructor = emailInstructor;
        this.tipoEquipo = tipoEquipo;
        this.marcaEquipo = marcaEquipo;
        this.modeloEquipo = modeloEquipo;
        this.cantidadDevuelta = cantidadDevuelta;
        this.fechaSolicitud = fechaSolicitud;
        this.fechaDevolucion = fechaDevolucion;
        this.observaciones = observaciones;
        this.equipoId = equipoId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSolicitudId() {
        return solicitudId;
    }

    public void setSolicitudId(String solicitudId) {
        this.solicitudId = solicitudId;
    }

    public String getNombreInstructor() {
        return nombreInstructor;
    }

    public void setNombreInstructor(String nombreInstructor) {
        this.nombreInstructor = nombreInstructor;
    }

    public String getCodigoInstructor() {
        return codigoInstructor;
    }

    public void setCodigoInstructor(String codigoInstructor) {
        this.codigoInstructor = codigoInstructor;
    }

    public String getEmailInstructor() {
        return emailInstructor;
    }

    public void setEmailInstructor(String emailInstructor) {
        this.emailInstructor = emailInstructor;
    }

    public String getTipoEquipo() {
        return tipoEquipo;
    }

    public void setTipoEquipo(String tipoEquipo) {
        this.tipoEquipo = tipoEquipo;
    }

    public String getMarcaEquipo() {
        return marcaEquipo;
    }

    public void setMarcaEquipo(String marcaEquipo) {
        this.marcaEquipo = marcaEquipo;
    }

    public String getModeloEquipo() {
        return modeloEquipo;
    }

    public void setModeloEquipo(String modeloEquipo) {
        this.modeloEquipo = modeloEquipo;
    }

    public int getCantidadDevuelta() {
        return cantidadDevuelta;
    }

    public void setCantidadDevuelta(int cantidadDevuelta) {
        this.cantidadDevuelta = cantidadDevuelta;
    }

    public String getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(String fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public String getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(String fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getEquipoId() {
        return equipoId;
    }

    public void setEquipoId(String equipoId) {
        this.equipoId = equipoId;
    }
}