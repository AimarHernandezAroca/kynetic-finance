package vista;

// IMPORTS PARA PDF
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import javax.swing.Timer;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.List;
import modelo.Movimiento;
import modelo.GestorDatos;

public class VentanaPrincipal extends JFrame {

    private GestorDatos gestorDatos;
    private JTextField tfConcepto, tfImporte, tfBuscador;
    private LocalDate fechaSeleccionada = LocalDate.now();
    private JButton btnFechaSelector;

    private JComboBox<String> cbCategoria, cbTipo, cbFiltroMes, cbFiltroAño;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblMensaje, lblBalance, lblIngresos, lblGastos;

    private String usuarioActual = "";
    private Timer timerInactividad;
    private long ultimaActividad;

    // ══════════════════════════════════════════════════════════════
    // PALETA DE COLORES - ELEGANTE Y SOFISTICADA (DARK MODE PREMIUM)
    // ══════════════════════════════════════════════════════════════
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
    private final Color HOVER = new Color(45, 45, 60);

    private NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("es", "ES"));
    private Point initialClick;

    public VentanaPrincipal() {
        // 1. LOGIN
        VentanaLogin login = new VentanaLogin();
        login.setVisible(true);
        if (!login.isAccesoConcedido()) System.exit(0);

        this.usuarioActual = login.getUsuarioLogueado();

        // 2. INICIALIZAR GESTOR DE DATOS
        this.gestorDatos = new GestorDatos(usuarioActual);

        // 3. CONFIGURACIÓN DE VENTANA (MAXIMIZADA CON BARRA)
        setTitle("KYNETIC FINANCE // USUARIO: " + usuarioActual.toUpperCase());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        getContentPane().setBackground(FONDO);
        setLayout(new BorderLayout(20, 20));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(25, 25, 25, 25));

        initUI();
        configurarAtajos();
        actualizarComboAnios();

        cbFiltroMes.setSelectedItem(String.format("%02d", LocalDate.now().getMonthValue()));
        cbFiltroAño.setSelectedItem(String.valueOf(LocalDate.now().getYear()));

        aplicarFiltros();
        
        // 4. INICIAR TIMER DE INACTIVIDAD
        iniciarTimerInactividad();
    }

    // --- TIMER DE INACTIVIDAD ---
    private void iniciarTimerInactividad() {
        ultimaActividad = System.currentTimeMillis();
        final int TIMEOUT = 10 * 60 * 1000; // 10 minutos
        
        timerInactividad = new Timer(30000, e -> {
            long tiempoInactivo = System.currentTimeMillis() - ultimaActividad;
            if (tiempoInactivo > TIMEOUT) {
                timerInactividad.stop();
                JOptionPane.showMessageDialog(this, 
                    "Sesión cerrada por inactividad", 
                    "Timeout", 
                    JOptionPane.WARNING_MESSAGE);
                dispose();
                new VentanaLogin().setVisible(true);
            }
        });
        timerInactividad.start();
        
        // Listener global para detectar actividad
        Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            ultimaActividad = System.currentTimeMillis();
        }, AWTEvent.MOUSE_MOTION_EVENT_MASK | AWTEvent.KEY_EVENT_MASK);
    }

    // --- ATAJOS DE TECLADO ---
    private void configurarAtajos() {
        InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getRootPane().getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "reg");
        am.put("reg", new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { registrar(); } });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_P, InputEvent.CTRL_DOWN_MASK), "pdf");
        am.put("pdf", new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { exportarPDF(); } });
    }

    // --- EXPORTACIÓN PDF ---
    private void exportarPDF() {
        UIManager.put("FileChooser.background", FONDO);
        UIManager.put("Panel.background", FONDO);
        UIManager.put("List.background", PANEL_UI);
        UIManager.put("List.foreground", TEXTO_CLARO);
        UIManager.put("Label.foreground", TEXTO_CLARO);
        UIManager.put("TextField.background", PANEL_UI);
        UIManager.put("TextField.foreground", TEXTO_CLARO);
        UIManager.put("Button.background", PANEL_UI);
        UIManager.put("Button.foreground", CIAN);

        JFileChooser fc = new JFileChooser();
        SwingUtilities.updateComponentTreeUI(fc);
        fc.setDialogTitle("Generar Informe ");
        
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            Document doc = new Document(PageSize.A4, 30, 30, 40, 30);
            try {
                String path = fc.getSelectedFile().getPath();
                if (!path.toLowerCase().endsWith(".pdf")) path += ".pdf";

                PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(path));
                doc.open();

                writer.getDirectContentUnder().setColorFill(FONDO);
                writer.getDirectContentUnder().rectangle(0, 0, PageSize.A4.getWidth(), PageSize.A4.getHeight());
                writer.getDirectContentUnder().fill();

                com.lowagie.text.Font fTit = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, CIAN);
                Paragraph pTit = new Paragraph("KYNETIC FINANCE - INFORME", fTit);
                pTit.setAlignment(Element.ALIGN_CENTER);
                pTit.setSpacingAfter(5);
                doc.add(pTit);
                
                // Marca de agua con nombre
                com.lowagie.text.Font fMarca = FontFactory.getFont(FontFactory.HELVETICA, 10, TEXTO_OSCURO);
                Paragraph pMarca = new Paragraph("Generado por Kynetic Finance", fMarca);
                pMarca.setAlignment(Element.ALIGN_CENTER);
                pMarca.setSpacingAfter(10);
                doc.add(pMarca);
                
                Paragraph linea = new Paragraph("__________________________________________________________", 
                        FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, DORADO));
                linea.setAlignment(Element.ALIGN_CENTER);
                linea.setSpacingAfter(20);
                doc.add(linea);

                PdfPTable pdfTable = new PdfPTable(5);
                pdfTable.setWidthPercentage(100);
                pdfTable.setWidths(new float[]{2f, 2f, 4f, 3f, 2f});

                String[] h = {"TIPO", "FECHA", "CONCEPTO", "CATEGORÍA", "MONTO"};
                for (String s : h) {
                    PdfPCell cellH = new PdfPCell(new Phrase(s, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, TEXTO_CLARO)));
                    cellH.setBackgroundColor(PANEL_ELEVADO);
                    cellH.setBorderColor(BORDE_INPUT);
                    cellH.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cellH.setPadding(10);
                    pdfTable.addCell(cellH);
                }

                for (int i = 0; i < table.getRowCount(); i++) {
                    for (int j = 0; j < 5; j++) {
                        String valor = table.getValueAt(i, j).toString();
                        
                        Color colorTexto = TEXTO_CLARO;
                        if (j == 0 || j == 4) {
                            colorTexto = table.getValueAt(i, 0).equals("INGRESO") ? VERDE : ROJO;
                        }

                        PdfPCell cellD = new PdfPCell(new Phrase(valor, FontFactory.getFont(FontFactory.HELVETICA, 9, colorTexto)));
                        cellD.setBackgroundColor(PANEL_UI);
                        cellD.setBorderColor(BORDE_INPUT);
                        cellD.setPadding(8);
                        pdfTable.addCell(cellD);
                    }
                }
                doc.add(pdfTable);

                doc.add(new Paragraph("\n"));
                
                Paragraph pRes = new Paragraph();
                pRes.add(new Phrase("TOTAL INGRESOS: " + lblIngresos.getText() + "   ", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, VERDE)));
                pRes.add(new Phrase("TOTAL GASTOS: " + lblGastos.getText() + "   ", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, ROJO)));
                pRes.add(new Phrase("BALANCE: " + lblBalance.getText(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, DORADO)));
                
                pRes.setAlignment(Element.ALIGN_RIGHT);
                doc.add(pRes);

                Paragraph footer = new Paragraph("\n\nKynetic Finance © " + LocalDate.now().getYear() , 
                        FontFactory.getFont(FontFactory.HELVETICA, 8, TEXTO_OSCURO));
                footer.setAlignment(Element.ALIGN_CENTER);
                doc.add(footer);

                doc.close();
                notificar("PDF GENERADO", VERDE);
            } catch (Exception e) { 
                notificar("ERROR EN DISEÑO PDF", ROJO); 
                e.printStackTrace();
            }
        }
    }

    private void mostrarCalendario() {
        JDialog d = new JDialog(this, "Seleccionar Fecha", true);
        d.setUndecorated(true);
        d.getContentPane().setBackground(PANEL_UI);
        d.getRootPane().setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(CIAN, 2),
            new EmptyBorder(5, 5, 5, 5)
        ));
        d.setLayout(new BorderLayout());

        JPanel pHeader = new JPanel(new BorderLayout());
        pHeader.setBackground(PANEL_ELEVADO);
        pHeader.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel lblMes = new JLabel("", SwingConstants.CENTER);
        lblMes.setForeground(TEXTO_CLARO);
        lblMes.setFont(new Font("Segoe UI", Font.BOLD, 15));

        final LocalDate[] tempFecha = {fechaSeleccionada};

        Runnable actualizarCalendario = () -> {
            lblMes.setText(tempFecha[0].getMonth().toString() + " " + tempFecha[0].getYear());
            JPanel pDias = new JPanel(new GridLayout(0, 7, 4, 4));
            pDias.setBackground(PANEL_UI);
            pDias.setBorder(new EmptyBorder(10, 10, 10, 10));

            String[] diasSemana = {"L", "M", "X", "J", "V", "S", "D"};
            for (String s : diasSemana) {
                JLabel l = new JLabel(s, SwingConstants.CENTER);
                l.setForeground(DORADO);
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                pDias.add(l);
            }

            YearMonth ym = YearMonth.from(tempFecha[0]);
            LocalDate primero = ym.atDay(1);
            int offset = primero.getDayOfWeek().getValue() - 1;

            for (int i = 0; i < offset; i++) pDias.add(new JLabel(""));

            LocalDate hoy = LocalDate.now();
            for (int dia = 1; dia <= ym.lengthOfMonth(); dia++) {
                LocalDate fechaBoton = ym.atDay(dia);
                JButton bDia = new JButton(String.valueOf(dia));
                bDia.setFocusPainted(false);
                bDia.setBackground(PANEL_ELEVADO);
                bDia.setBorder(new LineBorder(BORDE_INPUT, 1, true));
                bDia.setFont(new Font("Segoe UI", Font.BOLD, 12));

                if (fechaBoton.isAfter(hoy)) {
                    bDia.setEnabled(false);
                    bDia.setForeground(TEXTO_OSCURO);
                } else {
                    bDia.setForeground(TEXTO_CLARO);
                    if (fechaBoton.equals(hoy)) {
                        bDia.setBackground(CIAN);
                        bDia.setForeground(FONDO);
                        bDia.setBorder(new LineBorder(CIAN, 2, true));
                    }
                    bDia.addMouseListener(new MouseAdapter() {
                        public void mouseEntered(MouseEvent e) {
                            if (!fechaBoton.equals(hoy)) {
                                bDia.setBackground(HOVER);
                            }
                        }
                        public void mouseExited(MouseEvent e) {
                            if (!fechaBoton.equals(hoy)) {
                                bDia.setBackground(PANEL_ELEVADO);
                            }
                        }
                    });
                    bDia.addActionListener(e -> {
                        fechaSeleccionada = fechaBoton;
                        btnFechaSelector.setText(fechaSeleccionada.toString());
                        d.dispose();
                    });
                }
                pDias.add(bDia);
            }

            if (d.getContentPane().getComponentCount() > 1) {
                d.getContentPane().remove(((BorderLayout) d.getContentPane().getLayout()).getLayoutComponent(BorderLayout.CENTER));
            }
            d.add(pDias, BorderLayout.CENTER);
            d.revalidate();
            d.repaint();
        };

        JButton btnAnt = crearBotonIcono("<", PANEL_ELEVADO, TEXTO_CLARO, 14);
        btnAnt.addActionListener(e -> { tempFecha[0] = tempFecha[0].minusMonths(1); actualizarCalendario.run(); });

        JButton btnSig = crearBotonIcono(">", PANEL_ELEVADO, TEXTO_CLARO, 14);
        btnSig.addActionListener(e -> { tempFecha[0] = tempFecha[0].plusMonths(1); actualizarCalendario.run(); });

        pHeader.add(btnAnt, BorderLayout.WEST);
        pHeader.add(lblMes, BorderLayout.CENTER);
        pHeader.add(btnSig, BorderLayout.EAST);
        d.add(pHeader, BorderLayout.NORTH);
        actualizarCalendario.run();

        d.setSize(350, 350);
        d.setLocationRelativeTo(btnFechaSelector);
        d.setVisible(true);
    }

    private void initUI() {
        JPanel header = new JPanel(new GridLayout(1, 3, 20, 0));
        header.setOpaque(false);
        lblIngresos = crearCard("INGRESOS", VERDE);
        lblGastos = crearCard("GASTOS", ROJO);
        lblBalance = crearCard("BALANCE", DORADO);
        header.add(lblIngresos.getParent()); header.add(lblGastos.getParent()); header.add(lblBalance.getParent());
        add(header, BorderLayout.NORTH);

        JPanel pLat = new JPanel(new BorderLayout(0, 20));
        pLat.setOpaque(false); pLat.setPreferredSize(new Dimension(370, 0));
        JPanel pForm = new JPanel(new GridBagLayout());
        pForm.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = 1; gbc.weightx = 1;

        cbTipo = crearCombo(new String[]{"GASTO", "INGRESO"});
        btnFechaSelector = crearBoton(fechaSeleccionada.toString(), PANEL_UI, TEXTO_CLARO, 13);
        btnFechaSelector.setBorder(new CompoundBorder(new LineBorder(BORDE_INPUT), new EmptyBorder(12, 14, 12, 14)));
        btnFechaSelector.setHorizontalAlignment(SwingConstants.LEFT);
        btnFechaSelector.addActionListener(e -> mostrarCalendario());
        tfConcepto = crearCampo("Descripción...", true);
        cbCategoria = crearCombo(new String[]{"ALIMENTACIÓN", "VIVIENDA", "TRANSPORTE", "SALUD", "EDUCACIÓN", "OCIO", "COMPRAS", "SUSCRIPCIONES", "IMPUESTOS", "OTROS"});
        tfImporte = crearCampo("0.00", true);

        int r = 0;
        agregarFila(pForm, "OPERACIÓN", cbTipo, gbc, r++);
        agregarFila(pForm, "FECHA", btnFechaSelector, gbc, r++);
        agregarFila(pForm, "CONCEPTO", tfConcepto, gbc, r++);
        agregarFila(pForm, "CATEGORÍA", cbCategoria, gbc, r++);
        agregarFila(pForm, "IMPORTE (€)", tfImporte, gbc, r++);

        tfImporte.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!(Character.isDigit(c) || c == KeyEvent.VK_BACK_SPACE || c == KeyEvent.VK_DELETE || c == '.')) {
                    e.consume();
                }
                if (c == '.' && tfImporte.getText().contains(".")) {
                    e.consume();
                }
            }
            
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    registrar();
                }
            }
        });

        JPanel pBtn = new JPanel(new GridLayout(7, 1, 10, 10));
        pBtn.setOpaque(false);
        
        JButton bReg = crearBoton("REGISTRAR (CTRL+S)", CIAN, FONDO, 14);
        bReg.addActionListener(e -> registrar());
        pBtn.add(bReg);

        JPanel pMid = new JPanel(new GridLayout(1, 2, 10, 0));
        pMid.setOpaque(false);
        JButton bE = crearBoton("EDITAR", PANEL_ELEVADO, TEXTO_CLARO, 12);
        bE.addActionListener(e -> editar());
        JButton bD = crearBoton("ELIMINAR", ROJO, FONDO, 12);
        bD.addActionListener(e -> eliminar());
        pMid.add(bE); pMid.add(bD); pBtn.add(pMid);

        JButton bLimpiar = crearBoton("LIMPIAR CAMPOS", DORADO, FONDO, 12);
        bLimpiar.addActionListener(e -> limpiarInputs());
        pBtn.add(bLimpiar);
        
        JButton bEstadisticas = crearBoton("ESTADÍSTICAS", DORADO, FONDO, 12);
        bEstadisticas.addActionListener(e -> {
            new PanelEstadisticas(this, gestorDatos).setVisible(true);
        });
        pBtn.add(bEstadisticas);

        JButton bPdf = crearBoton("INFORME PDF (CTRL+P)", new Color(139, 92, 246), TEXTO_CLARO, 12);
        bPdf.addActionListener(e -> exportarPDF());
        pBtn.add(bPdf);

        JButton bCsv = crearBoton("EXPORTAR A EXCEL", VERDE, FONDO, 12);
        bCsv.addActionListener(e -> exportarCSV());
        pBtn.add(bCsv);

        JButton bLog = crearBoton("CERRAR SESIÓN", PANEL_ELEVADO, TEXTO_OSCURO, 11);
        bLog.addActionListener(e -> {
            int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Estás seguro que quieres cerrar sesión?",
                "Confirmar Cierre de Sesión",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            
            if (respuesta == JOptionPane.YES_OPTION) {
                if (timerInactividad != null) {
                    timerInactividad.stop();
                }
                dispose();
                new VentanaLogin().setVisible(true);
            }
        });
        pBtn.add(bLog);

        pLat.add(pForm, BorderLayout.NORTH); pLat.add(pBtn, BorderLayout.CENTER);
        add(pLat, BorderLayout.WEST);

        JPanel pCen = new JPanel(new BorderLayout(0, 15));
        pCen.setOpaque(false);
        JPanel pTop = new JPanel(new GridBagLayout());
        pTop.setOpaque(false);
        tfBuscador = crearCampo("Buscar...", true);
        tfBuscador.addKeyListener(new KeyAdapter() { public void keyReleased(KeyEvent e) { aplicarFiltros(); } });

        cbFiltroMes = crearCombo(new String[]{"MESES (TODOS)", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"});
        cbFiltroAño = crearCombo(new String[]{"TODOS"});
        cbFiltroMes.addActionListener(e -> aplicarFiltros());
        cbFiltroAño.addActionListener(e -> aplicarFiltros());

        GridBagConstraints gf = new GridBagConstraints();
        gf.fill = 1; gf.insets = new Insets(0, 5, 0, 5);
        gf.gridx = 0; gf.weightx = 0.6; pTop.add(tfBuscador, gf);
        gf.gridx = 1; gf.weightx = 0.2; pTop.add(cbFiltroMes, gf);
        gf.gridx = 2; gf.weightx = 0.2; pTop.add(cbFiltroAño, gf);

        pCen.add(pTop, BorderLayout.NORTH);
        pCen.add(crearTablaPanel(), BorderLayout.CENTER);
        add(pCen, BorderLayout.CENTER);

        // Saludo personalizado según hora del día
        lblMensaje = new JLabel(obtenerSaludoPersonalizado());
        lblMensaje.setForeground(TEXTO_CLARO);
        lblMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        add(lblMensaje, BorderLayout.SOUTH);
    }
    
    private String obtenerSaludoPersonalizado() {
        int hora = java.time.LocalTime.now().getHour();
        String saludo;
        
        if (hora >= 6 && hora < 12) {
            saludo = "Buenos días";
        } else if (hora >= 12 && hora < 20) {
            saludo = "Buenas tardes";
        } else {
            saludo = "Buenas noches";
        }
        
        return String.format("%s, %s // KYNETIC FINANCE v2.0 // SISTEMA SEGURO", 
            saludo, usuarioActual.toUpperCase());
    }

    private void registrar() {
        String textoImporte = tfImporte.getText().trim();
        
        try {
            double monto = Double.parseDouble(textoImporte.replace(",", "."));

            if (monto <= 0) {
                mostrarFeedback("¡EL MONTO DEBE SER MAYOR A 0!", ROJO);
                return;
            }

            if (tfConcepto.getText().isEmpty() || tfConcepto.getText().equals("Descripción...")) {
                mostrarFeedback("¡ESCRIBE UNA DESCRIPCIÓN!", ROJO);
                return;
            }
            
            // VALIDACIÓN: No permitir fechas futuras
            if (fechaSeleccionada.isAfter(LocalDate.now())) {
                mostrarFeedback("¡NO PUEDES REGISTRAR MOVIMIENTOS EN EL FUTURO!", ROJO);
                return;
            }

            // Crear movimiento y agregarlo
            Movimiento nuevoMovimiento = new Movimiento(
                (String) cbTipo.getSelectedItem(),
                fechaSeleccionada,
                tfConcepto.getText().toUpperCase(),
                (String) cbCategoria.getSelectedItem(),
                monto
            );
            
            gestorDatos.agregarMovimiento(nuevoMovimiento);
            actualizarComboAnios();
            aplicarFiltros();
            
            // Mensaje mejorado con animación
            String tipo = (String) cbTipo.getSelectedItem();
            String simbolo = tipo.equals("INGRESO") ? "+" : "-";
            mostrarFeedbackConAnimacion(
                String.format(" %s registrado: %s%.2f€ en %s", 
                    tipo, simbolo, monto, cbCategoria.getSelectedItem()),
                tipo.equals("INGRESO") ? VERDE : ROJO
            );
            
            limpiarInputs();

        } catch (NumberFormatException e) {
            mostrarFeedback("¡FORMATO DE NÚMERO INVÁLIDO!", ROJO);
        }
    }

    private void mostrarFeedback(String msj, Color col) {
        lblMensaje.setText(" >> " + msj);
        lblMensaje.setForeground(col);
        Timer timer = new Timer(3000, e -> {
            lblMensaje.setText(obtenerSaludoPersonalizado());
            lblMensaje.setForeground(TEXTO_CLARO);
        });
        timer.setRepeats(false);
        timer.start();
    }
    
    private void mostrarFeedbackConAnimacion(String msj, Color col) {
        lblMensaje.setText(" >> " + msj);
        lblMensaje.setForeground(col);
        
        // Animación de flash
        Timer flashTimer = new Timer(100, null);
        final int[] contador = {0};
        flashTimer.addActionListener(e -> {
            if (contador[0] % 2 == 0) {
                lblMensaje.setForeground(col.brighter().brighter());
            } else {
                lblMensaje.setForeground(col);
            }
            contador[0]++;
            if (contador[0] > 4) {
                ((Timer)e.getSource()).stop();
            }
        });
        flashTimer.start();
        
        // Timer para borrar mensaje
        Timer timer = new Timer(4000, e -> {
            lblMensaje.setText(obtenerSaludoPersonalizado());
            lblMensaje.setForeground(TEXTO_CLARO);
        });
        timer.setRepeats(false);
        timer.start();
    }
    
    private void editar() {
        int r = table.getSelectedRow();
        if (r == -1) {
            mostrarFeedback("Selecciona un movimiento para editar", TEXTO_OSCURO);
            return;
        }
        
        try {
            int modelRow = table.convertRowIndexToModel(r);
            
            // Buscar el movimiento original
            Movimiento antiguo = new Movimiento(
                tableModel.getValueAt(modelRow, 0).toString(),
                (LocalDate) tableModel.getValueAt(modelRow, 1),
                tableModel.getValueAt(modelRow, 2).toString(),
                tableModel.getValueAt(modelRow, 3).toString(),
                (double) tableModel.getValueAt(modelRow, 4)
            );
            
            // Crear el movimiento actualizado
            Movimiento nuevo = new Movimiento(
                (String) cbTipo.getSelectedItem(),
                fechaSeleccionada,
                tfConcepto.getText().toUpperCase(),
                (String) cbCategoria.getSelectedItem(),
                Double.parseDouble(tfImporte.getText().replace(",", "."))
            );
            
            gestorDatos.actualizarMovimiento(antiguo, nuevo);
            actualizarComboAnios();
            aplicarFiltros();
            mostrarFeedback(" Movimiento actualizado", VERDE);
            
        } catch (Exception e) {
            mostrarFeedback("ERROR AL EDITAR", ROJO);
            e.printStackTrace();
        }
    }

    private void eliminar() {
        int r = table.getSelectedRow();
        if (r == -1) {
            mostrarFeedback("Selecciona un movimiento para eliminar", TEXTO_OSCURO);
            return;
        }
        
        int modelRow = table.convertRowIndexToModel(r);
        
        // Confirmación mejorada con detalles
        String mensaje = String.format(
            "¿Eliminar este movimiento?\n\n" +
            "Tipo: %s\n" +
            "Fecha: %s\n" +
            "Concepto: %s\n" +
            "Categoría: %s\n" +
            "Monto: %.2f€",
            tableModel.getValueAt(modelRow, 0),
            tableModel.getValueAt(modelRow, 1),
            tableModel.getValueAt(modelRow, 2),
            tableModel.getValueAt(modelRow, 3),
            (double) tableModel.getValueAt(modelRow, 4)
        );
        
        int respuesta = JOptionPane.showConfirmDialog(
            this,
            mensaje,
            "Confirmar Eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (respuesta == JOptionPane.YES_OPTION) {
            Movimiento movimiento = new Movimiento(
                tableModel.getValueAt(modelRow, 0).toString(),
                (LocalDate) tableModel.getValueAt(modelRow, 1),
                tableModel.getValueAt(modelRow, 2).toString(),
                tableModel.getValueAt(modelRow, 3).toString(),
                (double) tableModel.getValueAt(modelRow, 4)
            );
            
            gestorDatos.eliminarMovimiento(movimiento);
            aplicarFiltros();
            actualizarComboAnios();
            mostrarFeedback(" Movimiento eliminado", VERDE);
        }
    }

    private void actualizarComboAnios() {
        Object itemActual = cbFiltroAño.getSelectedItem();
        String actual = (itemActual != null) ? itemActual.toString() : "TODOS";
        
        cbFiltroAño.removeAllItems();
        for (String anio : gestorDatos.getAniosUnicos()) {
            cbFiltroAño.addItem(anio);
        }
        
        if (cbFiltroAño.getItemCount() > 0) {
            for (int i = 0; i < cbFiltroAño.getItemCount(); i++) {
                if (cbFiltroAño.getItemAt(i).equals(actual)) {
                    cbFiltroAño.setSelectedItem(actual);
                    break;
                }
            }
        }
    }

    private void aplicarFiltros() {
        if (tableModel == null || cbFiltroMes.getSelectedItem() == null || cbFiltroAño.getSelectedItem() == null) return;
        
        tableModel.setRowCount(0);
        String busqueda = tfBuscador.getText().toLowerCase();
        if (busqueda.equals("buscar...")) busqueda = "";
        String mesS = cbFiltroMes.getSelectedItem().toString();
        String anioS = cbFiltroAño.getSelectedItem().toString();
        
        for (Movimiento m : gestorDatos.getMovimientos()) {
            LocalDate f = m.getFecha();
            
            // BÚSQUEDA MEJORADA: También filtra por tipo
            boolean b = busqueda.isEmpty() || 
                        m.getConcepto().toLowerCase().contains(busqueda) || 
                        m.getCategoria().toLowerCase().contains(busqueda) ||
                        m.getTipo().toLowerCase().contains(busqueda);
            
            boolean mes = mesS.startsWith("MESES") || String.format("%02d", f.getMonthValue()).equals(mesS);
            boolean anio = anioS.equals("TODOS") || String.valueOf(f.getYear()).equals(anioS);
            
            if (b && mes && anio) {
                tableModel.addRow(m.toArray());
            }
        }
        actualizarTotales();
    }

    private void actualizarTotales() {
        List<Movimiento> movimientosVisibles = new ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            movimientosVisibles.add(new Movimiento(
                tableModel.getValueAt(i, 0).toString(),
                (LocalDate) tableModel.getValueAt(i, 1),
                tableModel.getValueAt(i, 2).toString(),
                tableModel.getValueAt(i, 3).toString(),
                (double) tableModel.getValueAt(i, 4)
            ));
        }
        
        double ing = gestorDatos.calcularTotalIngresos(movimientosVisibles);
        double gas = gestorDatos.calcularTotalGastos(movimientosVisibles);
        double bal = ing - gas;
        
        lblIngresos.setText(currencyFormat.format(ing));
        lblGastos.setText(currencyFormat.format(gas));
        lblBalance.setText(currencyFormat.format(bal));
        
        // INDICADOR DE SALUD FINANCIERA
        if (bal > 0) {
            lblBalance.setForeground(VERDE);
        } else if (bal < 0) {
            lblBalance.setForeground(ROJO);
        } else {
            lblBalance.setForeground(DORADO);
        }
    }

    private JScrollPane crearTablaPanel() {
        tableModel = new DefaultTableModel(new String[]{"TIPO", "FECHA", "CONCEPTO", "CATEGORÍA", "MONTO"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                switch (column) {
                    case 0: case 2: case 3: return String.class;
                    case 1: return LocalDate.class;
                    case 4: return Double.class;
                    default: return Object.class;
                }
            }
        };
        
        table = new JTable(tableModel);
        
        // HABILITAR ORDENACIÓN POR COLUMNAS
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        
        table.getTableHeader().setReorderingAllowed(false); 
        table.getTableHeader().setResizingAllowed(false); 
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        table.setBackground(PANEL_UI);
        table.setForeground(TEXTO_CLARO);
        table.setGridColor(BORDE_INPUT);
        table.setRowHeight(42);
        table.setShowGrid(true);
        table.setFillsViewportHeight(true);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        table.getTableHeader().setBackground(PANEL_ELEVADO);
        table.getTableHeader().setForeground(TEXTO_CLARO);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBorder(new LineBorder(BORDE_INPUT));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(BORDE_INPUT));
        scroll.getViewport().setBackground(PANEL_UI); 
        
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component co = super.getTableCellRendererComponent(t, v, s, f, r, c);
                co.setBackground(PANEL_UI);
                setFont(new Font("Segoe UI", Font.PLAIN, 12));
                if (!s) {
                    int modelRow = table.convertRowIndexToModel(r);
                    String tipo = (String) tableModel.getValueAt(modelRow, 0);
                    co.setForeground(tipo.equals("INGRESO") ? VERDE : ROJO);
                } else {
                    co.setBackground(HOVER);
                    co.setForeground(TEXTO_CLARO);
                }
                return co;
            }
        });
        
        // EVENTO: Cargar datos en formulario al hacer clic
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int filaSeleccionada = table.getSelectedRow();
                if (filaSeleccionada != -1) {
                    int modelRow = table.convertRowIndexToModel(filaSeleccionada);
                    
                    cbTipo.setSelectedItem(tableModel.getValueAt(modelRow, 0));
                    
                    LocalDate fecha = (LocalDate) tableModel.getValueAt(modelRow, 1);
                    fechaSeleccionada = fecha;
                    btnFechaSelector.setText(fecha.toString());
                    
                    tfConcepto.setText(tableModel.getValueAt(modelRow, 2).toString());
                    tfConcepto.setForeground(TEXTO_CLARO);
                    
                    cbCategoria.setSelectedItem(tableModel.getValueAt(modelRow, 3));
                    
                    tfImporte.setText(tableModel.getValueAt(modelRow, 4).toString());
                    tfImporte.setForeground(TEXTO_CLARO);
                }
            }
        });
        
        return scroll;
    }

    private JTextField crearCampo(String p, boolean auto) {
        JTextField tf = new JTextField(p);
        tf.setBackground(PANEL_UI); 
        tf.setForeground(auto ? TEXTO_OSCURO : TEXTO_CLARO);
        tf.setCaretColor(CIAN);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(new CompoundBorder(new LineBorder(BORDE_INPUT), new EmptyBorder(12, 14, 12, 14)));
        if (auto) {
            tf.addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) { 
                    if (tf.getText().equals(p)) { 
                        tf.setText(""); 
                        tf.setForeground(TEXTO_CLARO); 
                    } 
                }
                public void focusLost(FocusEvent e) { 
                    if (tf.getText().isEmpty()) { 
                        tf.setText(p); 
                        tf.setForeground(TEXTO_OSCURO); 
                    } 
                }
            });
        }
        return tf;
    }

    private JButton crearBoton(String t, Color b, Color f, int s) {
        JButton btn = new JButton(t);
        btn.setBackground(b); 
        btn.setForeground(f);
        btn.setFont(new Font("Segoe UI", Font.BOLD, s));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setBorder(new EmptyBorder(12, 20, 12, 20));
        
        btn.addMouseListener(new MouseAdapter() {
            Color originalBg = b;
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(b.brighter());
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(originalBg);
            }
        });
        
        return btn;
    }

    private JButton crearBotonIcono(String t, Color b, Color f, int s) {
        JButton btn = new JButton(t);
        btn.setBackground(b); 
        btn.setForeground(f);
        btn.setFont(new Font("Segoe UI", Font.BOLD, s));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(40, 35));
        
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(HOVER);
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(b);
            }
        });
        
        return btn;
    }

    private JComboBox<String> crearCombo(String[] it) {
        JComboBox<String> cb = new JComboBox<>(it);
        cb.setBackground(PANEL_UI); 
        cb.setForeground(TEXTO_CLARO);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBorder(new CompoundBorder(new LineBorder(BORDE_INPUT), new EmptyBorder(2, 5, 2, 5)));
        return cb;
    }

    private JLabel crearCard(String t, Color c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PANEL_UI); 
        p.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDE_INPUT, 1),
            new EmptyBorder(20, 25, 20, 25)
        ));
        
        JLabel lT = new JLabel(t); 
        lT.setFont(new Font("Segoe UI", Font.BOLD, 11)); 
        lT.setForeground(TEXTO_OSCURO);
        
        JLabel lV = new JLabel("0.00 €"); 
        lV.setFont(new Font("Segoe UI", Font.BOLD, 28)); 
        lV.setForeground(c);
        
        p.add(lT, BorderLayout.NORTH); 
        p.add(lV, BorderLayout.CENTER);
        return lV;
    }

    private void agregarFila(JPanel p, String l, JComponent c, GridBagConstraints g, int r) {
        JLabel lbl = new JLabel(l); 
        lbl.setForeground(TEXTO_OSCURO);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g.gridy = r * 2; p.add(lbl, g);
        g.gridy = r * 2 + 1; p.add(c, g);
    }

    private void exportarCSV() {
        JFileChooser fc = new JFileChooser();
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter pw = new PrintWriter(fc.getSelectedFile())) {
                for (Movimiento m : gestorDatos.getMovimientos()) {
                    pw.println(m.toFileString().replace("|", ";"));
                }
                mostrarFeedback(" CSV exportado correctamente", VERDE);
            } catch (Exception e) {
                mostrarFeedback("ERROR AL EXPORTAR CSV", ROJO);
            }
        }
    }

    private void limpiarInputs() {
        cbTipo.setSelectedIndex(0);
        tfConcepto.setText("Descripción...");
        tfConcepto.setForeground(TEXTO_OSCURO);
        tfImporte.setText("0.00");
        tfImporte.setForeground(TEXTO_OSCURO);
        cbCategoria.setSelectedIndex(0);
        fechaSeleccionada = LocalDate.now();
        btnFechaSelector.setText(fechaSeleccionada.toString());
        table.clearSelection();
    }

    private void notificar(String m, Object estado) {
        lblMensaje.setText(m);
        if (estado instanceof Color) lblMensaje.setForeground((Color) estado);
    }
    
    public static void main(String[] args) {
        try {
            UIManager.put("OptionPane.background", new Color(18, 18, 24));
            UIManager.put("Panel.background", new Color(18, 18, 24));
            UIManager.put("OptionPane.messageForeground", new Color(226, 232, 240));
            UIManager.put("Button.background", new Color(28, 28, 38));
            UIManager.put("Button.foreground", new Color(96, 165, 250));
            
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {}
        
        SwingUtilities.invokeLater(() -> {
            // Mostrar pantalla de bienvenida con animación
            SplashScreen splash = new SplashScreen();
            splash.mostrarConAnimacion();
            
            // Esperar a que termine la animación y luego abrir la ventana principal
            Timer timer = new Timer(3500, e -> {
                new VentanaPrincipal().setVisible(true);
            });
            timer.setRepeats(false);
            timer.start();
        });
    }
}