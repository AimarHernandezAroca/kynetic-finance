package vista;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import seguridad.PasswordUtils;

public class VentanaRecuperacion extends JDialog {
    private JTextField tfUsuario, tfRespuesta;
    private JPasswordField pfNuevaContrasena;
    private JLabel lblPregunta;
    private JButton btnVerificar, btnCambiar;
    
    private String respuestaCorrecta = "";
    private String usuarioEncontrado = "";
    private String hashActual = "";
    private Point initialClick;
    
    private final String ARCHIVO_DB = "usuarios_sistema.txt";

    // ══════════════════════════════════════════════════════════════
    // PALETA DE COLORES - ELEGANTE Y SOFISTICADA (DARK MODE PREMIUM)
    // ══════════════════════════════════════════════════════════════
    private final Color FONDO = new Color(18, 18, 24);
    private final Color PANEL_UI = new Color(28, 28, 38);
    private final Color PANEL_ELEVADO = new Color(35, 35, 48);
    private final Color CIAN = new Color(96, 165, 250);
    private final Color VERDE = new Color(52, 211, 153);
    private final Color DORADO = new Color(251, 191, 36);
    private final Color TEXTO_CLARO = new Color(226, 232, 240);
    private final Color TEXTO_OSCURO = new Color(148, 163, 184);
    private final Color BORDE_INPUT = new Color(51, 65, 85);
    // ══════════════════════════════════════════════════════════════

