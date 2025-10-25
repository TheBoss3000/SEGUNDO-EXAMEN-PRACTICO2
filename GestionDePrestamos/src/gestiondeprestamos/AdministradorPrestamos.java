/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package gestiondeprestamos;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
/**
 *
 * @author Ulises
 */
public class AdministradorPrestamos {
   private final List<Equipo> equipos = new ArrayList<>();
    private final List<Prestamo> prestamos = new ArrayList<>();

    private int nextEquipoId = 1;
    private int nextPrestamoId = 1;

    private final Path equiposCSV = Paths.get("equipos.csv");
    private final Path prestamosCSV = Paths.get("prestamos.csv");

    public AdministradorPrestamos(){ cargar(); }

    //Equipos 
    public Equipo agregarEquipo(String nombre, TiposDeEquipo tipo){
        Equipo e = new Equipo(nextEquipoId++, nombre, tipo);
        e.validar();
        equipos.add(e);
        guardarEquipos();
        return e;
    }

    public boolean modificarEquipo(int id, String nuevoNombre, TiposDeEquipo nuevoTipo, Boolean disponible){
        Equipo e = buscarEquipo(id);
        if (e == null) return false;
        if (nuevoNombre != null) e.setNombre(nuevoNombre);
        if (nuevoTipo != null) e.setTipo(nuevoTipo);
        if (disponible != null) e.setDisponible(disponible);
        e.validar();
        guardarEquipos();
        return true;
    }

    public List<Equipo> listarEquipos(){ return Collections.unmodifiableList(equipos); }
    public Equipo buscarEquipo(int id){
        for (Equipo e : equipos) if (e.getId()==id) return e;
        return null;
    }

    //Prestamos
    public Prestamo registrarPrestamoDocente(int equipoId, String responsable, String departamento,
                                             LocalDate fecha, LocalTime hi, LocalTime hf){
        Equipo e = validarEquipoDisponible(equipoId, fecha, hi, hf);
        Prestamo p = new PrestamoDocente(nextPrestamoId++, e, responsable, departamento, fecha, hi, hf);
        crearPrestamoComun(e, p);
        return p;
    }

    public Prestamo registrarPrestamoEstudiante(int equipoId, String responsable, String carnet,
                                                LocalDate fecha, LocalTime hi, LocalTime hf){
        Equipo e = validarEquipoDisponible(equipoId, fecha, hi, hf);
        Prestamo p = new PrestamoEstudiante(nextPrestamoId++, e, responsable, carnet, fecha, hi, hf);
        crearPrestamoComun(e, p);
        return p;
    }

    private void crearPrestamoComun(Equipo e, Prestamo p){
        p.validar();
        e.setDisponible(false);
        prestamos.add(p);
        guardarEquipos();
        guardarPrestamos();
    }

    private Equipo validarEquipoDisponible(int equipoId, LocalDate fecha, LocalTime hi, LocalTime hf){
        Equipo e = buscarEquipo(equipoId);
        if (e == null) throw new IllegalArgumentException("No existe equipo con id "+equipoId);
        if (!e.isDisponible()) throw new Excepciones("El equipo ya está marcado como NO disponible.");
        // validar solapamiento de horarios en la misma fecha
        boolean solapa = prestamos.stream()
                .filter(pr -> pr.getEquipo().getId()==equipoId && pr.getFecha().equals(fecha)
                        && pr.getEstado()==EstadosPrestamo.EN_PRESTAMO)
                .anyMatch(pr -> pr.getHoraInicio().isBefore(hf) && hi.isBefore(pr.getHoraFin()==null?LocalTime.MAX:pr.getHoraFin()));
        if (solapa) throw new Excepciones("Existe solapamiento de horario para ese equipo.");
        return e;
    }

    public boolean devolverPrestamo(int prestamoId, LocalTime horaFinReal){
        for (Prestamo p : prestamos){
            if (p.getId()==prestamoId && p.getEstado()==EstadosPrestamo.EN_PRESTAMO){
                p.devolver(horaFinReal);
                guardarEquipos();
                guardarPrestamos();
                return true;
            }
        }
        return false;
    }

    public List<Prestamo> listarPrestamos(){ return Collections.unmodifiableList(prestamos); }

