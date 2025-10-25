/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package gestiondeprestamos;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
/**
 *
 * @author Ulises
 */
public abstract class Prestamo implements Validaciones{
    protected int id;
    protected Equipo equipo;
    protected String responsable;     
    protected LocalDate fecha;
    protected LocalTime horaInicio;
    protected LocalTime horaFin;      
    protected EstadosPrestamo estado = EstadosPrestamo.EN_PRESTAMO;

    public static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter TF = DateTimeFormatter.ofPattern("HH:mm");

    protected Prestamo(int id, Equipo equipo, String responsable,
                       LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) {
        this.id = id;
        this.equipo = equipo;
        this.responsable = responsable;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public int getId(){ return id; }
    public Equipo getEquipo(){ return equipo; }
    public EstadosPrestamo getEstado(){ return estado; }
    public String getResponsable(){ return responsable; }
    public LocalDate getFecha(){ return fecha; }
    public LocalTime getHoraInicio(){ return horaInicio; }
    public LocalTime getHoraFin(){ return horaFin; }

    public abstract String tipoPrestamo(); 

    public void devolver(LocalTime horaFinReal) {
        if (estado != EstadosPrestamo.EN_PRESTAMO) return;
        this.horaFin = horaFinReal;
        long minutos = java.time.Duration.between(horaInicio, horaFin).toMinutes();
        equipo.sumarMinutosUso(minutos);
        equipo.setDisponible(true);
        estado = EstadosPrestamo.DEVUELTO;
        equipo.sumarPrestamo();
        if (horaFin.isAfter(LocalTime.of(23, 0))) {
            estado = EstadosPrestamo.RETRASADO;
        }
    }

    @Override public void validar() throws IllegalArgumentException {
        if (equipo == null) throw new IllegalArgumentException("Equipo requerido.");
        if (responsable == null || responsable.trim().isEmpty()) throw new IllegalArgumentException("Responsable vacío.");
        if (fecha == null) throw new IllegalArgumentException("Fecha requerida.");
        if (horaInicio == null) throw new IllegalArgumentException("Hora inicio requerida.");
        if (horaFin != null && !horaFin.isAfter(horaInicio))
            throw new IllegalArgumentException("Hora fin debe ser mayor a hora inicio.");
    }

    @Override public String toString() {
        String hf = (horaFin==null?"--:--":horaFin.format(TF));
        return String.format("%s{id=%d, equipo=%d-%s, resp='%s', %s %s-%s, estado=%s}",
                tipoPrestamo(), id, equipo.getId(), equipo.getNombre(), responsable,
                fecha.format(DF), horaInicio.format(TF), hf, estado);
    }

    public String toCSV() {
        String hf = (horaFin==null?"":horaFin.format(TF));
        return tipoPrestamo()+";"+id+";"+equipo.getId()+";"+responsable.replace(";",",")+";"+
               fecha.format(DF)+";"+horaInicio.format(TF)+";"+hf+";"+estado.name()+";"+extraCSV();
    }
    protected abstract String extraCSV();
}