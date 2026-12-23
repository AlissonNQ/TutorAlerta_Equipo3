package tutoralerta.modelo;

import java.time.LocalDate;

public class Estudiante{
    private final String cedula;
    private String nombres;
    private String apellidos;
    private String correo;
    private final LocalDate fechaRegistro;

    public Estudiante(String cedula, String nombres, String apellidos, String correo){
        this(cedula, nombres, apellidos, correo, null);
    }

    public Estudiante(String cedula, String nombres, String apellidos, String correo, LocalDate fechaRegistro){
        this.cedula = cedula;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.correo = correo;
        this.fechaRegistro = fechaRegistro;
    }

    public String getCedula(){
        return cedula;
    }
    public String getNombres(){
        return nombres;
    }
    public String getApellidos(){
        return apellidos;
    }
    public String getCorreo(){
        return correo;
    }
    public LocalDate getFechaRegistro(){
        return fechaRegistro;
    }
    public void setNombres(String nombres){
        this.nombres = nombres;
    }
    public void setApellidos(String apellidos){
        this.apellidos = apellidos;
    }
    public void setCorreo(String correo){
        this.correo = correo;
    }
    
    @Override
    public String toString(){
        return apellidos + " " + nombres + " (" + cedula + ")";
    }
}
