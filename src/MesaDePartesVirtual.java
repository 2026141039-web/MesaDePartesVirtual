import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;

/**
 * Sistema de Mesa de Partes Virtual.
 * Usa Cola (Queue - FIFO) para solicitudes pendientes, Pila (Deque - LIFO)
 * para el historial de atendidas, ArrayList para registro y fichero .txt.
 */
public class MesaDePartesVirtual {
    private static final String ARCHIVO_REPORTE = "solicitudes.txt";

    /** Tipos de trámites disponibles. */
    public enum TipoDocumento {
        CONSTANCIA_ESTUDIOS, CONSTANCIA_LOGROS, CERTIFICADO_NOTAS
    }

    /** Modelo de una solicitud de trámite. */
    public static class Solicitud {
        private final String codigo;
        private final String estudiante;
        private final TipoDocumento tipo;
        private boolean atendida;

        public Solicitud(String codigo, String estudiante, TipoDocumento tipo) {
            if (codigo == null || codigo.trim().isEmpty()) {
                throw new IllegalArgumentException("El código no puede estar vacío.");
            }
            if (estudiante == null || estudiante.trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre del estudiante no puede estar vacío.");
            }
            if (tipo == null) {
                throw new IllegalArgumentException("El tipo de documento no puede ser nulo.");
            }
            this.codigo = codigo.trim();
            this.estudiante = estudiante.trim();
            this.tipo = tipo;
            this.atendida = false;
        }

        public String getCodigo() { return codigo; }
        public String getEstudiante() { return estudiante; }
        public TipoDocumento getTipo() { return tipo; }
        public boolean isAtendida() { return atendida; }
        public void marcarAtendida() { this.atendida = true; }

        @Override
        public String toString() {
            String estado = atendida ? "ATENDIDA" : "PENDIENTE";
            return "[" + codigo + "] " + estudiante + " - " + tipo + " (" + estado + ")";
        }
    }

    private final Queue<Solicitud> colaPendientes = new LinkedList<>();
    private final Deque<Solicitud> pilaAtendidas = new ArrayDeque<>();
    private final List<Solicitud> registroGeneral = new ArrayList<>();

    /**
     * Registra una nueva solicitud en la cola de atención.
     *
     * @param solicitud Solicitud a ingresar (no nula).
     * @throws IllegalArgumentException Si la solicitud es nula.
     */
    public void registrar(Solicitud solicitud) {
        if (solicitud == null) {
            throw new IllegalArgumentException("La solicitud no puede ser nula.");
        }
        colaPendientes.offer(solicitud);
        registroGeneral.add(solicitud);
    }

    /**
     * Atiende la primera solicitud en espera (FIFO) y la pasa al historial (LIFO).
     *
     * @return La solicitud atendida, o null si la cola está vacía.
     */
    public Solicitud atenderSiguiente() {
        Solicitud siguiente = colaPendientes.poll();
        if (siguiente != null) {
            siguiente.marcarAtendida();
            pilaAtendidas.push(siguiente);
        }
        return siguiente;
    }

    public int totalPendientes() { return colaPendientes.size(); }
    public int totalAtendidas() { return pilaAtendidas.size(); }
    public Solicitud verUltimaAtendida() { return pilaAtendidas.peek(); }

    /** Guarda todas las solicitudes en un archivo de texto. */
    public void guardarEnArchivo() throws IOException {
        try (FileWriter fw = new FileWriter(ARCHIVO_REPORTE)) {
            for (Solicitud s : registroGeneral) {
                fw.write(s.toString() + System.lineSeparator());
            }
        }
    }

    /** Menú principal por consola. */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        MesaDePartesVirtual sistema = new MesaDePartesVirtual();
        int opcion = -1;

        while (opcion != 0) {
            System.out.println("\n--- MESA DE PARTES VIRTUAL ---");
            System.out.println("1. Registrar solicitud");
            System.out.println("2. Ver pendientes (Cola)");
            System.out.println("3. Atender siguiente solicitud");
            System.out.println("4. Ver historial de atendidas (Pila)");
            System.out.println("5. Guardar en solicitudes.txt");
            System.out.println("0. Salir");
            System.out.print("Opción: ");

            if (!sc.hasNextInt()) {
                sc.nextLine();
                continue;
            }
            opcion = sc.nextInt();
            sc.nextLine();

            if (opcion == 1) {
                System.out.print("Código (ej. TR-01): ");
                String cod = sc.nextLine();
                System.out.print("Estudiante: ");
                String est = sc.nextLine();
                System.out.println("1. Constancia Estudios | 2. Logros | 3. Certificado Notas");
                int t = sc.nextInt();
                sc.nextLine();
                TipoDocumento tipo = (t == 1) ? TipoDocumento.CONSTANCIA_ESTUDIOS
                        : (t == 2) ? TipoDocumento.CONSTANCIA_LOGROS : TipoDocumento.CERTIFICADO_NOTAS;
                try {
                    sistema.registrar(new Solicitud(cod, est, tipo));
                    System.out.println("Registrada con éxito.");
                } catch (IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            } else if (opcion == 2) {
                System.out.println("Pendientes: " + sistema.colaPendientes);
            } else if (opcion == 3) {
                Solicitud atendida = sistema.atenderSiguiente();
                System.out.println(atendida != null ? "Atendida: " + atendida : "No hay pendientes.");
            } else if (opcion == 4) {
                System.out.println("Historial: " + sistema.pilaAtendidas);
            } else if (opcion == 5) {
                try {
                    sistema.guardarEnArchivo();
                    System.out.println("Guardado en " + ARCHIVO_REPORTE);
                } catch (IOException e) {
                    System.out.println("Error al guardar: " + e.getMessage());
                }
            }
        }
        sc.close();
    }
}