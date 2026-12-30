package com.example.conexionrealtimedatabase;

public class Paciente {
    private String nombre;
    private String apellidos;
    private String grupoSanguineo;
    private String nuhsa;

    // Requerido para convertir documentos JSON de Firebase en objetos Java.
    public Paciente() { }

    public Paciente(String nombre, String apellidos, String grupoSanguineo, String nuhsa) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.grupoSanguineo = grupoSanguineo;
        this.nuhsa = nuhsa;
    }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getGrupoSanguineo() { return grupoSanguineo; }
    public void setGrupoSanguineo(String grupoSanguineo) { this.grupoSanguineo = grupoSanguineo; }
    public String getNuhsa() { return nuhsa; }
    public void setNuhsa(String nuhsa) { this.nuhsa = nuhsa; }

    @Override public String toString() {
        return nuhsa + " · " + nombre + " " + apellidos + " · " + grupoSanguineo;
    }
}
