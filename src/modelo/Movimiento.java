package modelo;

import java.time.LocalDate;

public class Movimiento {
    private String tipo;
    private LocalDate fecha;
    private String concepto;
    private String categoria;
    private double monto;

    public Movimiento(String tipo, LocalDate fecha, String concepto, String categoria, double monto) {
        this.tipo = tipo;
        this.fecha = fecha;
        this.concepto = concepto;
        this.categoria = categoria;
        this.monto = monto;
    }

    // Getters
    public String getTipo() { return tipo; }
    public LocalDate getFecha() { return fecha; }
    public String getConcepto() { return concepto; }
    public String getCategoria() { return categoria; }
    public double getMonto() { return monto; }

    // Setters
    public void setTipo(String tipo) { this.tipo = tipo; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public void setConcepto(String concepto) { this.concepto = concepto; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setMonto(double monto) { this.monto = monto; }

    // Convertir a array para la tabla
    public Object[] toArray() {
        return new Object[]{tipo, fecha, concepto, categoria, monto};
    }

    // Convertir a String para archivo
    public String toFileString() {
        return tipo + "|" + fecha + "|" + concepto + "|" + categoria + "|" + monto;
    }

    // Crear desde String de archivo
    public static Movimiento fromFileString(String line) {
        String[] partes = line.split("\\|");
        if (partes.length == 5) {
            return new Movimiento(
                partes[0],
                LocalDate.parse(partes[1]),
                partes[2],
                partes[3],
                Double.parseDouble(partes[4])
            );
        }
        return null;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Movimiento that = (Movimiento) obj;
        return Double.compare(that.monto, monto) == 0 &&
               tipo.equals(that.tipo) &&
               fecha.equals(that.fecha) &&
               concepto.equals(that.concepto) &&
               categoria.equals(that.categoria);
    }
}