    public VentanaRecuperacion(Frame parent) {
        super(parent, "Recuperar Acceso", true);
        setUndecorated(true);
        setSize(450, 580);
        setLocationRelativeTo(parent);
        
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(FONDO);
        p.setBorder(new LineBorder(DORADO, 2));

        // --- BARRA SUPERIOR (ARRASTRABLE) ---
        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setBackground(PANEL_ELEVADO);
        barraSuperior.setBorder(new EmptyBorder(10, 15, 10, 15));
        
        barraSuperior.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { initialClick = e.getPoint(); }
        });
        barraSuperior.addMouseMotionListener(new MouseAdapter() {
            public void mouseDragged(MouseEvent e) {
                int x = getLocation().x + e.getX() - initialClick.x;
                int y = getLocation().y + e.getY() - initialClick.y;
                setLocation(x, y);
            }
        });

        JLabel tituloVentana = new JLabel("KYNETIC FINANCE");
        tituloVentana.setForeground(DORADO);
        tituloVentana.setFont(new Font("Segoe UI", Font.BOLD, 14));
        barraSuperior.add(tituloVentana, BorderLayout.WEST);

        JButton btnX = new JButton(" X ");
        btnX.setFont(new Font("Arial", Font.BOLD, 14));
        btnX.setForeground(CIAN);
        btnX.setContentAreaFilled(false);
        btnX.setBorderPainted(false);
        btnX.setFocusPainted(false);
        btnX.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnX.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btnX.setForeground(DORADO);
            }
            public void mouseExited(MouseEvent e) {
                btnX.setForeground(CIAN);
            }
        });
        btnX.addActionListener(e -> dispose());
        barraSuperior.add(btnX, BorderLayout.EAST);

        // --- CUERPO ---
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 40, 10, 40);
        gbc.gridx = 0; gbc.weightx = 1;

        JLabel titulo = new JLabel("RECUPERACION", SwingConstants.CENTER);
        titulo.setForeground(CIAN);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JLabel subtitulo = new JLabel("Restablece tu contraseña", SwingConstants.CENTER);
        subtitulo.setForeground(TEXTO_OSCURO);
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        tfUsuario = crearCampo("USUARIO A RECUPERAR");
        
        btnVerificar = crearBotonEstilizado("BUSCAR PREGUNTA SEGURIDAD");
        btnVerificar.setBackground(CIAN);
        btnVerificar.setForeground(FONDO);
        
        btnVerificar.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btnVerificar.setBackground(CIAN.brighter());
            }
            public void mouseExited(MouseEvent e) {
                btnVerificar.setBackground(CIAN);
            }
        });

        // Panel para la pregunta con fondo destacado
        JPanel panelPregunta = new JPanel(new BorderLayout());
        panelPregunta.setBackground(PANEL_ELEVADO);
        panelPregunta.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDE_INPUT, 1),
            new EmptyBorder(15, 15, 15, 15)
        ));

        lblPregunta = new JLabel("<html><center>Esperando usuario...</center></html>");
        lblPregunta.setForeground(TEXTO_OSCURO);
        lblPregunta.setHorizontalAlignment(SwingConstants.CENTER);
        lblPregunta.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        panelPregunta.add(lblPregunta, BorderLayout.CENTER);

        tfRespuesta = crearCampo("RESPUESTA");
        tfRespuesta.setEnabled(false);

        pfNuevaContrasena = new JPasswordField();
        pfNuevaContrasena.setBackground(PANEL_UI);
        pfNuevaContrasena.setForeground(TEXTO_CLARO);
        pfNuevaContrasena.setCaretColor(CIAN);
        pfNuevaContrasena.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pfNuevaContrasena.setEnabled(false);
        pfNuevaContrasena.setBorder(new CompoundBorder(
            new TitledBorder(new LineBorder(BORDE_INPUT), "NUEVA PASSWORD", 0, 0, 
                new Font("Segoe UI", Font.BOLD, 10), TEXTO_OSCURO),
            new EmptyBorder(8, 10, 8, 10)
        ));

        btnCambiar = crearBotonEstilizado("RESTABLECER ACCESO");
        btnCambiar.setBackground(VERDE);
        btnCambiar.setForeground(FONDO);
        btnCambiar.setEnabled(false);
        
        btnCambiar.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (btnCambiar.isEnabled()) {
                    btnCambiar.setBackground(VERDE.brighter());
                }
            }
            public void mouseExited(MouseEvent e) {
                if (btnCambiar.isEnabled()) {
                    btnCambiar.setBackground(VERDE);
                }
            }
        });

        // Montaje
        gbc.gridy = 0; gbc.insets = new Insets(10, 40, 5, 40); centro.add(titulo, gbc);
        gbc.gridy = 1; gbc.insets = new Insets(0, 40, 20, 40); centro.add(subtitulo, gbc);
        gbc.gridy = 2; gbc.insets = new Insets(10, 40, 10, 40); centro.add(tfUsuario, gbc);
        gbc.gridy = 3; centro.add(btnVerificar, gbc);
        gbc.gridy = 4; gbc.insets = new Insets(20, 40, 20, 40); centro.add(panelPregunta, gbc);
        gbc.gridy = 5; gbc.insets = new Insets(10, 40, 10, 40); centro.add(tfRespuesta, gbc);
        gbc.gridy = 6; centro.add(pfNuevaContrasena, gbc);
        gbc.gridy = 7; gbc.insets = new Insets(20, 40, 40, 40); centro.add(btnCambiar, gbc);

        // --- EVENTOS ---
        btnVerificar.addActionListener(e -> buscarUsuario());
        btnCambiar.addActionListener(e -> cambiarPassword());

        p.add(barraSuperior, BorderLayout.NORTH);
        p.add(centro, BorderLayout.CENTER);
        add(p);
    }

    private void buscarUsuario() {
        String userBusqueda = tfUsuario.getText().trim();
        if(userBusqueda.isEmpty()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(ARCHIVO_DB))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] d = linea.split("\\|");
                if (d[0].equalsIgnoreCase(userBusqueda)) {
                    usuarioEncontrado = d[0];
                    hashActual = d[1];
                    lblPregunta.setText("<html><center><b style='color:rgb(96,165,250)'>PREGUNTA:</b><br>" + d[2] + "</center></html>");
                    lblPregunta.setForeground(TEXTO_CLARO);
                    respuestaCorrecta = d[3];
                    
                    tfRespuesta.setEnabled(true);
                    pfNuevaContrasena.setEnabled(true);
                    btnCambiar.setEnabled(true);
                    return;
                }
            }
            JOptionPane.showMessageDialog(this, "El usuario no existe en la base de datos.");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void cambiarPassword() {
        String respuestaUser = tfRespuesta.getText().trim().toUpperCase();
        char[] nuevaPassChars = pfNuevaContrasena.getPassword();
        String nuevaPass = new String(nuevaPassChars).trim();

        try {
            if (nuevaPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "ERROR: La nueva contraseña no puede estar vacía.", 
                    "Seguridad", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (PasswordUtils.verifyPassword(respuestaUser.toCharArray(), respuestaCorrecta)) {
                
                if (PasswordUtils.verifyPassword(nuevaPassChars, hashActual)) {
                    JOptionPane.showMessageDialog(this, 
                        "Seguridad: La nueva contraseña no puede ser igual a la actual.");
                    return;
                }
                
                if (nuevaPass.length() < 8) {
                    JOptionPane.showMessageDialog(this, "La contraseña debe tener al menos 8 caracteres.");
                    return;
                }

                actualizarArchivo(usuarioEncontrado, nuevaPass);
                JOptionPane.showMessageDialog(this, "Protocolo completado. Contraseña actualizada.");
                dispose();
                
            } else {
                JOptionPane.showMessageDialog(this, "Respuesta de seguridad incorrecta.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error crítico en el protocolo de seguridad.");
            ex.printStackTrace();
        }
    }

    private void actualizarArchivo(String user, String nuevaPass) {
        java.util.List<String> todasLasLineas = new java.util.ArrayList<>();
        File archivo = new File(ARCHIVO_DB);

        try {
            try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    String[] datos = linea.split("\\|");
                    
                    if (datos[0].equalsIgnoreCase(user)) {
                        String nuevoHashPass = PasswordUtils.hashPassword(nuevaPass.toCharArray());
                        String lineaActualizada = datos[0] + "|" + nuevoHashPass + "|" + datos[2] + "|" + datos[3];
                        todasLasLineas.add(lineaActualizada);
                    } else {
                        todasLasLineas.add(linea);
                    }
                }
            }

            try (PrintWriter pw = new PrintWriter(new FileWriter(archivo))) {
                for (String l : todasLasLineas) {
                    pw.println(l);
                }
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error crítico al escribir en la base de datos.");
            e.printStackTrace();
        }
    }

    private JTextField crearCampo(String hint) {
        JTextField t = new JTextField();
        t.setBackground(PANEL_UI);
        t.setForeground(TEXTO_CLARO);
        t.setCaretColor(CIAN);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setBorder(new CompoundBorder(
            new TitledBorder(new LineBorder(BORDE_INPUT), hint, 0, 0, 
                new Font("Segoe UI", Font.BOLD, 10), TEXTO_OSCURO),
            new EmptyBorder(8, 10, 8, 10)
        ));
        return t;
    }

    private JButton crearBotonEstilizado(String txt) {
        JButton b = new JButton(txt);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(12, 20, 12, 20));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(0, 45));
        return b;
    }
}