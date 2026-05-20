package vista;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import seguridad.PasswordUtils;
import java.io.*;

public class VentanaRegistro extends JDialog {
    private JTextField tfUser, tfRespuesta;
    private JPasswordField pfPass;
    private JComboBox<String> cbPreguntas;
    private Point initialClick;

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

    public VentanaRegistro(Frame parent) {
        super(parent, "Protocolo de Registro", true);
        setUndecorated(true);
        setSize(480, 680);
        setLocationRelativeTo(parent);

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(FONDO);
        p.setBorder(new LineBorder(DORADO, 2));

        // Barra superior para arrastrar
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(PANEL_ELEVADO);
        barra.setBorder(new EmptyBorder(8, 15, 8, 15));
        barra.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { initialClick = e.getPoint(); }
        });
        barra.addMouseMotionListener(new MouseAdapter() {
            public void mouseDragged(MouseEvent e) {
                setLocation(getLocation().x + e.getX() - initialClick.x, getLocation().y + e.getY() - initialClick.y);
            }
        });

        JLabel lblTituloBarra = new JLabel(" REGISTRO DE USUARIO");
        lblTituloBarra.setForeground(TEXTO_OSCURO);
        lblTituloBarra.setFont(new Font("Segoe UI", Font.BOLD, 11));
        barra.add(lblTituloBarra, BorderLayout.WEST);

        JButton btnX = new JButton(" X ");
        btnX.setForeground(CIAN);
        btnX.setFont(new Font("Arial", Font.BOLD, 16));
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
        barra.add(btnX, BorderLayout.EAST);

        // Cuerpo del formulario
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 50, 8, 50);
        gbc.gridx = 0; gbc.weightx = 1;

        JLabel titulo = new JLabel("KYNETIC FINANCE", SwingConstants.CENTER);
        titulo.setForeground(DORADO);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));

        JLabel subtitulo = new JLabel("Registro de nuevo usuario", SwingConstants.CENTER);
        subtitulo.setForeground(TEXTO_OSCURO);
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        tfUser = crearCampo("NOMBRE DE USUARIO");
        
        pfPass = new JPasswordField();
        estilizarPassword(pfPass, "PASSWORD (MÍN. 8)");

        String[] preguntas = {
            "¿Nombre de tu primera mascota?",
            "¿Ciudad donde naciste?",
            "¿Nombre de tu abuela materna?",
            "¿Marca de tu primer coche?"
        };
        cbPreguntas = new JComboBox<>(preguntas);
        cbPreguntas.setBackground(PANEL_UI);
        cbPreguntas.setForeground(TEXTO_CLARO);
        cbPreguntas.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cbPreguntas.setBorder(new CompoundBorder(
            new TitledBorder(new LineBorder(BORDE_INPUT), "PREGUNTA DE SEGURIDAD", 0, 0, 
                new Font("Segoe UI", Font.BOLD, 10), TEXTO_OSCURO),
            new EmptyBorder(5, 8, 5, 8)
        ));

        tfRespuesta = crearCampo("RESPUESTA");

        JButton btnCrear = new JButton("GENERAR ACCESO");
        btnCrear.setPreferredSize(new Dimension(0, 50));
        btnCrear.setBackground(CIAN);
        btnCrear.setForeground(FONDO);
        btnCrear.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCrear.setBorder(new EmptyBorder(12, 20, 12, 20));
        btnCrear.setFocusPainted(false);
        btnCrear.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCrear.addActionListener(e -> registrar());
        
        btnCrear.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btnCrear.setBackground(CIAN.brighter());
            }
            public void mouseExited(MouseEvent e) {
                btnCrear.setBackground(CIAN);
            }
        });

        gbc.gridy = 0; gbc.insets = new Insets(10, 50, 5, 50); centro.add(titulo, gbc);
        gbc.gridy = 1; gbc.insets = new Insets(0, 50, 25, 50); centro.add(subtitulo, gbc);
        gbc.gridy = 2; gbc.insets = new Insets(8, 50, 8, 50); centro.add(tfUser, gbc);
        gbc.gridy = 3; centro.add(pfPass, gbc);
        gbc.gridy = 4; gbc.insets = new Insets(20, 50, 5, 50); centro.add(cbPreguntas, gbc);
        gbc.gridy = 5; gbc.insets = new Insets(5, 50, 8, 50); centro.add(tfRespuesta, gbc);
        gbc.gridy = 6; gbc.insets = new Insets(30, 50, 20, 50); centro.add(btnCrear, gbc);

        p.add(barra, BorderLayout.NORTH);
        p.add(centro, BorderLayout.CENTER);
        add(p);
    }

    private void registrar() {
        String user = tfUser.getText().trim();
        String pass = new String(pfPass.getPassword()).trim();
        String respuesta = tfRespuesta.getText().trim();

        if (pass.length() < 8) {
            JOptionPane.showMessageDialog(this, "La contraseña debe tener al menos 8 caracteres.");
            return;
        }
        if (user.isEmpty() || respuesta.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.");
            return;
        }

        try {
            File f = new File("usuarios_sistema.txt");
            if (f.exists()) {
                BufferedReader br = new BufferedReader(new FileReader(f));
                String l;
                while((l = br.readLine()) != null) {
                    if(l.split("\\|")[0].equalsIgnoreCase(user)) {
                        JOptionPane.showMessageDialog(this, "Error: El usuario ya existe.");
                        br.close();
                        return;
                    }
                }
                br.close();
            }

            BufferedWriter bw = new BufferedWriter(new FileWriter(f, true));
            String hashPass = PasswordUtils.hashPassword(pass.toCharArray());
            String hashRes = PasswordUtils.hashPassword(respuesta.toUpperCase().toCharArray());
            
            bw.write(user + "|" + hashPass + "|" + cbPreguntas.getSelectedItem() + "|" + hashRes);
            bw.newLine();
            bw.close();

            JOptionPane.showMessageDialog(this, "Protocolo de acceso generado correctamente.");
            dispose();
        } catch (Exception ex) { ex.printStackTrace(); }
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

    private void estilizarPassword(JPasswordField p, String hint) {
        p.setBackground(PANEL_UI);
        p.setForeground(TEXTO_CLARO);
        p.setCaretColor(CIAN);
        p.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        p.setBorder(new CompoundBorder(
            new TitledBorder(new LineBorder(BORDE_INPUT), hint, 0, 0, 
                new Font("Segoe UI", Font.BOLD, 10), TEXTO_OSCURO),
            new EmptyBorder(8, 10, 8, 10)
        ));
    }
}