package vista;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import seguridad.PasswordUtils;
import java.io.*;

public class VentanaLogin extends JDialog {
    private JTextField tfUser;
    private JPasswordField pfPass;
    private JLabel lblMensaje;
    private JButton btnEntrar;
    private boolean accesoConcedido = false;
    private String usuarioLogueado = "";
    
    private int intentosFallidos = 0;
    private final int MAX_INTENTOS = 5;
    private long tiempoBloqueo = 0;
    private final long DURACION_BLOQUEO = 5 * 60 * 1000; // 5 minutos en milisegundos
    
    // ══════════════════════════════════════════════════════════════
    // PALETA DE COLORES - ELEGANTE Y SOFISTICADA (DARK MODE PREMIUM)
    // ══════════════════════════════════════════════════════════════
    private final Color FONDO = new Color(18, 18, 24);
    private final Color PANEL_UI = new Color(28, 28, 38);
    private final Color PANEL_ELEVADO = new Color(35, 35, 48);
    private final Color CIAN = new Color(96, 165, 250);
    private final Color ROJO = new Color(248, 113, 113);
    private final Color DORADO = new Color(251, 191, 36);
    private final Color TEXTO_CLARO = new Color(226, 232, 240);
    private final Color TEXTO_OSCURO = new Color(148, 163, 184);
    private final Color BORDE_INPUT = new Color(51, 65, 85);
    // ══════════════════════════════════════════════════════════════

