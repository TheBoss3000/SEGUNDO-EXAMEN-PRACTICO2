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
public class PrestamoDocente extends Prestamo{
       private String departamento;

    public PrestamoDocente(int id, Equipo equipo, String responsable, String departamento,
                           LocalDate fecha, LocalTime hi, LocalTime hf) {
        super(id, equipo, responsable, fecha, hi, hf);
        this.departamento = departamento;
    }

    public String getDepartamento(){ return departamento; }

    @Override public String tipoPrestamo() { return "DOCENTE"; }

    @Override protected String extraCSV() { return departamento==null?"":departamento.replace(";",","); }

    public static PrestamoDocente fromCSV(String[] p, java.util.Map<Integer,Equipo> indexEquipos) {
        Equipo e = indexEquipos.get(Integer.parseInt(p[2]));
        PrestamoDocente pr = new PrestamoDocente(
                Integer.parseInt(p[1]), e, p[3],  p.length > 8 ? p[8] : "",
                LocalDate.parse(p[4], DF),
                LocalTime.parse(p[5], TF),
                 (p.length > 6 && p[6] != null && !p[6].trim().isEmpty())
            ? LocalTime.parse(p[6].trim(), TF)
            : null
        );
        pr.estado = EstadosPrestamo.valueOf(p[7]);
        return pr;
    }
}