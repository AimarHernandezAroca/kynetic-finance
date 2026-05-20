package modelo;

import java.io.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

public class GestorDatos {
    private String archivoUsuario;
    private List<Movimiento> movimientos;

    public GestorDatos(String nombreUsuario) {
        this.archivoUsuario = "datos_" + nombreUsuario + ".txt";
        this.movimientos = new ArrayList<>();
        cargarDatos();
    }

    // Cargar datos desde archivo
    public void cargarDatos() {
        File f = new File(archivoUsuario);
        if (!f.exists()) return;
        
        movimientos.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                byte[] decodedBytes = Base64.getDecoder().decode(linea);
                String lineaDescifrada = new String(decodedBytes);
                Movimiento mov = Movimiento.fromFileString(lineaDescifrada);
                if (mov != null) {
                    movimientos.add(mov);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Guardar datos en archivo
    public void guardarDatos() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(archivoUsuario))) {
            for (Movimiento m : movimientos) {
                String linea = m.toFileString();
                String cifrada = Base64.getEncoder().encodeToString(linea.getBytes());
                pw.println(cifrada);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // CRUD
    public void agregarMovimiento(Movimiento movimiento) {
        movimientos.add(movimiento);
        guardarDatos();
    }

    public void eliminarMovimiento(Movimiento movimiento) {
        movimientos.remove(movimiento);
        guardarDatos();
    }

    public void actualizarMovimiento(Movimiento antiguo, Movimiento nuevo) {
        int index = movimientos.indexOf(antiguo);
        if (index != -1) {
            movimientos.set(index, nuevo);
            guardarDatos();
        }
    }

    public List<Movimiento> getMovimientos() {
        return new ArrayList<>(movimientos);
    }

    // CÁLCULOS Y ESTADÍSTICAS
    
    public double calcularTotalIngresos(List<Movimiento> lista) {
        return lista.stream()
            .filter(m -> m.getTipo().equals("INGRESO"))
            .mapToDouble(Movimiento::getMonto)
            .sum();
    }

    public double calcularTotalGastos(List<Movimiento> lista) {
        return lista.stream()
            .filter(m -> m.getTipo().equals("GASTO"))
            .mapToDouble(Movimiento::getMonto)
            .sum();
    }

    public double calcularBalance(List<Movimiento> lista) {
        return calcularTotalIngresos(lista) - calcularTotalGastos(lista);
    }

    // Totales por categoría
    public Map<String, Double> calcularPorCategoria() {
        Map<String, Double> totales = new HashMap<>();
        for (Movimiento m : movimientos) {
            if (m.getTipo().equals("GASTO")) {
                totales.merge(m.getCategoria(), m.getMonto(), Double::sum);
            }
        }
        return totales;
    }

    // Movimientos del mes actual
    public List<Movimiento> getMovimientosMesActual() {
        YearMonth mesActual = YearMonth.now();
        return movimientos.stream()
            .filter(m -> YearMonth.from(m.getFecha()).equals(mesActual))
            .toList();
    }

    // Movimientos del mes anterior
    public List<Movimiento> getMovimientosMesAnterior() {
        YearMonth mesAnterior = YearMonth.now().minusMonths(1);
        return movimientos.stream()
            .filter(m -> YearMonth.from(m.getFecha()).equals(mesAnterior))
            .toList();
    }

    // Últimos N movimientos
    public List<Movimiento> getUltimosMovimientos(int cantidad) {
        List<Movimiento> ordenados = new ArrayList<>(movimientos);
        ordenados.sort((m1, m2) -> m2.getFecha().compareTo(m1.getFecha()));
        return ordenados.stream().limit(cantidad).toList();
    }

    // Obtener años únicos
    public Set<String> getAniosUnicos() {
        Set<String> anios = new TreeSet<>();
        anios.add("TODOS");
        for (Movimiento m : movimientos) {
            anios.add(String.valueOf(m.getFecha().getYear()));
        }
        return anios;
    }

    // Datos para gráfico mensual
    public Map<String, double[]> getDatosMensuales(int anio) {
        Map<String, double[]> datos = new HashMap<>();
        double[] ingresos = new double[12];
        double[] gastos = new double[12];

        for (Movimiento m : movimientos) {
            if (m.getFecha().getYear() == anio) {
                int mes = m.getFecha().getMonthValue() - 1;
                if (m.getTipo().equals("INGRESO")) {
                    ingresos[mes] += m.getMonto();
                } else {
                    gastos[mes] += m.getMonto();
                }
            }
        }

        datos.put("INGRESOS", ingresos);
        datos.put("GASTOS", gastos);
        return datos;
    }
}