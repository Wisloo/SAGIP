import javax.swing.*;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class LoginPanel extends JPanel {
    private final MainWindow mainWindow;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField regUsernameField;
    private JPasswordField regPasswordField;
    private JPasswordField confirmPasswordField;
    
    // Floating particles system
    private java.util.List<Particle> particles = new java.util.ArrayList<>();
    private Timer particleTimer;

    public LoginPanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        initializeParticles();
        initializeUI();
    }
    
    // Particle class for floating background effects
    private static class Particle {
        float x, y, vx, vy, size, alpha, life;
        Color color;
        
        public Particle(float x, float y) {
            this.x = x;
            this.y = y;
            this.vx = (float)(Math.random() - 0.5) * 0.5f;
            this.vy = (float)(Math.random() - 0.5) * 0.5f;
            this.size = (float)Math.random() * 3 + 1;
            this.alpha = (float)Math.random() * 0.6f + 0.2f;
            this.life = (float)Math.random() * 200 + 100;
            
            // Random blue/purple tones
            int[] colors = {
                0x3B82F6, // Blue
                0x6366F1, // Indigo
                0x8B5CF6, // Purple
                0x06B6D4, // Cyan
                0x10B981  // Emerald
            };
            int colorInt = colors[(int)(Math.random() * colors.length)];
            this.color = new Color(colorInt);
        }
        
        public void update() {
            x += vx;
            y += vy;
            life--;
            alpha = Math.max(0, alpha - 0.002f);
        }
        
        public boolean isDead() {
            return life <= 0 || alpha <= 0;
        }
        
        public void draw(Graphics2D g2d) {
            g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(alpha * 255)));
            g2d.fillOval((int)(x - size/2), (int)(y - size/2), (int)size, (int)size);
            
            // Add a subtle glow
            g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(alpha * 80)));
            g2d.fillOval((int)(x - size), (int)(y - size), (int)(size * 2), (int)(size * 2));
        }
    }
    
    private void initializeParticles() {
        // Initialize with some particles
        for (int i = 0; i < 50; i++) {
            particles.add(new Particle((float)(Math.random() * 800), (float)(Math.random() * 600)));
        }
        
        // Particle animation timer
    particleTimer = new Timer(30, evt -> {
            // Update existing particles
            particles.removeIf(p -> {
                p.update();
                return p.isDead();
            });
            
            // Add new particles occasionally
            if (Math.random() < 0.1 && particles.size() < 60) {
                particles.add(new Particle((float)(Math.random() * getWidth()), (float)(Math.random() * getHeight())));
            }
            
            repaint();
        });
        particleTimer.start();
    }

    private void initializeUI() {
        setLayout(new GridBagLayout());
        setBackground(new Color(17, 24, 39)); // Dark background
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Create main content panel with enhanced glass morphism effect
        JPanel mainContent = new JPanel(new GridBagLayout()) {
            private float animationOffset = 0f;
            private Timer animationTimer;
            
            {
                // Animation timer for subtle background effects
                animationTimer = new Timer(50, evt -> {
                    animationOffset += 0.02f;
                    animationOffset += 0.02f;
                    if (animationOffset > 1f) animationOffset = 0f;
                    repaint();
                });
                animationTimer.start();
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                // Create animated gradient background with multiple layers
                float offset = (float) Math.sin(animationOffset * Math.PI) * 0.1f;
                
                // Primary gradient
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(29, 78, 216, (int)(190 + offset * 20)),
                    0, getHeight(), new Color(30, 64, 175, (int)(170 + offset * 30))
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                
                // Secondary overlay with diagonal gradient
                GradientPaint diagonalGradient = new GradientPaint(
                    0, 0, new Color(59, 130, 246, 40),
                    getWidth(), getHeight(), new Color(147, 51, 234, 60)
                );
                g2d.setPaint(diagonalGradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                
                // Add multiple overlay layers for depth
                g2d.setColor(new Color(255, 255, 255, 25));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight()/3, 25, 25);
                
                // Enhanced border with double glow
                g2d.setStroke(new BasicStroke(2f));
                g2d.setColor(new Color(147, 197, 253, 120));
                g2d.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 25, 25);
                
                // Outer glow
                g2d.setStroke(new BasicStroke(1f));
                g2d.setColor(new Color(59, 130, 246, 60));
                g2d.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 25, 25);
                
                // Add inner shadow effect
                g2d.setColor(new Color(0, 0, 0, 40));
                g2d.drawRoundRect(2, 2, getWidth()-4, getHeight()-4, 23, 23);
            }
        };
        mainContent.setBorder(BorderFactory.createEmptyBorder(50, 60, 50, 60));
        mainContent.setOpaque(false);

        // Spectacular animated logo
        JPanel logoPanel = createSpectacularLogo();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainContent.add(logoPanel, gbc);

        // Enhanced animated title
        JLabel titleLabel = createAnimatedTitle();
        gbc.gridy = 1;
        gbc.insets = new Insets(20, 10, 5, 10);
        mainContent.add(titleLabel, gbc);

        // Animated subtitle
        JLabel subtitleLabel = createAnimatedSubtitle();
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 10, 30, 10);
        mainContent.add(subtitleLabel, gbc);

        // Enhanced styled text fields
        usernameField = createStyledTextField("Username");
        gbc.gridy = 3;
        gbc.insets = new Insets(5, 10, 5, 10);
        mainContent.add(usernameField, gbc);

        passwordField = createStyledPasswordField("Password");
        gbc.gridy = 4;
        mainContent.add(passwordField, gbc);

        // Modern login button with spectacular effects
        JButton loginButton = createSpectacularButton();
    loginButton.addActionListener(e -> handleLogin());
        gbc.gridy = 5;
        gbc.insets = new Insets(25, 10, 15, 10);
        mainContent.add(loginButton, gbc);

        // Create account link with hover effect
        JButton registerLink = createRegisterLink();
    registerLink.addActionListener(e -> showRegistrationDialog());
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 10, 10, 10);
        mainContent.add(registerLink, gbc);

        add(mainContent);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Enhanced animated background with multiple gradients
        float time = System.currentTimeMillis() * 0.001f;
        
        // Primary animated gradient
        float wave1 = (float) Math.sin(time * 0.3f) * 0.1f + 0.5f;
        float wave2 = (float) Math.cos(time * 0.2f) * 0.1f + 0.5f;
        
        GradientPaint mainGradient = new GradientPaint(
            0, 0, new Color(15, 23, 42),
            getWidth(), getHeight(), new Color(30, 41, 59)
        );
        g2d.setPaint(mainGradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        // Animated overlay patterns
        GradientPaint overlay1 = new GradientPaint(
            (int)(getWidth() * wave1), 0, new Color(59, 130, 246, 30),
            (int)(getWidth() * (1 - wave1)), getHeight(), new Color(147, 51, 234, 20)
        );
        g2d.setPaint(overlay1);
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        GradientPaint overlay2 = new GradientPaint(
            0, (int)(getHeight() * wave2), new Color(16, 185, 129, 25),
            getWidth(), (int)(getHeight() * (1 - wave2)), new Color(59, 130, 246, 15)
        );
        g2d.setPaint(overlay2);
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        // Draw floating particles
        for (Particle particle : particles) {
            particle.draw(g2d);
        }
        
        // Add subtle noise texture
        for (int i = 0; i < 100; i++) {
            int x = (int)(Math.random() * getWidth());
            int y = (int)(Math.random() * getHeight());
            int alpha = (int)(Math.random() * 50 + 10);
            g2d.setColor(new Color(255, 255, 255, alpha));
            g2d.fillRect(x, y, 1, 1);
        }
    }

    private JPanel createSpectacularLogo() {
        JPanel logoPanel = new JPanel(new BorderLayout()) {
            private float pulseAnimation = 0f;
            private float rotationAnimation = 0f;
            private Timer pulseTimer;
            
            {
                pulseTimer = new Timer(20, evt -> {
                    pulseAnimation += 0.08f;
                    rotationAnimation += 0.02f;
                    pulseAnimation += 0.08f;
                    rotationAnimation += 0.02f;
                    if (pulseAnimation > 2 * Math.PI) pulseAnimation = 0f;
                    if (rotationAnimation > 2 * Math.PI) rotationAnimation = 0f;
                    repaint();
                });
                pulseTimer.start();
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                // Create pulsing effect
                float pulse = (float) (1 + Math.sin(pulseAnimation) * 0.08);
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;
                int radius = (int) (50 * pulse);
                
                // Multiple layered outer glow effects
                for (int i = 0; i < 8; i++) {
                    int glowRadius = radius + i * 5;
                    int alpha = Math.max(5, 60 - i * 7);
                    Color glowColor = new Color(59, 130, 246, alpha);
                    g2d.setColor(glowColor);
                    g2d.fillOval(centerX - glowRadius, centerY - glowRadius, glowRadius * 2, glowRadius * 2);
                }
                
                // Main circular gradient with enhanced colors
                RadialGradientPaint gradient = new RadialGradientPaint(
                    new Point(centerX, centerY), radius,
                    new float[]{0f, 0.4f, 0.7f, 1f},
                    new Color[]{
                        new Color(147, 197, 253), 
                        new Color(99, 149, 255), 
                        new Color(59, 130, 246), 
                        new Color(37, 99, 235)
                    }
                );
                g2d.setPaint(gradient);
                g2d.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
                
                // Animated inner highlight
                float highlightOffset = (float) Math.sin(pulseAnimation * 2) * 0.3f + 0.7f;
                g2d.setColor(new Color(255, 255, 255, (int)(120 * highlightOffset)));
                int highlightRadius = (int)(radius * 0.7f);
                g2d.fillOval(centerX - highlightRadius + 8, centerY - highlightRadius + 8, 
                           highlightRadius, highlightRadius / 2);
                
                // Enhanced peso symbol with multiple effects
                Font logoFont = new Font("Segoe UI", Font.BOLD, (int)(55 * pulse));
                g2d.setFont(logoFont);
                FontMetrics fm = g2d.getFontMetrics();
                String symbol = "₱";
                int textX = centerX - fm.stringWidth(symbol) / 2;
                int textY = centerY + fm.getAscent() / 2 - 5;
                
                // Multiple shadow layers for depth
                g2d.setColor(new Color(0, 0, 0, 150));
                g2d.drawString(symbol, textX + 4, textY + 4);
                g2d.setColor(new Color(0, 0, 0, 100));
                g2d.drawString(symbol, textX + 2, textY + 2);
                g2d.setColor(new Color(0, 0, 0, 50));
                g2d.drawString(symbol, textX + 1, textY + 1);
                
                // Main symbol with gradient
                GradientPaint textGradient = new GradientPaint(
                    textX, textY - fm.getAscent(), Color.WHITE,
                    textX, textY, new Color(226, 232, 240)
                );
                g2d.setPaint(textGradient);
                g2d.drawString(symbol, textX, textY);
                
                // Symbol highlight
                g2d.setColor(new Color(255, 255, 255, 180));
                g2d.drawString(symbol, textX - 1, textY - 2);
            }
        };
        logoPanel.setPreferredSize(new Dimension(120, 120));
        logoPanel.setOpaque(false);
        return logoPanel;
    }

    private JLabel createAnimatedTitle() {
        return new JLabel("SAGIP Portal") {
            private float shimmerOffset = 0f;
            private float glowIntensity = 0f;
            private Timer effectTimer;
            
            {
                effectTimer = new Timer(40, evt -> {
                    shimmerOffset += 0.04f;
                    glowIntensity += 0.06f;
                    shimmerOffset += 0.04f;
                    glowIntensity += 0.06f;
                    if (shimmerOffset > 1f) shimmerOffset = 0f;
                    if (glowIntensity > 2 * Math.PI) glowIntensity = 0f;
                    repaint();
                });
                effectTimer.start();
                setFont(new Font("Segoe UI", Font.BOLD, 36));
                setForeground(Color.WHITE);
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                String text = getText();
                FontMetrics fm = g2d.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(text)) / 2;
                int textY = fm.getAscent() + (getHeight() - fm.getHeight()) / 2;
                
                // Animated glow background
                float glow = (float)(Math.sin(glowIntensity) * 0.3f + 0.7f);
                for (int i = 0; i < 5; i++) {
                    int alpha = (int)((60 - i * 10) * glow);
                    g2d.setColor(new Color(59, 130, 246, alpha));
                    g2d.setFont(getFont());
                    g2d.drawString(text, textX - i + 2, textY - i + 2);
                    g2d.drawString(text, textX + i + 2, textY + i + 2);
                }
                
                // Multiple shadow layers for extreme depth
                g2d.setColor(new Color(0, 0, 0, 200));
                g2d.setFont(getFont());
                g2d.drawString(text, textX + 5, textY + 5);
                g2d.setColor(new Color(0, 0, 0, 150));
                g2d.drawString(text, textX + 3, textY + 3);
                g2d.setColor(new Color(0, 0, 0, 100));
                g2d.drawString(text, textX + 2, textY + 2);
                g2d.setColor(new Color(0, 0, 0, 50));
                g2d.drawString(text, textX + 1, textY + 1);
                
                // Main gradient text with enhanced colors
                LinearGradientPaint mainGradient = new LinearGradientPaint(
                    0, textY - fm.getAscent(), 0, textY,
                    new float[]{0f, 0.3f, 0.7f, 1f},
                    new Color[]{
                        new Color(255, 255, 255, 255),
                        new Color(240, 249, 255, 255),
                        new Color(219, 234, 254, 255),
                        new Color(191, 219, 254, 255)
                    }
                );
                g2d.setPaint(mainGradient);
                g2d.drawString(text, textX, textY);
                
                // Top highlight
                g2d.setColor(new Color(255, 255, 255, 180));
                g2d.drawString(text, textX, textY - 2);
            }
        };
    }

    private JLabel createAnimatedSubtitle() {
        return new JLabel("Empowering Through Financial Support") {
            private float pulseIntensity = 0f;
            private Timer pulseTimer;
            
            {
                pulseTimer = new Timer(50, evt -> {
                    pulseIntensity += 0.05f;
                    pulseIntensity += 0.05f;
                    if (pulseIntensity > 2 * Math.PI) pulseIntensity = 0f;
                    repaint();
                });
                pulseTimer.start();
                setFont(new Font("Segoe UI", Font.PLAIN, 16));
                setForeground(new Color(199, 210, 254));
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                String text = getText();
                FontMetrics fm = g2d.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(text)) / 2;
                int textY = fm.getAscent() + (getHeight() - fm.getHeight()) / 2;
                
                // Pulsing intensity
                float pulse = (float)(Math.sin(pulseIntensity) * 0.3f + 0.7f);
                
                // Enhanced rainbow gradient
                LinearGradientPaint rainbow = new LinearGradientPaint(
                    0, 0, getWidth(), 0,
                    new float[]{0f, 0.16f, 0.33f, 0.5f, 0.66f, 0.83f, 1f},
                    new Color[]{
                        new Color(147, 197, 253, (int)(255 * pulse)), // Light blue
                        new Color(196, 181, 253, (int)(255 * pulse)), // Light purple  
                        new Color(251, 207, 232, (int)(255 * pulse)), // Light pink
                        new Color(254, 215, 170, (int)(255 * pulse)), // Light orange
                        new Color(254, 240, 138, (int)(255 * pulse)), // Light yellow
                        new Color(167, 243, 208, (int)(255 * pulse)), // Light green
                        new Color(147, 197, 253, (int)(255 * pulse))  // Back to blue
                    }
                );
                g2d.setPaint(rainbow);
                g2d.setFont(getFont());
                g2d.drawString(text, textX, textY);
            }
        };
    }

    private JButton createSpectacularButton() {
        JButton button = new JButton("Login") {
            private float hoverAnimation = 0f;
            private boolean isHovered = false;
            private Timer hoverTimer;
            
            {
                hoverTimer = new Timer(20, evt -> {
                    if (isHovered && hoverAnimation < 1f) {
                        hoverAnimation += 0.08f;
                    } else if (!isHovered && hoverAnimation > 0f) {
                        hoverAnimation -= 0.08f;
                    }
                    hoverAnimation = Math.max(0f, Math.min(1f, hoverAnimation));
                    repaint();
                });
                hoverTimer.start();
                
                setPreferredSize(new Dimension(280, 45));
                setFont(new Font("Segoe UI", Font.BOLD, 15));
                setForeground(Color.WHITE);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                setFocusPainted(false);
                setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
                
                addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mouseEntered(java.awt.event.MouseEvent evt) {
                        isHovered = true;
                    }
                    public void mouseExited(java.awt.event.MouseEvent evt) {
                        isHovered = false;
                    }
                });
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                // Enhanced glow effect
                if (hoverAnimation > 0) {
                    for (int i = 0; i < 8; i++) {
                        int alpha = (int)((40 - i * 5) * hoverAnimation);
                        g2d.setColor(new Color(59, 130, 246, alpha));
                        g2d.fillRoundRect(-i, -i, getWidth() + i * 2, getHeight() + i * 2, 15 + i, 15 + i);
                    }
                }
                
                // Create animated gradient background
                float intensity = Math.max(0.7f, Math.min(1.3f, 1f + hoverAnimation * 0.3f));
                int red1 = Math.min(255, (int)(37 * intensity));
                int green1 = Math.min(255, (int)(99 * intensity));
                int blue1 = Math.min(255, (int)(235 * intensity));
                int red2 = Math.min(255, (int)(29 * intensity));
                int green2 = Math.min(255, (int)(78 * intensity));
                int blue2 = Math.min(255, (int)(216 * intensity));
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(red1, green1, blue1),
                    0, getHeight(), new Color(red2, green2, blue2)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight() - 1, 12, 12);
                
                // Animated highlight overlay
                float highlightIntensity = 30 + hoverAnimation * 20;
                g2d.setPaint(new Color(255, 255, 255, (int)highlightIntensity));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight()/2, 12, 12);
                
                // Enhanced border
                g2d.setStroke(new BasicStroke(1 + hoverAnimation));
                g2d.setColor(new Color(147, 197, 253, (int)(150 + hoverAnimation * 105)));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                
                // Draw text with enhanced effects
                FontMetrics fm = g2d.getFontMetrics();
                String text = getText();
                int textX = (getWidth() - fm.stringWidth(text)) / 2;
                int textY = (getHeight() + fm.getAscent() - 2) / 2;
                
                // Multiple shadow layers
                g2d.setColor(new Color(0, 0, 0, 100));
                g2d.drawString(text, textX + 2, textY + 2);
                g2d.setColor(new Color(0, 0, 0, 60));
                g2d.drawString(text, textX + 1, textY + 1);
                
                // Main text with subtle glow
                g2d.setColor(new Color(255, 255, 255, (int)(240 + hoverAnimation * 15)));
                g2d.drawString(text, textX, textY);
                
                // Text highlight
                g2d.setColor(new Color(255, 255, 255, (int)(120 + hoverAnimation * 80)));
                g2d.drawString(text, textX, textY - 1);
            }
        };
        
        return button;
    }

    private JButton createRegisterLink() {
        JButton registerLink = new JButton("Create an account") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2d.setFont(getFont());
                g2d.setColor(getForeground());
                FontMetrics fm = g2d.getFontMetrics();
                g2d.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    fm.getAscent() + (getHeight() - fm.getHeight()) / 2);
            }
        };
        registerLink.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        registerLink.setForeground(new Color(147, 197, 253));
        registerLink.setBorderPainted(false);
        registerLink.setContentAreaFilled(false);
        registerLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLink.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                registerLink.setForeground(Color.WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                registerLink.setForeground(new Color(147, 197, 253));
            }
        });
        return registerLink;
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField(20) {
            private boolean focused = false;
            private float focusAnimation = 0f;
            private Timer focusTimer;
            
            {
                focusTimer = new Timer(20, evt -> {
                    if (focused && focusAnimation < 1f) {
                        focusAnimation += 0.05f;
                        repaint();
                    } else if (!focused && focusAnimation > 0f) {
                        focusAnimation -= 0.05f;
                        repaint();
                    }
                });
                focusTimer.start();
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Background with subtle gradient
                GradientPaint bgGradient = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 250),
                    0, getHeight(), new Color(248, 250, 252, 250)
                );
                g2d.setPaint(bgGradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                // Animated border
                Color borderColor = focused ? 
                    new Color(59, 130, 246, (int)(255 * (0.5f + focusAnimation * 0.5f))) :
                    new Color(209, 213, 219, 180);
                g2d.setColor(borderColor);
                g2d.setStroke(new BasicStroke(focused ? 2f : 1f));
                g2d.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 12, 12);
                
                // Focus glow effect
                if (focused && focusAnimation > 0) {
                    g2d.setColor(new Color(59, 130, 246, (int)(50 * focusAnimation)));
                    g2d.setStroke(new BasicStroke(4f));
                    g2d.drawRoundRect(-1, -1, getWidth()+2, getHeight()+2, 14, 14);
                }
                
                super.paintComponent(g);
            }
            
            @Override
            protected void processFocusEvent(FocusEvent e) {
                super.processFocusEvent(e);
                focused = e.getID() == FocusEvent.FOCUS_GAINED;
            }
        };
        
        field.setPreferredSize(new Dimension(320, 45));
        field.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setOpaque(false);
        field.setBackground(new Color(255, 255, 255, 250));
        field.setForeground(new Color(17, 24, 39));
        
        // Enhanced placeholder functionality
        field.setText(placeholder);
        field.setForeground(new Color(156, 163, 175));
        
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(new Color(17, 24, 39));
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(new Color(156, 163, 175));
                }
            }
        });
        
        return field;
    }

    private JPasswordField createStyledPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField(20) {
            private boolean focused = false;
            private float focusAnimation = 0f;
            private Timer focusTimer;
            private boolean passwordVisible = false;
            private boolean eyeHovered = false;
            
            {
                focusTimer = new Timer(20, evt -> {
                    if (focused && focusAnimation < 1f) {
                        focusAnimation += 0.05f;
                        repaint();
                    } else if (!focused && focusAnimation > 0f) {
                        focusAnimation -= 0.05f;
                        repaint();
                    }
                });
                focusTimer.start();
                
                // Add mouse listener for eye icon
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent e) {
                        // Check if click is in eye icon area (right side of field)
                        int eyeAreaX = getWidth() - 35;
                        if (e.getX() >= eyeAreaX && e.getX() <= getWidth() - 10) {
                            passwordVisible = !passwordVisible;
                            if (passwordVisible) {
                                setEchoChar((char)0); // Show password
                            } else {
                                // Only set echo char if not showing placeholder
                                if (!String.valueOf(getPassword()).equals(placeholder)) {
                                    setEchoChar('●'); // Hide password
                                }
                            }
                            repaint();
                        }
                    }
                    
                    @Override
                    public void mouseMoved(java.awt.event.MouseEvent e) {
                        // Check if mouse is over eye icon area
                        int eyeAreaX = getWidth() - 35;
                        boolean wasHovered = eyeHovered;
                        eyeHovered = (e.getX() >= eyeAreaX && e.getX() <= getWidth() - 10);
                        if (wasHovered != eyeHovered) {
                            setCursor(eyeHovered ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : 
                                     Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
                            repaint();
                        }
                    }
                    
                    @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        if (eyeHovered) {
                            eyeHovered = false;
                            setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
                            repaint();
                        }
                    }
                });
                
                addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
                    @Override
                    public void mouseMoved(java.awt.event.MouseEvent e) {
                        // Check if mouse is over eye icon area
                        int eyeAreaX = getWidth() - 35;
                        boolean wasHovered = eyeHovered;
                        eyeHovered = (e.getX() >= eyeAreaX && e.getX() <= getWidth() - 10);
                        if (wasHovered != eyeHovered) {
                            setCursor(eyeHovered ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : 
                                     Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
                            repaint();
                        }
                    }
                });
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Background with subtle gradient
                GradientPaint bgGradient = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 250),
                    0, getHeight(), new Color(248, 250, 252, 250)
                );
                g2d.setPaint(bgGradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                // Animated border
                Color borderColor = focused ? 
                    new Color(59, 130, 246, (int)(255 * (0.5f + focusAnimation * 0.5f))) :
                    new Color(209, 213, 219, 180);
                g2d.setColor(borderColor);
                g2d.setStroke(new BasicStroke(focused ? 2f : 1f));
                g2d.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 12, 12);
                
                // Focus glow effect
                if (focused && focusAnimation > 0) {
                    g2d.setColor(new Color(59, 130, 246, (int)(50 * focusAnimation)));
                    g2d.setStroke(new BasicStroke(4f));
                    g2d.drawRoundRect(-1, -1, getWidth()+2, getHeight()+2, 14, 14);
                }
                
                super.paintComponent(g);
                
                // Always draw eye icon - make it visible at all times
                drawEyeIcon(g2d);
            }
            
            private void drawEyeIcon(Graphics2D g2d) {
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Set color based on hover state - much more visible colors
                Color eyeColor = eyeHovered ? 
                    new Color(37, 99, 235) : new Color(31, 41, 55); // Much darker colors for better visibility
                g2d.setColor(eyeColor);
                g2d.setStroke(new BasicStroke(2.5f)); // Even thicker stroke
                
                // Position eye icon on the right side
                int eyeX = getWidth() - 25;
                int eyeY = getHeight() / 2;
                
                // Draw a subtle background circle for better visibility
                g2d.setColor(new Color(243, 244, 246, 180)); // Light gray with transparency
                g2d.fillOval(eyeX - 12, eyeY - 8, 24, 16);
                
                // Reset to eye color
                g2d.setColor(eyeColor);
                
                if (passwordVisible) {
                    // Draw open eye
                    // Eye outline (ellipse)
                    g2d.drawArc(eyeX - 8, eyeY - 4, 16, 8, 0, 180);
                    g2d.drawArc(eyeX - 8, eyeY - 4, 16, 8, 180, 180);
                    // Pupil
                    g2d.fillOval(eyeX - 2, eyeY - 2, 4, 4);
                } else {
                    // Draw closed eye (eye with slash)
                    // Eye outline
                    g2d.drawArc(eyeX - 8, eyeY - 4, 16, 8, 0, 180);
                    g2d.drawArc(eyeX - 8, eyeY - 4, 16, 8, 180, 180);
                    // Slash through eye
                    g2d.drawLine(eyeX - 10, eyeY - 6, eyeX + 10, eyeY + 6);
                }
            }
            
            @Override
            protected void processFocusEvent(FocusEvent e) {
                super.processFocusEvent(e);
                focused = e.getID() == FocusEvent.FOCUS_GAINED;
            }
        };
        
        field.setPreferredSize(new Dimension(320, 45));
        field.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15)); // Same padding as username field
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setOpaque(false);
        field.setBackground(new Color(255, 255, 255, 250));
        field.setForeground(new Color(17, 24, 39));
        
        // Enhanced placeholder functionality
        field.setEchoChar((char)0);
        field.setText(placeholder);
        field.setForeground(new Color(156, 163, 175));
        
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (String.valueOf(field.getPassword()).equals(placeholder)) {
                    field.setText("");
                    field.setEchoChar('●');
                    field.setForeground(new Color(17, 24, 39));
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (field.getPassword().length == 0) {
                    field.setEchoChar((char)0);
                    field.setText(placeholder);
                    field.setForeground(new Color(156, 163, 175));
                }
            }
        });
        
        return field;
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        // Remove placeholder text for validation
        if (username.equals("Username")) username = "";
        if (password.equals("Password")) password = "";

        if (username.trim().isEmpty() || password.trim().isEmpty()) {
            showErrorDialog("Please enter both username and password!");
            return;
        }

        try {
            File file = new File("users.txt");
            if (!file.exists()) {
                showErrorDialog("No registered users found!");
                return;
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                boolean found = false;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    if (parts.length == 3 && parts[0].equals(username) && parts[1].equals(password)) {
                        found = true;
                        String role = parts[2].toLowerCase();
                        
                        // Simplified role handling - only admin and user
                        UserRole userRole = role.equals("admin") ? UserRole.ADMIN : UserRole.USER;
                        mainWindow.setUserRole(userRole);
                        
                        // Navigate based on role
                        if (role.equals("admin")) {
                            mainWindow.navigateTo("admin");
                        } else {
                            mainWindow.navigateTo("userdashboard");
                        }
                        break;
                    }
                }
                if (!found) {
                    showErrorDialog("Invalid username or password!");
                }
            }
        } catch (IOException e) {
            showErrorDialog("Error reading user data: " + e.getMessage());
        } catch (Exception e) {
            showErrorDialog("Login error: " + e.getMessage());
        }
    }

    private void showRegistrationDialog() {
        // Create spectacular registration dialog with matching design
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Create Account", true);
        dialog.setUndecorated(true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);
        
        // Main panel with animated background
        JPanel mainPanel = new JPanel() {
            private float animationOffset = 0f;
            private Timer animationTimer;
            
            {
                setLayout(new GridBagLayout());
                animationTimer = new Timer(50, evt -> {
                    animationOffset += 0.02f;
                    if (animationOffset > 1f) animationOffset = 0f;
                    repaint();
                });
                animationTimer.start();
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                // Enhanced animated background matching login panel
                float time = System.currentTimeMillis() * 0.001f;
                float wave1 = (float) Math.sin(time * 0.3f) * 0.1f + 0.5f;
                float wave2 = (float) Math.cos(time * 0.2f) * 0.1f + 0.5f;
                
                GradientPaint mainGradient = new GradientPaint(
                    0, 0, new Color(15, 23, 42),
                    getWidth(), getHeight(), new Color(30, 41, 59)
                );
                g2d.setPaint(mainGradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Animated overlay patterns
                GradientPaint overlay1 = new GradientPaint(
                    (int)(getWidth() * wave1), 0, new Color(59, 130, 246, 30),
                    (int)(getWidth() * (1 - wave1)), getHeight(), new Color(147, 51, 234, 20)
                );
                g2d.setPaint(overlay1);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                GradientPaint overlay2 = new GradientPaint(
                    0, (int)(getHeight() * wave2), new Color(16, 185, 129, 25),
                    getWidth(), (int)(getHeight() * (1 - wave2)), new Color(59, 130, 246, 15)
                );
                g2d.setPaint(overlay2);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        
        // Content panel with glassmorphism effect
        JPanel contentPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                // Glassmorphism background
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(29, 78, 216, 190),
                    0, getHeight(), new Color(30, 64, 175, 170)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                
                // Secondary overlay
                GradientPaint diagonalGradient = new GradientPaint(
                    0, 0, new Color(59, 130, 246, 40),
                    getWidth(), getHeight(), new Color(147, 51, 234, 60)
                );
                g2d.setPaint(diagonalGradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                
                // Enhanced border with glow
                g2d.setStroke(new BasicStroke(2f));
                g2d.setColor(new Color(147, 197, 253, 120));
                g2d.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 25, 25);
                
                // Outer glow
                g2d.setStroke(new BasicStroke(1f));
                g2d.setColor(new Color(59, 130, 246, 60));
                g2d.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 25, 25);
            }
        };
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        contentPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Spectacular title
        JLabel titleLabel = new JLabel("Create Account") {
            private float shimmerOffset = 0f;
            private Timer shimmerTimer;
            
            {
                shimmerTimer = new Timer(60, evt -> {
                    shimmerOffset += 0.03f;
                    if (shimmerOffset > 1f) shimmerOffset = 0f;
                    repaint();
                });
                shimmerTimer.start();
                setFont(new Font("Segoe UI", Font.BOLD, 28));
                setForeground(Color.WHITE);
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                
                String text = getText();
                FontMetrics fm = g2d.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(text)) / 2;
                int textY = fm.getAscent() + (getHeight() - fm.getHeight()) / 2;
                
                // Multiple shadow layers
                g2d.setColor(new Color(0, 0, 0, 150));
                g2d.setFont(getFont());
                g2d.drawString(text, textX + 3, textY + 3);
                g2d.setColor(new Color(0, 0, 0, 100));
                g2d.drawString(text, textX + 2, textY + 2);
                g2d.setColor(new Color(0, 0, 0, 50));
                g2d.drawString(text, textX + 1, textY + 1);
                
                // Main gradient text
                LinearGradientPaint mainGradient = new LinearGradientPaint(
                    0, textY - fm.getAscent(), 0, textY,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{
                        new Color(255, 255, 255, 255),
                        new Color(219, 234, 254, 255),
                        new Color(191, 219, 254, 255)
                    }
                );
                g2d.setPaint(mainGradient);
                g2d.drawString(text, textX, textY);
                
                // Top highlight
                g2d.setColor(new Color(255, 255, 255, 180));
                g2d.drawString(text, textX, textY - 1);
            }
        };
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 10, 30, 10);
        contentPanel.add(titleLabel, gbc);
        
        // Subtitle
        JLabel subtitleLabel = new JLabel("Join the SAGIP Community") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                
                String text = getText();
                FontMetrics fm = g2d.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(text)) / 2;
                int textY = fm.getAscent() + (getHeight() - fm.getHeight()) / 2;
                
                // Gradient text
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(147, 197, 253),
                    getWidth(), 0, new Color(196, 181, 253)
                );
                g2d.setPaint(gradient);
                g2d.setFont(getFont());
                g2d.drawString(text, textX, textY);
            }
        };
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(199, 210, 254));
        
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 10, 25, 10);
        contentPanel.add(subtitleLabel, gbc);

        // Create styled input fields
        regUsernameField = createStyledTextField("Username");
        regPasswordField = createStyledPasswordField("Password");
        confirmPasswordField = createStyledPasswordField("Confirm Password");

        gbc.gridwidth = 1;
        gbc.insets = new Insets(5, 10, 5, 10);
        
        gbc.gridy = 2;
        contentPanel.add(regUsernameField, gbc);

        gbc.gridy = 3;
        contentPanel.add(regPasswordField, gbc);

        gbc.gridy = 4;
        contentPanel.add(confirmPasswordField, gbc);

        // Spectacular register button
        JButton registerButton = createSpectacularButton();
        registerButton.setText("Create Account");
    registerButton.addActionListener(e -> handleRegistration(dialog));
        
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(25, 10, 15, 10);
        contentPanel.add(registerButton, gbc);
        
        // Cancel link
        JButton cancelLink = new JButton("Cancel") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2d.setFont(getFont());
                g2d.setColor(getForeground());
                FontMetrics fm = g2d.getFontMetrics();
                g2d.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    fm.getAscent() + (getHeight() - fm.getHeight()) / 2);
            }
        };
        cancelLink.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cancelLink.setForeground(new Color(147, 197, 253));
        cancelLink.setBorderPainted(false);
        cancelLink.setContentAreaFilled(false);
        cancelLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelLink.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                cancelLink.setForeground(Color.WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                cancelLink.setForeground(new Color(147, 197, 253));
            }
        });
    cancelLink.addActionListener(e -> dialog.dispose());
        
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 10, 10, 10);
        contentPanel.add(cancelLink, gbc);
        
        // Close button (X)
        JButton closeButton = new JButton("×") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isRollover()) {
                    g2d.setColor(new Color(220, 38, 38, 100));
                    g2d.fillOval(0, 0, getWidth(), getHeight());
                }
                
                g2d.setColor(Color.WHITE);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                g2d.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    fm.getAscent() + (getHeight() - fm.getHeight()) / 2);
            }
        };
        closeButton.setFont(new Font("Segoe UI", Font.BOLD, 20));
        closeButton.setPreferredSize(new Dimension(30, 30));
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    closeButton.addActionListener(e -> dialog.dispose());
        
        // Position close button
        mainPanel.add(contentPanel, new GridBagConstraints());
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(closeButton, BorderLayout.EAST);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        
        dialog.setLayout(new BorderLayout());
        dialog.add(topPanel, BorderLayout.NORTH);
        dialog.add(mainPanel, BorderLayout.CENTER);
        
        dialog.setVisible(true);
    }

    private void handleRegistration(JDialog dialog) {
        String username = regUsernameField.getText().trim();
        String password = new String(regPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        // Remove placeholder text for validation
        if (username.equals("Username")) username = "";
        if (password.equals("Password")) password = "";
        if (confirmPassword.equals("Confirm Password")) confirmPassword = "";

        if (username.isEmpty() || password.isEmpty()) {
            showSpectacularErrorDialog("Username and password cannot be empty!");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showSpectacularErrorDialog("Passwords do not match!");
            return;
        }

        try {
            File file = new File("users.txt");
            
            // Check if user already exists
            if (file.exists()) {
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String[] parts = line.split("\\|");
                        if (parts.length > 0 && parts[0].equals(username)) {
                            showSpectacularErrorDialog("Username already exists!");
                            return;
                        }
                    }
                }
            }

            // Add new user with default "user" role
            try (PrintWriter writer = new PrintWriter(new FileWriter(file, true))) {
                writer.println(username + "|" + password + "|user");
            }

            showSpectacularInfoDialog("Registration successful!\nWelcome to SAGIP Portal!");
            dialog.dispose();
        } catch (IOException e) {
            showSpectacularErrorDialog("Error saving user data: " + e.getMessage());
        }
    }

    private void showErrorDialog(String message) {
        showSpectacularErrorDialog(message);
    }
    
    private void showSpectacularErrorDialog(String message) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Error", true);
        dialog.setUndecorated(true);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Error gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(220, 38, 38, 230),
                    0, getHeight(), new Color(153, 27, 27, 200)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                // Border
                g2d.setStroke(new BasicStroke(2f));
                g2d.setColor(new Color(248, 113, 113, 150));
                g2d.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 15, 15);
            }
        };
        
        JLabel messageLabel = new JLabel("<html><div style='text-align: center;'>" + message + "</div></html>");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageLabel.setForeground(Color.WHITE);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        messageLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JButton okButton = new JButton("OK") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 200),
                    0, getHeight(), new Color(229, 231, 235, 180)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                
                g2d.setColor(new Color(55, 65, 81));
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                g2d.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    fm.getAscent() + (getHeight() - fm.getHeight()) / 2);
            }
        };
        okButton.setPreferredSize(new Dimension(80, 35));
        okButton.setBorderPainted(false);
        okButton.setContentAreaFilled(false);
        okButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    okButton.addActionListener(evt -> dialog.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setOpaque(false);
        buttonPanel.add(okButton);
        
        mainPanel.add(messageLabel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void showSpectacularInfoDialog(String message) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Success", true);
        dialog.setUndecorated(true);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Success gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(34, 197, 94, 230),
                    0, getHeight(), new Color(21, 128, 61, 200)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                // Border
                g2d.setStroke(new BasicStroke(2f));
                g2d.setColor(new Color(134, 239, 172, 150));
                g2d.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 15, 15);
            }
        };
        
        JLabel messageLabel = new JLabel("<html><div style='text-align: center;'>" + message + "</div></html>");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageLabel.setForeground(Color.WHITE);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        messageLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JButton okButton = new JButton("OK") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 200),
                    0, getHeight(), new Color(229, 231, 235, 180)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                
                g2d.setColor(new Color(55, 65, 81));
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                g2d.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    fm.getAscent() + (getHeight() - fm.getHeight()) / 2);
            }
        };
        okButton.setPreferredSize(new Dimension(80, 35));
        okButton.setBorderPainted(false);
        okButton.setContentAreaFilled(false);
        okButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    okButton.addActionListener(e -> dialog.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setOpaque(false);
        buttonPanel.add(okButton);
        
        mainPanel.add(messageLabel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
}