    public List<Prestamo> buscarPrestamosActivosPorTipo(TiposDeEquipo tipo){
        return prestamos.stream()
                .filter(p -> p.getEstado()==EstadosPrestamo.EN_PRESTAMO && p.getEquipo().getTipo()==tipo)
                .collect(Collectors.toList());
    }

    // Top 3 equipos más solicitados 
    public List<Equipo> top3EquiposMasSolicitados(){
        return equipos.stream()
                .sorted(Comparator.comparingInt(Equipo::getConteoPrestamos).reversed())
                .limit(3).collect(Collectors.toList());
    }

    // Porcentaje de uso por equipo 
    public Map<Equipo, Double> porcentajeUso(){
       long t = equipos.stream().mapToLong(Equipo::getMinutosUsoAcumulado).sum();
    final long total = (t == 0 ? 1 : t);  

    return equipos.stream().collect(Collectors.toMap(
            Function.identity(),
            e -> (100.0 * e.getMinutosUsoAcumulado()) / total
    ));
}

    // Exporta a TXT 
    public Path exportarReportesTXT() {
        Path out = Paths.get("reportes_prestamos.txt");
        try (BufferedWriter w = Files.newBufferedWriter(out)) {
            w.write("=== REPORTES DE PRESTAMOS ITCA ===\n\n");

            w.write("Top 3 equipos más solicitados:\n");
            int i=1;
            for (Equipo e : top3EquiposMasSolicitados()) {
                w.write(String.format("%d) %s (id=%d) - %d prestamos\n", i++, e.getNombre(), e.getId(), e.getConteoPrestamos()));
            }
            w.write("\nPrestamos activos por tipo de equipo:\n");
            for (TiposDeEquipo t : TiposDeEquipo.values()) {
                long c = prestamos.stream()
                        .filter(p -> p.getEstado()==EstadosPrestamo.EN_PRESTAMO && p.getEquipo().getTipo()==t).count();
                w.write(String.format("- %s: %d\n", t, c));
            }

            w.write("\nPorcentaje de uso (relativo al total de minutos registrados):\n");
            porcentajeUso().forEach((e,porc) -> {
                try {
                    w.write(String.format("- %s (id=%d): %.2f%%\n", e.getNombre(), e.getId(), porc));
                } catch (IOException ex) { /* ignore */ }
            });
        } catch (IOException e) {
            System.out.println("No se pudo exportar reportes: "+e.getMessage());
        }
        return out;
    }

    private void cargar() {
        // Equipos primero
        if (Files.exists(equiposCSV)) {
            try {
                List<String> lines = Files.readAllLines(equiposCSV);
                for (String ln : lines) {
                    if (ln.trim().isEmpty()) continue;
                    equipos.add(Equipo.fromCSV(ln));
                }
                nextEquipoId = equipos.stream().mapToInt(Equipo::getId).max().orElse(0) + 1;
            } catch (IOException e){ System.out.println("Error leyendo equipos.csv: "+e.getMessage()); }
        }
        // Prestamos
        if (Files.exists(prestamosCSV)) {
            Map<Integer,Equipo> idx = equipos.stream().collect(Collectors.toMap(Equipo::getId, e->e));
            try {
                for (String ln : Files.readAllLines(prestamosCSV)) {
                    if (ln.trim().isEmpty()) continue;
                    String[] p = ln.split(";", -1);
                    Prestamo pr;
                    if ("DOCENTE".equals(p[0])) pr = PrestamoDocente.fromCSV(p, idx);
                    else pr = PrestamoEstudiante.fromCSV(p, idx);
                    prestamos.add(pr);
                }
                nextPrestamoId = prestamos.stream().mapToInt(Prestamo::getId).max().orElse(0) + 1;
            } catch (IOException e){ System.out.println("Error leyendo prestamos.csv: "+e.getMessage()); }
        }
    }

    public void guardarEquipos() {
        try (BufferedWriter w = Files.newBufferedWriter(equiposCSV)) {
            for (Equipo e : equipos) { w.write(e.toCSV()); w.newLine(); }
        } catch (IOException e){ System.out.println("No se pudo guardar equipos: "+e.getMessage()); }
    }

    public void guardarPrestamos() {
        try (BufferedWriter w = Files.newBufferedWriter(prestamosCSV)) {
            for (Prestamo p : prestamos) { w.write(p.toCSV()); w.newLine(); }
        } catch (IOException e){ System.out.println("No se pudo guardar prestamos: "+e.getMessage()); }
    }
}