package vista;

import modelo.GestorDatos;
import modelo.Movimiento;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.List;

public class PanelEstadisticas extends JDialog {
    private GestorDatos gestor;
    
    private final Color FONDO = new Color(18, 18, 24);
    private final Color PANEL_UI = new Color(28, 28, 38);
    private final Color PANEL_ELEVADO = new Color(35, 35, 48);
    private final Color CIAN = new Color(96, 165, 250);
    private final Color VERDE = new Color(52, 211, 153);
    private final Color ROJO = new Color(248, 113, 113);
    private final Color DORADO = new Color(251, 191, 36);
    private final Color TEXTO_CLARO = new Color(226, 232, 240);
    private final Color TEXTO_OSCURO = new Color(148, 163, 184);
    private final Color BORDE_INPUT = new Color(51, 65, 85);

    public PanelEstadisticas(Frame parent, GestorDatos gestor) {
        super(parent, "Estadísticas y Gráficos", true);
        this.gestor = gestor;
        
        setSize(950, 720);
        setLocationRelativeTo(parent);
        setUndecorated(true);
        
        JPanel principal = new JPanel(new BorderLayout());
        principal.setBackground(FONDO);
        principal.setBorder(new LineBorder(DORADO, 2));
        
        // Barra superior
        JPanel barraTop = crearBarraSuperior();
        principal.add(barraTop, BorderLayout.NORTH);
        
        // Panel central con pestañas
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setBackground(PANEL_ELEVADO);
        pestanas.setForeground(TEXTO_CLARO);
        pestanas.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        pestanas.addTab("Grafico Mensual", crearPanelGraficoMensual());
        pestanas.addTab("Por Categorias", crearPanelCategorias());
        pestanas.addTab("Comparativa", crearPanelComparativa());
        pestanas.addTab("Recientes", crearPanelRecientes());
        
        principal.add(pestanas, BorderLayout.CENTER);
        add(principal);
    }
    
    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(PANEL_ELEVADO);
        barra.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel titulo = new JLabel("KYNETIC FINANCE - ANALISIS");
        titulo.setForeground(DORADO);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        
        JButton btnCerrar = new JButton("X");
        btnCerrar.setFont(new Font("Arial", Font.BOLD, 18));
        btnCerrar.setForeground(ROJO);
        btnCerrar.setContentAreaFilled(false);
        btnCerrar.setBorderPainted(false);
        btnCerrar.setFocusPainted(false);
        btnCerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCerrar.addActionListener(e -> dispose());
        
