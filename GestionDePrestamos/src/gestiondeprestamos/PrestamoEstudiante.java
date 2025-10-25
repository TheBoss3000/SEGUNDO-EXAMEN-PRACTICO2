/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package gestiondeprestamos;

import java.time.LocalDate;
import java.time.LocalTime;
/**
 *
 * @author Ulises
 */
public class PrestamoEstudiante extends Prestamo{
 private String carnet;

    public PrestamoEstudiante(int id, Equipo equipo, String responsable, String carnet,
                              LocalDate fecha, LocalTime hi, LocalTime hf) {
        super(id, equipo, responsable, fecha, hi, hf);
        this.carnet = carnet;
    }

    public String getCarnet(){ return carnet; }

    @Override public String tipoPrestamo() { return "ESTUDIANTE"; }

    @Override protected String extraCSV() { return carnet==null?"":carnet.replace(";",","); }

    public static PrestamoEstudiante fromCSV(String[] p, java.util.Map<Integer,Equipo> indexEquipos) {
        Equipo e = indexEquipos.get(Integer.parseInt(p[2]));
        PrestamoEstudiante pr = new PrestamoEstudiante(
                Integer.parseInt(p[1]), e, p[3], p.length > 8 ? p[8] : "",
                java.time.LocalDate.parse(p[4], DF),
                java.time.LocalTime.parse(p[5], TF),
                 (p.length > 6 && p[6] != null && !p[6].trim().isEmpty())
            ? LocalTime.parse(p[6].trim(), TF)
            : null
        );
        pr.estado = EstadosPrestamo.valueOf(p[7]);
        return pr;
    }
}
