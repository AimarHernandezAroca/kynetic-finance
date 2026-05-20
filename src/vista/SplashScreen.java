package vista;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class SplashScreen extends JWindow {
    private final Color FONDO = new Color(18, 18, 24);
    private final Color CIAN = new Color(96, 165, 250);
    private final Color DORADO = new Color(251, 191, 36);
    private final Color TEXTO_CLARO = new Color(226, 232, 240);
    
    private JLabel lblLogo;
    private JLabel lblNombre;
    private JLabel lblSubtitulo;
    private JProgressBar progressBar;
    
    private float opacity = 0.0f;

    public SplashScreen() {
        setSize(600, 500);
        setLocationRelativeTo(null);
        // Es vital empezar en 0.0f para que la animación sea fluida
        setOpacity(0.0f); 
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(FONDO);
        panel.setBorder(BorderFactory.createLineBorder(DORADO, 3));
        
        JPanel centroPanel = new JPanel();
        centroPanel.setLayout(new BoxLayout(centroPanel, BoxLayout.Y_AXIS));
        centroPanel.setBackground(FONDO);
        centroPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        
        // --- CARGA DEL LOGO DESDE PAQUETE RECURSOS ---
        lblLogo = new JLabel();
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        try {
            // Buscamos la imagen en el classpath (src/recursos/logo_kynetic.png)
            URL imgUrl = getClass().getResource("/recursos/logo.png");
            
            if (imgUrl != null) {
                ImageIcon icon = new ImageIcon(imgUrl);
                Image img = icon.getImage();
                // Escalado suave para mantener la calidad profesional
                Image scaledImg = img.getScaledInstance(250, 250, Image.SCALE_SMOOTH);
                lblLogo.setIcon(new ImageIcon(scaledImg));
            } else {
                mostrarK_Texto();
            }
        } catch (Exception e) {
            mostrarK_Texto();
        }
        
        lblNombre = new JLabel("KYNETIC FINANCE");
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblNombre.setForeground(CIAN);
        lblNombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        lblSubtitulo = new JLabel("Gestión Financiera Inteligente");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblSubtitulo.setForeground(TEXTO_CLARO);
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        centroPanel.add(Box.createVerticalGlue());
        centroPanel.add(lblLogo);
        centroPanel.add(Box.createVerticalStrut(30));
        centroPanel.add(lblNombre);
        centroPanel.add(Box.createVerticalStrut(10));
        centroPanel.add(lblSubtitulo);
        centroPanel.add(Box.createVerticalGlue());
        
        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setBackground(FONDO);
        progressBar.setForeground(CIAN);
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(400, 8));
        
        JPanel progressPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        progressPanel.setBackground(FONDO);
        progressPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        progressPanel.add(progressBar);
        
        panel.add(centroPanel, BorderLayout.CENTER);
        panel.add(progressPanel, BorderLayout.SOUTH);
        
        setContentPane(panel);
    }

    private void mostrarK_Texto() {
        lblLogo.setText("K");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 120));
        lblLogo.setForeground(CIAN);
    }
    
    // MANTIENE TU MÉTODO ORIGINAL
    public void mostrarConAnimacion() {
        setVisible(true);
        
        // Animación de fade-in
        Timer fadeTimer = new Timer(20, null);
        fadeTimer.addActionListener(e -> {
            opacity += 0.05f;
            if (opacity >= 1.0f) {
                opacity = 1.0f;
                ((Timer)e.getSource()).stop();
            }
            setOpacity(opacity);
        });
        fadeTimer.start();
        
        // Simular carga y cerrar después de 3 segundos
        Timer closeTimer = new Timer(3000, e -> {
            fadeOut();
        });
        closeTimer.setRepeats(false);
        closeTimer.start();
    }
    
    private void fadeOut() {
        Timer fadeTimer = new Timer(20, null);
        fadeTimer.addActionListener(e -> {
            opacity -= 0.05f;
            if (opacity <= 0.0f) {
                opacity = 0.0f;
                ((Timer)e.getSource()).stop();
                dispose();
            } else {
                setOpacity(opacity);
            }
        });
        fadeTimer.start();
    }
}