        barra.add(titulo, BorderLayout.WEST);
        barra.add(btnCerrar, BorderLayout.EAST);
        return barra;
    }
    
    private JPanel crearPanelGraficoMensual() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Selector de año
        JPanel panelTop = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelTop.setOpaque(false);
        
        JLabel lblAnio = new JLabel("Año:");
        lblAnio.setForeground(TEXTO_CLARO);
        lblAnio.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        JComboBox<Integer> cbAnio = new JComboBox<>();
        Set<String> anios = gestor.getAniosUnicos();
        for (String anio : anios) {
            if (!anio.equals("TODOS")) {
                cbAnio.addItem(Integer.parseInt(anio));
            }
        }
        
        // Si no hay años, añadir el año actual
        if (cbAnio.getItemCount() == 0) {
            cbAnio.addItem(LocalDate.now().getYear());
        }
        
        cbAnio.setBackground(PANEL_UI);
        cbAnio.setForeground(TEXTO_CLARO);
        cbAnio.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        panelTop.add(lblAnio);
        panelTop.add(cbAnio);
        panel.add(panelTop, BorderLayout.NORTH);
        
        // Panel de gráfico
        JPanel contenedorGrafico = new JPanel(new BorderLayout());
        contenedorGrafico.setOpaque(false);
        
        GraficoBarras grafico = new GraficoBarras(gestor, (Integer) cbAnio.getSelectedItem());
        contenedorGrafico.add(grafico, BorderLayout.CENTER);
        
        panel.add(contenedorGrafico, BorderLayout.CENTER);
        
        cbAnio.addActionListener(e -> {
            contenedorGrafico.removeAll();
            GraficoBarras nuevoGrafico = new GraficoBarras(gestor, (Integer) cbAnio.getSelectedItem());
            contenedorGrafico.add(nuevoGrafico, BorderLayout.CENTER);
            contenedorGrafico.revalidate();
            contenedorGrafico.repaint();
        });
        
        return panel;
    }
    
    private JPanel crearPanelCategorias() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Panel superior con filtros
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelFiltros.setOpaque(false);
        
        JLabel lblMes = new JLabel("Mes:");
        lblMes.setForeground(TEXTO_CLARO);
        lblMes.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        JComboBox<String> cbMes = new JComboBox<>();
        cbMes.addItem("TODOS");
        for (int i = 1; i <= 12; i++) {
            cbMes.addItem(String.format("%02d", i));
        }
        cbMes.setSelectedItem(String.format("%02d", LocalDate.now().getMonthValue()));
        cbMes.setBackground(PANEL_UI);
        cbMes.setForeground(TEXTO_CLARO);
        cbMes.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        JLabel lblAnio = new JLabel("Año:");
        lblAnio.setForeground(TEXTO_CLARO);
        lblAnio.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        JComboBox<String> cbAnio = new JComboBox<>();
        Set<String> anios = gestor.getAniosUnicos();
        for (String anio : anios) {
            cbAnio.addItem(anio);
        }
        cbAnio.setSelectedItem(String.valueOf(LocalDate.now().getYear()));
        cbAnio.setBackground(PANEL_UI);
        cbAnio.setForeground(TEXTO_CLARO);
        cbAnio.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        panelFiltros.add(lblMes);
        panelFiltros.add(cbMes);
        panelFiltros.add(Box.createHorizontalStrut(20));
        panelFiltros.add(lblAnio);
        panelFiltros.add(cbAnio);
        
        panel.add(panelFiltros, BorderLayout.NORTH);
        
        // Panel principal dividido
        JPanel contenido = new JPanel(new GridLayout(1, 2, 15, 0));
        contenido.setOpaque(false);
        
        // Contenedor para gráfico y lista
        JPanel contenedorIzq = new JPanel(new BorderLayout());
        contenedorIzq.setOpaque(false);
        JPanel contenedorDer = new JPanel(new BorderLayout());
        contenedorDer.setOpaque(false);
        
        contenido.add(contenedorIzq);
        contenido.add(contenedorDer);
        
        panel.add(contenido, BorderLayout.CENTER);
        
        // Método para actualizar
        Runnable actualizar = () -> {
            String mesSelec = cbMes.getSelectedItem().toString();
            String anioSelec = cbAnio.getSelectedItem().toString();
            
            // Filtrar movimientos
            List<Movimiento> movimientosFiltrados = gestor.getMovimientos().stream()
                .filter(m -> {
                    boolean cumpleMes = mesSelec.equals("TODOS") || 
                                       String.format("%02d", m.getFecha().getMonthValue()).equals(mesSelec);
                    boolean cumpleAnio = anioSelec.equals("TODOS") || 
                                        String.valueOf(m.getFecha().getYear()).equals(anioSelec);
                    return cumpleMes && cumpleAnio && m.getTipo().equals("GASTO");
                })
                .toList();
            
            // Calcular totales por categoría
            Map<String, Double> porCategoria = new HashMap<>();
            for (Movimiento m : movimientosFiltrados) {
                porCategoria.merge(m.getCategoria(), m.getMonto(), Double::sum);
            }
            
            // Gráfico circular
            contenedorIzq.removeAll();
            GraficoCircular graficoCircular = new GraficoCircular(porCategoria);
            contenedorIzq.add(graficoCircular, BorderLayout.CENTER);
            
            // Lista de categorías con colores
            contenedorDer.removeAll();
            JPanel listaCategorias = new JPanel();
            listaCategorias.setLayout(new BoxLayout(listaCategorias, BoxLayout.Y_AXIS));
            listaCategorias.setBackground(PANEL_UI);
            listaCategorias.setBorder(new EmptyBorder(15, 15, 15, 15));
            
            double total = porCategoria.values().stream().mapToDouble(Double::doubleValue).sum();
            
            if (total == 0) {
                JLabel sinDatos = new JLabel("No hay datos para este periodo");
                sinDatos.setForeground(TEXTO_OSCURO);
                sinDatos.setFont(new Font("Segoe UI", Font.ITALIC, 14));
                sinDatos.setAlignmentX(Component.CENTER_ALIGNMENT);
                listaCategorias.add(Box.createVerticalGlue());
                listaCategorias.add(sinDatos);
                listaCategorias.add(Box.createVerticalGlue());
            } else {
                // Colores para cada categoría
                Color[] colores = {
                    CIAN, VERDE, DORADO, ROJO,
                    new Color(167, 139, 250), new Color(251, 146, 60),
                    new Color(34, 211, 238), new Color(236, 72, 153),
                    new Color(132, 204, 22), new Color(168, 85, 247)
                };
                
                int colorIndex = 0;
                
                // Ordenar por monto
                porCategoria.entrySet().stream()
                    .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                    .forEach(entry -> {
                        double porcentaje = (entry.getValue() / total) * 100;
                        Color colorCategoria = colores[colorIndex % colores.length];
                        JPanel itemCategoria = crearItemCategoria(
                            entry.getKey(), 
                            entry.getValue(), 
                            porcentaje,
                            colorCategoria
                        );
                        listaCategorias.add(itemCategoria);
                        listaCategorias.add(Box.createVerticalStrut(8));
                    });
            }
            
            JScrollPane scroll = new JScrollPane(listaCategorias);
            scroll.setBorder(null);
            scroll.getViewport().setBackground(PANEL_UI);
            contenedorDer.add(scroll, BorderLayout.CENTER);
            
            contenido.revalidate();
            contenido.repaint();
        };
        
        // Ejecutar al inicio
        actualizar.run();
        
        // Listeners
        cbMes.addActionListener(e -> actualizar.run());
        cbAnio.addActionListener(e -> actualizar.run());
        
        return panel;
    }
    
    private JPanel crearItemCategoria(String categoria, double monto, double porcentaje, Color colorCategoria) {
        JPanel item = new JPanel(new BorderLayout(10, 5));
        item.setBackground(PANEL_ELEVADO);
        item.setBorder(new CompoundBorder(
            new LineBorder(BORDE_INPUT, 1),
            new EmptyBorder(10, 12, 10, 12)
        ));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        
        // Indicador de color a la izquierda
        JPanel indicadorColor = new JPanel();
        indicadorColor.setBackground(colorCategoria);
        indicadorColor.setPreferredSize(new Dimension(5, 40));
        
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setOpaque(false);
        
        JLabel lblCategoria = new JLabel(categoria);
        lblCategoria.setForeground(TEXTO_CLARO);
        lblCategoria.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        JLabel lblMonto = new JLabel(String.format("%.2f€ (%.1f%%)", monto, porcentaje));
        lblMonto.setForeground(colorCategoria);
        lblMonto.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        infoPanel.add(lblCategoria, BorderLayout.WEST);
        infoPanel.add(lblMonto, BorderLayout.EAST);
        
        item.add(indicadorColor, BorderLayout.WEST);
        item.add(infoPanel, BorderLayout.CENTER);
        
        return item;
    }
    
    private JPanel crearPanelComparativa() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Panel de selección de meses
        JPanel panelSeleccion = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelSeleccion.setOpaque(false);
        
        JLabel lblMes1 = new JLabel("Mes 1:");
        lblMes1.setForeground(TEXTO_CLARO);
        lblMes1.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        JComboBox<String> cbMes1 = new JComboBox<>();
        String[] meses = {"Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", 
                         "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};
        for (String mes : meses) cbMes1.addItem(mes);
        cbMes1.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        cbMes1.setBackground(PANEL_UI);
        cbMes1.setForeground(TEXTO_CLARO);
        
        JComboBox<Integer> cbAnio1 = new JComboBox<>();
        for (String anio : gestor.getAniosUnicos()) {
            if (!anio.equals("TODOS")) {
                cbAnio1.addItem(Integer.parseInt(anio));
            }
        }
        cbAnio1.setSelectedItem(LocalDate.now().getYear());
        cbAnio1.setBackground(PANEL_UI);
        cbAnio1.setForeground(TEXTO_CLARO);
        
        JLabel lblVs = new JLabel("  VS  ");
        lblVs.setForeground(DORADO);
        lblVs.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JLabel lblMes2 = new JLabel("Mes 2:");
        lblMes2.setForeground(TEXTO_CLARO);
        lblMes2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        JComboBox<String> cbMes2 = new JComboBox<>();
        for (String mes : meses) cbMes2.addItem(mes);
        int mesAnterior = LocalDate.now().minusMonths(1).getMonthValue() - 1;
        cbMes2.setSelectedIndex(mesAnterior);
        cbMes2.setBackground(PANEL_UI);
        cbMes2.setForeground(TEXTO_CLARO);
        
        JComboBox<Integer> cbAnio2 = new JComboBox<>();
        for (String anio : gestor.getAniosUnicos()) {
            if (!anio.equals("TODOS")) {
                cbAnio2.addItem(Integer.parseInt(anio));
            }
        }
        cbAnio2.setSelectedItem(LocalDate.now().minusMonths(1).getYear());
        cbAnio2.setBackground(PANEL_UI);
        cbAnio2.setForeground(TEXTO_CLARO);
        
        JButton btnComparar = new JButton("Comparar");
        btnComparar.setBackground(CIAN);
        btnComparar.setForeground(FONDO);
        btnComparar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnComparar.setFocusPainted(false);
        btnComparar.setBorderPainted(false);
        btnComparar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        panelSeleccion.add(lblMes1);
        panelSeleccion.add(cbMes1);
        panelSeleccion.add(cbAnio1);
        panelSeleccion.add(lblVs);
        panelSeleccion.add(lblMes2);
        panelSeleccion.add(cbMes2);
        panelSeleccion.add(cbAnio2);
        panelSeleccion.add(btnComparar);
        
        panel.add(panelSeleccion, BorderLayout.NORTH);
        
        // Panel de resultados
        JPanel panelResultados = new JPanel(new GridLayout(2, 2, 15, 15));
        panelResultados.setOpaque(false);
        panel.add(panelResultados, BorderLayout.CENTER);
        
        btnComparar.addActionListener(e -> {
            int mes1 = cbMes1.getSelectedIndex() + 1;
            int anio1 = (Integer) cbAnio1.getSelectedItem();
            int mes2 = cbMes2.getSelectedIndex() + 1;
            int anio2 = (Integer) cbAnio2.getSelectedItem();
            
            YearMonth ym1 = YearMonth.of(anio1, mes1);
            YearMonth ym2 = YearMonth.of(anio2, mes2);
            
            List<Movimiento> movs1 = gestor.getMovimientos().stream()
                .filter(m -> YearMonth.from(m.getFecha()).equals(ym1))
                .toList();
            
            List<Movimiento> movs2 = gestor.getMovimientos().stream()
                .filter(m -> YearMonth.from(m.getFecha()).equals(ym2))
                .toList();
            
            double ing1 = gestor.calcularTotalIngresos(movs1);
            double gas1 = gestor.calcularTotalGastos(movs1);
            double bal1 = ing1 - gas1;
            
            double ing2 = gestor.calcularTotalIngresos(movs2);
            double gas2 = gestor.calcularTotalGastos(movs2);
            double bal2 = ing2 - gas2;
            
            panelResultados.removeAll();
            panelResultados.add(crearCardComparativa("INGRESOS", ing1, ing2, VERDE));
            panelResultados.add(crearCardComparativa("GASTOS", gas1, gas2, ROJO));
            panelResultados.add(crearCardComparativa("BALANCE", bal1, bal2, DORADO));
            panelResultados.add(crearCardMovimientos("MOVIMIENTOS", movs1.size(), movs2.size()));
            
            panelResultados.revalidate();
            panelResultados.repaint();
        });
        
        // Ejecutar comparación inicial
        btnComparar.doClick();
        
        return panel;
    }
    
    private JPanel crearCardComparativa(String titulo, double valor1, double valor2, Color color) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(PANEL_UI);
        card.setBorder(new CompoundBorder(
            new LineBorder(BORDE_INPUT, 1),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setForeground(TEXTO_CLARO);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        JPanel contenido = new JPanel(new GridLayout(2, 2, 10, 10));
        contenido.setOpaque(false);
        
        JLabel lbl1 = new JLabel("Mes 1:");
        lbl1.setForeground(TEXTO_OSCURO);
        lbl1.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JLabel val1 = new JLabel(String.format("%.2f€", valor1));
        val1.setForeground(color);
        val1.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JLabel lbl2 = new JLabel("Mes 2:");
        lbl2.setForeground(TEXTO_OSCURO);
        lbl2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JLabel val2 = new JLabel(String.format("%.2f€", valor2));
        val2.setForeground(color);
        val2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        contenido.add(lbl1);
        contenido.add(val1);
        contenido.add(lbl2);
        contenido.add(val2);
        
        double diferencia = valor1 - valor2;
        double porcentaje = valor2 != 0 ? (diferencia / valor2) * 100 : 0;
        String simbolo = diferencia >= 0 ? "▲" : "▼";
        Color colorDif = diferencia >= 0 ? VERDE : ROJO;
        
        JLabel lblDiferencia = new JLabel(String.format("%s %.2f€ (%.1f%%)", simbolo, Math.abs(diferencia), Math.abs(porcentaje)));
        lblDiferencia.setForeground(colorDif);
        lblDiferencia.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblDiferencia.setHorizontalAlignment(SwingConstants.CENTER);
        
        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(contenido, BorderLayout.CENTER);
        card.add(lblDiferencia, BorderLayout.SOUTH);
        
        return card;
    }
    
    private JPanel crearCardMovimientos(String titulo, int cant1, int cant2) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(PANEL_UI);
        card.setBorder(new CompoundBorder(
            new LineBorder(BORDE_INPUT, 1),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setForeground(TEXTO_CLARO);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        JPanel contenido = new JPanel(new GridLayout(2, 2, 10, 10));
        contenido.setOpaque(false);
        
        JLabel lbl1 = new JLabel("Mes 1:");
        lbl1.setForeground(TEXTO_OSCURO);
        lbl1.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JLabel val1 = new JLabel(String.valueOf(cant1));
        val1.setForeground(CIAN);
        val1.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JLabel lbl2 = new JLabel("Mes 2:");
        lbl2.setForeground(TEXTO_OSCURO);
        lbl2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JLabel val2 = new JLabel(String.valueOf(cant2));
        val2.setForeground(CIAN);
        val2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        contenido.add(lbl1);
        contenido.add(val1);
        contenido.add(lbl2);
        contenido.add(val2);
        
        int diferencia = cant1 - cant2;
        String simbolo = diferencia >= 0 ? "▲" : "▼";
        Color colorDif = diferencia >= 0 ? VERDE : ROJO;
        
        JLabel lblDiferencia = new JLabel(String.format("%s %d movimientos", simbolo, Math.abs(diferencia)));
        lblDiferencia.setForeground(colorDif);
        lblDiferencia.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblDiferencia.setHorizontalAlignment(SwingConstants.CENTER);
        
        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(contenido, BorderLayout.CENTER);
        card.add(lblDiferencia, BorderLayout.SOUTH);
        
        return card;
    }
    
    private JPanel crearPanelRecientes() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titulo = new JLabel("Ultimos 10 Movimientos", SwingConstants.CENTER);
        titulo.setForeground(TEXTO_CLARO);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(titulo, BorderLayout.NORTH);
        
        JPanel listaMovimientos = new JPanel();
        listaMovimientos.setLayout(new BoxLayout(listaMovimientos, BoxLayout.Y_AXIS));
        listaMovimientos.setBackground(FONDO);
        
        List<Movimiento> recientes = gestor.getUltimosMovimientos(10);
        
        if (recientes.isEmpty()) {
            JLabel sinDatos = new JLabel("No hay movimientos registrados");
            sinDatos.setForeground(TEXTO_OSCURO);
            sinDatos.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            sinDatos.setAlignmentX(Component.CENTER_ALIGNMENT);
            listaMovimientos.add(Box.createVerticalGlue());
            listaMovimientos.add(sinDatos);
            listaMovimientos.add(Box.createVerticalGlue());
        } else {
            for (Movimiento m : recientes) {
                JPanel itemMov = crearItemMovimiento(m);
                listaMovimientos.add(itemMov);
                listaMovimientos.add(Box.createVerticalStrut(10));
            }
        }
        
        JScrollPane scroll = new JScrollPane(listaMovimientos);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(FONDO);
        panel.add(scroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearItemMovimiento(Movimiento m) {
        JPanel item = new JPanel(new BorderLayout(15, 10));
        item.setBackground(PANEL_UI);
        item.setBorder(new CompoundBorder(
            new LineBorder(BORDE_INPUT, 1),
            new EmptyBorder(12, 15, 12, 15)
        ));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        
        // Indicador de tipo
        JPanel indicador = new JPanel();
        indicador.setPreferredSize(new Dimension(5, 50));
        indicador.setBackground(m.getTipo().equals("INGRESO") ? VERDE : ROJO);
        
        // Info del movimiento
        JPanel info = new JPanel(new GridLayout(2, 1, 0, 5));
        info.setOpaque(false);
        
        JLabel lblConcepto = new JLabel(m.getConcepto());
        lblConcepto.setForeground(TEXTO_CLARO);
        lblConcepto.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        JLabel lblDetalle = new JLabel(m.getCategoria() + " - " + m.getFecha());
        lblDetalle.setForeground(TEXTO_OSCURO);
        lblDetalle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        
        info.add(lblConcepto);
        info.add(lblDetalle);
        
        // Monto
        String signo = m.getTipo().equals("INGRESO") ? "+" : "-";
        JLabel lblMonto = new JLabel(String.format("%s%.2f€", signo, m.getMonto()));
        lblMonto.setForeground(m.getTipo().equals("INGRESO") ? VERDE : ROJO);
        lblMonto.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        item.add(indicador, BorderLayout.WEST);
        item.add(info, BorderLayout.CENTER);
        item.add(lblMonto, BorderLayout.EAST);
        
        return item;
    }
}

// Clase para el gráfico de barras
class GraficoBarras extends JPanel {
    private GestorDatos gestor;
    private int anio;
    
    private final Color VERDE = new Color(52, 211, 153);
    private final Color ROJO = new Color(248, 113, 113);
    private final Color TEXTO_CLARO = new Color(226, 232, 240);
    private final Color TEXTO_OSCURO = new Color(148, 163, 184);
    private final Color PANEL_ELEVADO = new Color(35, 35, 48);
    private final Color FONDO = new Color(18, 18, 24);
    
    public GraficoBarras(GestorDatos gestor, int anio) {
        this.gestor = gestor;
        this.anio = anio;
        setBackground(FONDO);
        setPreferredSize(new Dimension(800, 450));
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        Map<String, double[]> datos = gestor.getDatosMensuales(anio);
        double[] ingresos = datos.get("INGRESOS");
        double[] gastos = datos.get("GASTOS");
        
        // Encontrar el máximo para escalar
        double max = 0;
        for (int i = 0; i < 12; i++) {
            max = Math.max(max, Math.max(ingresos[i], gastos[i]));
        }
        if (max == 0) max = 1000;
        
        int width = getWidth();
        int height = getHeight();
        int padding = 60;
        int graphHeight = height - 2 * padding;
        int graphWidth = width - 2 * padding;
        int barWidth = (graphWidth / 24) - 2;
        
        String[] meses = {"ENE", "FEB", "MAR", "ABR", "MAY", "JUN", "JUL", "AGO", "SEP", "OCT", "NOV", "DIC"};
        
        // Dibujar ejes
        g2d.setColor(TEXTO_OSCURO);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(padding, height - padding, width - padding, height - padding); // Eje X
        g2d.drawLine(padding, padding, padding, height - padding); // Eje Y
        
        // Dibujar líneas de referencia
        g2d.setStroke(new BasicStroke(1));
        g2d.setColor(new Color(51, 65, 85));
        for (int i = 1; i <= 4; i++) {
            int y = height - padding - (i * graphHeight / 4);
            g2d.drawLine(padding, y, width - padding, y);
            g2d.setColor(TEXTO_OSCURO);
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2d.drawString(String.format("%.0f€", (max * i / 4)), 5, y + 4);
            g2d.setColor(new Color(51, 65, 85));
        }
        
        // Dibujar barras y etiquetas
        for (int i = 0; i < 12; i++) {
            int x = padding + (i * 2 * barWidth) + (i * 10) + 5;
            
            // Barra de ingresos
            int alturaIngreso = (int) ((ingresos[i] / max) * graphHeight);
            g2d.setColor(VERDE);
            g2d.fillRect(x, height - padding - alturaIngreso, barWidth, alturaIngreso);
            
            // Barra de gastos
            int alturaGasto = (int) ((gastos[i] / max) * graphHeight);
            g2d.setColor(ROJO);
            g2d.fillRect(x + barWidth + 4, height - padding - alturaGasto, barWidth, alturaGasto);
            
            // Etiqueta del mes
            g2d.setColor(TEXTO_CLARO);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));
            int xLabel = x + barWidth / 2;
            g2d.drawString(meses[i], xLabel - 8, height - padding + 20);
        }
        
        // Leyenda
        g2d.setColor(VERDE);
        g2d.fillRect(width - 150, 20, 20, 15);
        g2d.setColor(TEXTO_CLARO);
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2d.drawString("Ingresos", width - 125, 32);
        
        g2d.setColor(ROJO);
        g2d.fillRect(width - 150, 40, 20, 15);
        g2d.setColor(TEXTO_CLARO);
        g2d.drawString("Gastos", width - 125, 52);
    }
}

