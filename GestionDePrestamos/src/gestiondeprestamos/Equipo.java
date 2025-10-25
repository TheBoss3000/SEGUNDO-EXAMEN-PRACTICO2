/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package gestiondeprestamos;
import java.util.Objects;
/**
 *
 * @author Ulises
 */
public class Equipo implements Validaciones {
  private int id;
    private String nombre;
    private TiposDeEquipo tipo;
    private boolean disponible = true;

    private int conteoPrestamos = 0;
    private long minutosUsoAcumulado = 0;

    public Equipo(int id, String nombre, TiposDeEquipo tipo) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String n) { this.nombre = n; }
    public TiposDeEquipo getTipo() { return tipo; }
    public void setTipo(TiposDeEquipo t) { this.tipo = t; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean d) { this.disponible = d; }

    public int getConteoPrestamos() { return conteoPrestamos; }
    public long getMinutosUsoAcumulado() { return minutosUsoAcumulado; }

    public void sumarPrestamo() { conteoPrestamos++; }
    public void sumarMinutosUso(long min) { minutosUsoAcumulado += Math.max(0, min); }

    @Override public String toString() {
        return String.format("Equipo{id=%d, nombre='%s', tipo=%s, disponible=%s, prestamos=%d, minUso=%d}",
                id, nombre, tipo, disponible ? "SI" : "NO", conteoPrestamos, minutosUsoAcumulado);
    }

    @Override public void validar() {
        if (nombre == null || nombre.trim().isEmpty()) throw new IllegalArgumentException("Nombre de equipo vacío.");
        if (tipo == null) throw new IllegalArgumentException("Tipo de equipo requerido.");
    }

    public String toCSV() {
        return id+";"+nombre.replace(";",",")+";"+tipo.name()+";"+(disponible?"1":"0")+";"+conteoPrestamos+";"+minutosUsoAcumulado;
    }
    public static Equipo fromCSV(String line) {
        String[] p = line.split(";", -1);
        Equipo e = new Equipo(Integer.parseInt(p[0]), p[1], TiposDeEquipo.valueOf(p[2]));
        e.disponible = "1".equals(p[3]);
        e.conteoPrestamos = Integer.parseInt(p[4]);
        e.minutosUsoAcumulado = Long.parseLong(p[5]);
        return e;
    }

    @Override public boolean equals(Object o){ return (o instanceof Equipo) && ((Equipo)o).id==id; }
    @Override public int hashCode(){ return Objects.hash(id); }
}