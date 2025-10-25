/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package gestiondeprestamos;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
/**
 *
 * @author Ulises
 */
public class GestionDePrestamos {

    private static final Scanner sc = new Scanner(System.in);
    private static final AdministradorPrestamos repo = new AdministradorPrestamos();
    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter TF = DateTimeFormatter.ofPattern("HH:mm");
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        boolean salir = false;
        while (!salir) {
            System.out.println("\n===== GESTOR DE PRÉSTAMOS DE EQUIPOS =====");
            System.out.println("1) Registrar equipo");
            System.out.println("2) Modificar equipo");
            System.out.println("3) Listar equipos");
            System.out.println("4) Registrar préstamo DOCENTE");
            System.out.println("5) Registrar préstamo ESTUDIANTE");
            System.out.println("6) Devolver préstamo");
            System.out.println("7) Listar préstamos");
            System.out.println("8) Reportes");
            System.out.println("9) Exportar reportes a TXT");
            System.out.println("0) Salir");
            System.out.print("Opción: ");
            String op = sc.nextLine().trim();

            try {
                switch (op) {
                    case "1": registrarEquipo(); break;
                    case "2": modificarEquipo(); break;
                    case "3": listarEquipos(); break;
                    case "4": registrarPrestamoDocente(); break;
                    case "5": registrarPrestamoEstudiante(); break;
                    case "6": devolverPrestamo(); break;
                    case "7": listarPrestamos(); break;
                    case "8": mostrarReportes(); break;
                    case "9":
                        java.nio.file.Path p = repo.exportarReportesTXT();
                        System.out.println("Reporte exportado a: " + p.toAbsolutePath());
                        break;
                    case "0": salir = true; break;
                    default: System.out.println("Opción inválida.");
                }
            } catch (Excepciones ex) {
                System.out.println("No disponible: " + ex.getMessage());
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
        System.out.println("¡Hasta luego!");
    }

    // Equipos 
    private static void registrarEquipo() {
        System.out.println("\n-- Registrar Equipo --");
        System.out.print("Nombre: ");
        String nombre = sc.nextLine().trim();
        TiposDeEquipo tipo = leerTipoEquipo();
        Equipo e = repo.agregarEquipo(nombre, tipo);
        System.out.println("Equipo registrado: " + e);
    }

    private static void modificarEquipo() {
        System.out.println("\n-- Modificar Equipo --");
        listarEquipos();
        System.out.print("ID del equipo a modificar: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Nuevo nombre (Enter para dejar): ");
        String nombre = sc.nextLine();
        System.out.print("Cambiar tipo (S/N): ");
        String ch = sc.nextLine().trim().toUpperCase();
        TiposDeEquipo tipo = null;
        if ("S".equals(ch)) tipo = leerTipoEquipo();
        System.out.print("¿Cambiar disponibilidad? (S/N): ");
        Boolean disp = null;
        if ("S".equalsIgnoreCase(sc.nextLine().trim())) {
            System.out.print("Disponible (S=Sí / N=No): ");
            disp = "S".equalsIgnoreCase(sc.nextLine().trim());
        }
        boolean ok = repo.modificarEquipo(id, nombre.trim().isEmpty()?null:nombre, tipo, disp);
        System.out.println(ok ? "Equipo actualizado." : "No se encontró el equipo.");
    }

    private static void listarEquipos() {
        List<Equipo> lista = repo.listarEquipos();
        if (lista.isEmpty()) { System.out.println("(sin equipos)"); return; }
        lista.forEach(System.out::println);
    }

    private static TiposDeEquipo leerTipoEquipo() {
        System.out.println("Tipo (1=LAPTOP, 2=PROYECTOR, 3=KIT_ELECTRONICA, 4=IMPRESORA, 5=OTRO): ");
        String op = sc.nextLine().trim();
        switch (op) {
            case "1": return TiposDeEquipo.LAPTOP;
            case "2": return TiposDeEquipo.PROYECTOR;
            case "3": return TiposDeEquipo.KIT_ELECTRONICA;
            case "4": return TiposDeEquipo.IMPRESORA;
            default: return TiposDeEquipo.OTRO;
        }
    }

    //Prestamos 
    private static void registrarPrestamoDocente() {
        System.out.println("\n-- Registrar Préstamo DOCENTE --");
        listarEquipos();
        System.out.print("ID Equipo: ");
        int idEq = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Responsable (Docente): ");
        String resp = sc.nextLine().trim();
        System.out.print("Departamento: ");
        String dep = sc.nextLine().trim();
        LocalDate f = leerFecha();
        LocalTime hi = leerHora("Hora inicio (HH:MM): ");
        LocalTime hf = leerHora("Hora fin (HH:MM): ");

        Prestamo p = repo.registrarPrestamoDocente(idEq, resp, dep, f, hi, hf);
        System.out.println("Préstamo creado: " + p);
    }

    private static void registrarPrestamoEstudiante() {
        System.out.println("\n-- Registrar Préstamo ESTUDIANTE --");
        listarEquipos();
        System.out.print("ID Equipo: ");
        int idEq = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Responsable (Estudiante): ");
        String resp = sc.nextLine().trim();
        System.out.print("Carnet: ");
        String carnet = sc.nextLine().trim();
        LocalDate f = leerFecha();
        LocalTime hi = leerHora("Hora inicio (HH:MM): ");
        LocalTime hf = leerHora("Hora fin (HH:MM): ");

        Prestamo p = repo.registrarPrestamoEstudiante(idEq, resp, carnet, f, hi, hf);
        System.out.println("Préstamo creado: " + p);
    }

    private static void devolverPrestamo() {
        System.out.println("\n-- Devolver Préstamo --");
        listarPrestamos();
        System.out.print("ID de préstamo a devolver: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        LocalTime hf = leerHora("Hora fin real (HH:MM): ");
        boolean ok = repo.devolverPrestamo(id, hf);
        System.out.println(ok ? "Devuelto correctamente." : "No se encontró préstamo activo con ese ID.");
    }

    private static void listarPrestamos() {
        List<Prestamo> lista = repo.listarPrestamos();
        if (lista.isEmpty()) { System.out.println("(sin préstamos)"); return; }
        lista.forEach(System.out::println);
    }

    //Reportes 
    private static void mostrarReportes() {
        System.out.println("\n-- REPORTES --");

        System.out.println("Top 3 equipos más solicitados:");
        int i=1;
        for (Equipo e : repo.top3EquiposMasSolicitados()) {
            System.out.printf("%d) %s (id=%d) - %d préstamos\n", i++, e.getNombre(), e.getId(), e.getConteoPrestamos());
        }

        System.out.println("\nPréstamos activos por tipo de equipo:");
        for (TiposDeEquipo t : TiposDeEquipo.values()) {
            long c = repo.buscarPrestamosActivosPorTipo(t).size();
            System.out.printf("- %s: %d\n", t, c);
        }

        System.out.println("\nPorcentaje de uso de equipos (relativo al total de minutos registrados):");
        for (Map.Entry<Equipo, Double> en : repo.porcentajeUso().entrySet()) {
            System.out.printf("- %s (id=%d): %.2f%%\n", en.getKey().getNombre(), en.getKey().getId(), en.getValue());
        }
    }

    //fecha/hora
    private static LocalDate leerFecha() {
        System.out.print("Fecha (DD-MM-YYYY): ");
        String s = sc.nextLine().trim();
        return LocalDate.parse(s, DF);
    }
    private static LocalTime leerHora(String prompt) {
        System.out.print(prompt);
        String s = sc.nextLine().trim();
        return LocalTime.parse(s, TF);
    }
}