package com.cursosent.inventario;

public class Solicitud {
    private String id;
    private String nombreInstructor;
    private String codigoInstructor;
    private String emailInstructor;
    private String tipoEquipo;
    private String marcaEquipo;
    private String modeloEquipo;
    private int cantidadSolicitada;
    private String fechaSolicitud;
    private String estado;
    private String observaciones;
    private String equipoId;
    private boolean devuelto;
    private String fechaDevolucion;
    private String observacionesDevolucion;

    public Solicitud() {
    }

    public Solicitud(String id, String nombreInstructor, String codigoInstructor,
                     String emailInstructor, String tipoEquipo, String marcaEquipo,
                     String modeloEquipo, int cantidadSolicitada, String fechaSolicitud,
                     String estado, String observaciones, String equipoId,
                     boolean devuelto, String fechaDevolucion, String observacionesDevolucion) {
        this.id = id;
        this.nombreInstructor = nombreInstructor;
        this.codigoInstructor = codigoInstructor;
        this.emailInstructor = emailInstructor;
        this.tipoEquipo = tipoEquipo;
        this.marcaEquipo = marcaEquipo;
        this.modeloEquipo = modeloEquipo;
        this.cantidadSolicitada = cantidadSolicitada;
        this.fechaSolicitud = fechaSolicitud;
        this.estado = estado;
        this.observaciones = observaciones;
        this.equipoId = equipoId;
        this.devuelto = devuelto;
        this.fechaDevolucion = fechaDevolucion;
        this.observacionesDevolucion = observacionesDevolucion;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public int getCantidadSolicitada() {
        return cantidadSolicitada;
    }

    public void setCantidadSolicitada(int cantidadSolicitada) {
        this.cantidadSolicitada = cantidadSolicitada;
    }

    public String getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(String fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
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

    public boolean isDevuelto() {
        return devuelto;
    }

    public void setDevuelto(boolean devuelto) {
        this.devuelto = devuelto;
    }

    public String getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(String fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public String getObservacionesDevolucion() {
        return observacionesDevolucion;
    }

    public void setObservacionesDevolucion(String observacionesDevolucion) {
        this.observacionesDevolucion = observacionesDevolucion;
    }
}