// Clase para el gráfico circular
class GraficoCircular extends JPanel {
    private Map<String, Double> datos;
    
    private final Color[] COLORES = {
        new Color(96, 165, 250),   // Azul
        new Color(52, 211, 153),   // Verde
        new Color(251, 191, 36),   // Dorado
        new Color(248, 113, 113),  // Rojo
        new Color(167, 139, 250),  // Púrpura
        new Color(251, 146, 60),   // Naranja
        new Color(34, 211, 238),   // Cyan
        new Color(236, 72, 153),   // Rosa
        new Color(132, 204, 22),   // Lima
        new Color(168, 85, 247)    // Violeta
    };
    
    private final Color FONDO = new Color(18, 18, 24);
    private final Color TEXTO_CLARO = new Color(226, 232, 240);
    
    public GraficoCircular(Map<String, Double> datos) {
        this.datos = datos;
        setBackground(FONDO);
        setPreferredSize(new Dimension(400, 450));
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        if (datos.isEmpty()) {
            g2d.setColor(TEXTO_CLARO);
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            String msg = "No hay datos para mostrar";
            int msgWidth = g2d.getFontMetrics().stringWidth(msg);
            g2d.drawString(msg, (getWidth() - msgWidth) / 2, getHeight() / 2);
            return;
        }
        
        double total = datos.values().stream().mapToDouble(Double::doubleValue).sum();
        
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2 - 20;
        int radius = Math.min(getWidth(), getHeight()) / 3;
        
        int startAngle = 0;
        int colorIndex = 0;
        
        for (Map.Entry<String, Double> entry : datos.entrySet()) {
            double porcentaje = (entry.getValue() / total) * 360;
            
            g2d.setColor(COLORES[colorIndex % COLORES.length]);
            g2d.fillArc(centerX - radius, centerY - radius, radius * 2, radius * 2, 
                        startAngle, (int) porcentaje);
            
            startAngle += (int) porcentaje;
            colorIndex++;
        }
        
        // Círculo blanco en el centro para efecto donut
        g2d.setColor(FONDO);
        int innerRadius = radius / 2;
        g2d.fillOval(centerX - innerRadius, centerY - innerRadius, innerRadius * 2, innerRadius * 2);
    }
}