    public VentanaLogin() {
        setUndecorated(true);
        setSize(420, 640);
        setLocationRelativeTo(null);
        setModal(true);

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(FONDO);
        p.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(DORADO, 2),
            new EmptyBorder(10, 10, 10, 10)
        ));

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 50, 8, 50);
        gbc.gridx = 0; gbc.weightx = 1;

        JLabel titulo = new JLabel("KYNETIC FINANCE", SwingConstants.CENTER);
        titulo.setForeground(DORADO);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 32));

        JLabel subtitulo = new JLabel("Sistema de Autenticacion", SwingConstants.CENTER);
        subtitulo.setForeground(TEXTO_OSCURO);
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        tfUser = new JTextField();
        estilizarCampo(tfUser, "USUARIO");

        pfPass = new JPasswordField();
        estilizarCampo(pfPass, "PASSWORD");

        lblMensaje = new JLabel("Ingrese sus credenciales", SwingConstants.CENTER);
        lblMensaje.setForeground(TEXTO_OSCURO);
        lblMensaje.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        btnEntrar = new JButton("INICIAR SESIÓN");
        btnEntrar.setPreferredSize(new Dimension(0, 50));
        btnEntrar.setBackground(CIAN);
        btnEntrar.setForeground(FONDO);
        btnEntrar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnEntrar.setBorder(new EmptyBorder(12, 20, 12, 20));
        btnEntrar.setFocusPainted(false);
        btnEntrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEntrar.addActionListener(e -> validar());
        
        // Efecto hover
        btnEntrar.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btnEntrar.setBackground(CIAN.brighter());
            }
            public void mouseExited(MouseEvent e) {
                btnEntrar.setBackground(CIAN);
            }
        });

        // --- ENLACES DE RECUPERACIÓN Y REGISTRO ---
        JLabel lblReg = new JLabel("¿No tienes cuenta? Regístrate aquí", SwingConstants.CENTER);
        lblReg.setForeground(TEXTO_OSCURO);
        lblReg.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblReg.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblReg.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                new VentanaRegistro(null).setVisible(true);
            }
            public void mouseEntered(MouseEvent e) {
                lblReg.setForeground(CIAN);
            }
            public void mouseExited(MouseEvent e) {
                lblReg.setForeground(TEXTO_OSCURO);
            }
        });

        JLabel lblOlvido = new JLabel("¿Olvidaste tu contraseña?", SwingConstants.CENTER);
        lblOlvido.setForeground(CIAN);
        lblOlvido.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblOlvido.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblOlvido.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                new VentanaRecuperacion(null).setVisible(true);
            }
            public void mouseEntered(MouseEvent e) {
                lblOlvido.setForeground(DORADO);
            }
            public void mouseExited(MouseEvent e) {
                lblOlvido.setForeground(CIAN);
            }
        });

        JButton btnSalir = new JButton("CERRAR CONEXIÓN");
        btnSalir.setPreferredSize(new Dimension(0, 45));
        btnSalir.setBackground(PANEL_ELEVADO);
        btnSalir.setForeground(ROJO);
        btnSalir.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSalir.setBorder(new CompoundBorder(
            new LineBorder(ROJO, 1),
            new EmptyBorder(10, 15, 10, 15)
        ));
        btnSalir.setFocusPainted(false);
        btnSalir.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSalir.addActionListener(e -> System.exit(0));
        
        btnSalir.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btnSalir.setBackground(ROJO);
                btnSalir.setForeground(FONDO);
            }
            public void mouseExited(MouseEvent e) {
                btnSalir.setBackground(PANEL_ELEVADO);
                btnSalir.setForeground(ROJO);
            }
        });

        // Montaje del GridBagLayout
        gbc.gridy = 0; gbc.insets = new Insets(0, 50, 5, 50); centro.add(titulo, gbc);
        gbc.gridy = 1; gbc.insets = new Insets(0, 50, 30, 50); centro.add(subtitulo, gbc);
        gbc.gridy = 2; gbc.insets = new Insets(10, 50, 10, 50); centro.add(tfUser, gbc);
        gbc.gridy = 3; centro.add(pfPass, gbc);
        gbc.gridy = 4; gbc.insets = new Insets(5, 50, 5, 50); centro.add(lblMensaje, gbc);
        gbc.gridy = 5; gbc.insets = new Insets(20, 50, 10, 50); centro.add(btnEntrar, gbc);
        gbc.gridy = 6; gbc.insets = new Insets(15, 50, 5, 50); centro.add(lblReg, gbc);
        gbc.gridy = 7; gbc.insets = new Insets(5, 50, 10, 50); centro.add(lblOlvido, gbc);
        gbc.gridy = 8; gbc.insets = new Insets(30, 50, 10, 50); centro.add(btnSalir, gbc);

        p.add(centro, BorderLayout.CENTER);
        add(p);
    }

    private void validar() {
        // Verificar si está bloqueado temporalmente
        if (tiempoBloqueo > 0) {
            long tiempoRestante = (tiempoBloqueo + DURACION_BLOQUEO) - System.currentTimeMillis();
            if (tiempoRestante > 0) {
                long minutosRestantes = tiempoRestante / 60000;
                long segundosRestantes = (tiempoRestante % 60000) / 1000;
                lblMensaje.setText(String.format("Bloqueado. Espera %d:%02d", minutosRestantes, segundosRestantes));
                lblMensaje.setForeground(ROJO);
                return;
            } else {
                // El bloqueo ha expirado
                tiempoBloqueo = 0;
                intentosFallidos = 0;
                btnEntrar.setEnabled(true);
                tfUser.setEnabled(true);
                pfPass.setEnabled(true);
                lblMensaje.setText("Bloqueo terminado. Intenta de nuevo");
                lblMensaje.setForeground(new Color(251, 191, 36)); // Dorado
            }
        }
        
        String u = tfUser.getText().trim();
        String ps = new String(pfPass.getPassword());
        boolean autenticado = false;

        try (BufferedReader br = new BufferedReader(new FileReader("usuarios_sistema.txt"))) {
            String l;
            while ((l = br.readLine()) != null) {
                String[] d = l.split("\\|");
                if (d.length >= 2 && d[0].equals(u) && PasswordUtils.verifyPassword(ps.toCharArray(), d[1])) {
                    autenticado = true;
                    usuarioLogueado = u;
                    accesoConcedido = true;
                    break;
                }
            }
        } catch (Exception ex) {
            lblMensaje.setText("ERROR: Base de datos no encontrada");
            lblMensaje.setForeground(ROJO);
            return;
        }

        if (autenticado) {
            dispose();
        } else {
            intentosFallidos++;
            procesarFallo();
        }
    }

    private void procesarFallo() {
        int restantes = MAX_INTENTOS - intentosFallidos;
        sacudirVentana();

        if (intentosFallidos >= MAX_INTENTOS) {
            // Bloqueo TEMPORAL de 5 minutos
            tiempoBloqueo = System.currentTimeMillis();
            btnEntrar.setEnabled(false);
            tfUser.setEnabled(false);
            pfPass.setEnabled(false);
            lblMensaje.setText("BLOQUEADO POR 5 MINUTOS");
            lblMensaje.setForeground(ROJO);
            
            // Timer para actualizar el countdown
            Timer countdown = new Timer(1000, null);
            countdown.addActionListener(e -> {
                long tiempoRestante = (tiempoBloqueo + DURACION_BLOQUEO) - System.currentTimeMillis();
                if (tiempoRestante > 0) {
                    long minutosRestantes = tiempoRestante / 60000;
                    long segundosRestantes = (tiempoRestante % 60000) / 1000;
                    lblMensaje.setText(String.format("Bloqueado: %d:%02d restantes", minutosRestantes, segundosRestantes));
                } else {
                    countdown.stop();
                    tiempoBloqueo = 0;
                    intentosFallidos = 0;
                    btnEntrar.setEnabled(true);
                    tfUser.setEnabled(true);
                    pfPass.setEnabled(true);
                    lblMensaje.setText("Bloqueo terminado. Puedes intentar de nuevo");
                    lblMensaje.setForeground(new Color(251, 191, 36)); // Dorado
                }
            });
            countdown.start();
        } else {
            lblMensaje.setText("Credenciales incorrectas. Intentos: " + restantes);
            lblMensaje.setForeground(new Color(251, 146, 60)); // Naranja elegante
        }
    }

    private void sacudirVentana() {
        final Point pOrig = getLocation();
        Timer timer = new Timer(50, new ActionListener() {
            int i = 0;
            public void actionPerformed(ActionEvent e) {
                if (i == 0) setLocation(pOrig.x + 10, pOrig.y);
                else if (i == 1) setLocation(pOrig.x - 10, pOrig.y);
                else if (i == 2) setLocation(pOrig.x + 10, pOrig.y);
                else {
                    setLocation(pOrig);
                    ((Timer)e.getSource()).stop();
                }
                i++;
            }
        });
        timer.start();
    }

    private void estilizarCampo(JTextField t, String titulo) {
        t.setBackground(PANEL_UI);
        t.setForeground(TEXTO_CLARO);
        t.setCaretColor(CIAN);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setBorder(new CompoundBorder(
            new TitledBorder(new LineBorder(BORDE_INPUT), titulo, 0, 0, 
                new Font("Segoe UI", Font.BOLD, 10), TEXTO_OSCURO),
            new EmptyBorder(8, 10, 8, 10)
        ));
    }

    public boolean isAccesoConcedido() { return accesoConcedido; }
    public String getUsuarioLogueado() { return usuarioLogueado; }
}