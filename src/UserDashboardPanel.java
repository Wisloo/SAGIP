import javax.swing.plaf.basic.BasicButtonUI; 
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.border.CompoundBorder; 
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.NumberFormatter;
import java.awt.*;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.time.LocalDate;
import java.io.File;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import javax.swing.border.AbstractBorder;
import java.util.UUID;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class UserDashboardPanel extends JPanel {
    private final MainWindow mainWindow;
    private final Color PRIMARY_COLOR = new Color(37, 99, 235);     // Rich blue
    private final Color ACCENT_COLOR = new Color(99, 102, 241);     // Indigo
    private final Color DARK_BG = new Color(17, 24, 39);           // Dark background
    private final Color CARD_BG = new Color(31, 41, 55, 240);      // Semi-transparent card
    private final Color TEXT_PRIMARY = new Color(243, 244, 246);    // Light text
    private final Color TEXT_SECONDARY = new Color(156, 163, 175);  // Subtle text
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 32);
    private final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    private final Font REGULAR_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    private JTextField nameField;
    private JTextField emailField; // Add this field
    private JTextField addressField;
    private JTextField contactField;
    private JTextField monthlyIncomeField;
    private JTextField dependentsField;
    private JTextField amountField;
    private JTextArea purposeField;
    // Remove unused field

    private Map<String, String> uploadedDocuments = new HashMap<>();
    private final String[] REQUIRED_DOCUMENTS = {
        "Valid Government ID",
        "Barangay Certificate",
        "Certificate of Indigency",
        "Latest Proof of Income/Payslip",
        "Sworn Statement of No Income",
        "Photos of Current Living Condition"
    };

    private Map<String, File> uploadedFiles = new HashMap<>();
    private JLabel nameLabel;

    public UserDashboardPanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(DARK_BG);

        // Create gradient header
        JPanel header = createModernHeader();
        header.setPreferredSize(new Dimension(getWidth(), 60)); // Fixed header height
        add(header, BorderLayout.NORTH);

        // Main content with scroll capability
        JPanel mainContent = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                    RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw dark background
                g2d.setColor(DARK_BG);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // Draw subtle grid
                g2d.setColor(new Color(255, 255, 255, 15));
                int gridSize = 30;
                for (int x = 0; x < getWidth(); x += gridSize) {
                    g2d.drawLine(x, 0, x, getHeight());
                }
                for (int y = 0; y < getHeight(); y += gridSize) {
                    g2d.drawLine(0, y, getWidth(), y);
                }
            }
        };
        mainContent.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Use GridBagLayout for better resizing behavior
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.BOTH;  // Changed to BOTH
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;  // Add vertical weight

        // Add cards
        gbc.gridy = 0;
        gbc.gridx = 0;
        mainContent.add(createApplicationCard(), gbc);

        // Wrap in scroll pane
        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.setBackground(new Color(18, 20, 24));
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        
        // Add to panel
        add(scrollPane, BorderLayout.CENTER);

        // Add ComponentListener for resize events
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                revalidate();
                repaint();
            }
        });
    }

    private JPanel createModernHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create glossy gradient
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(32, 36, 44),
                    0, getHeight(), new Color(24, 28, 34)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Financial Aid Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(236, 240, 244));
        header.add(titleLabel, BorderLayout.WEST);

        JButton logoutButton = new JButton("Logout");
        styleModernButton(logoutButton);
        logoutButton.setPreferredSize(new Dimension(120, 40));
        logoutButton.addActionListener(e -> mainWindow.logout());
        header.add(logoutButton, BorderLayout.EAST);

        return header;
    }

    private JPanel createStatusCard() {
        JPanel card = createCard("Current Status");
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 15, 5, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Add status information
        addRow(card, gbc, 0, "Application Status:", "Under Review");
        addRow(card, gbc, 1, "Aid Type:", "Financial Aid");
        addRow(card, gbc, 2, "Requested Amount:", "₱50,000.00");
        addRow(card, gbc, 3, "Submission Date:", "May 28, 2025");

        return card;
    }

    private JPanel createApplicationCard() {
        JPanel card = createCard("");
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(30, 30, 30, 30);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        // Create decorative icon
        JPanel iconPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Create circular gradient background
                RadialGradientPaint gradient = new RadialGradientPaint(
                    new Point(50, 50),
                    80,
                    new float[]{0.0f, 1.0f},
                    new Color[]{ACCENT_COLOR, PRIMARY_COLOR}
                );
                g2d.setPaint(gradient);
                g2d.fillOval(10, 10, 80, 80);

                // Draw peso symbol
                g2d.setColor(TEXT_PRIMARY);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 40));
                g2d.drawString("₱", 38, 65);
            }
            
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(100, 100);
            }
        };
        iconPanel.setOpaque(false);
        gbc.gridy = 0;
        card.add(iconPanel, gbc);

        // Welcome message with modern styling
        JLabel welcomeLabel = new JLabel("Welcome to SAGIP");
        welcomeLabel.setFont(HEADER_FONT);
        welcomeLabel.setForeground(TEXT_PRIMARY);
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        gbc.insets = new Insets(20, 30, 5, 30);
        card.add(welcomeLabel, gbc);

        // Subtitle with gradient effect
        JLabel subtitleLabel = new JLabel("Financial Aid Application Portal") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, 
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, ACCENT_COLOR,
                    getWidth(), 0, PRIMARY_COLOR
                );
                g2d.setPaint(gradient);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                g2d.drawString(getText(), 
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    fm.getAscent());
            }
        };
        subtitleLabel.setFont(TITLE_FONT);
        subtitleLabel.setForeground(TEXT_PRIMARY);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 30, 30, 30);
        card.add(subtitleLabel, gbc);

        // Description with modern styling
        String desc = "<html><div style='text-align: center; width: 400px; line-height: 1.5;'>" +
            "Start your financial aid application journey here. We're here to help you through every step." +
            "<br>Make sure to prepare all required documents before proceeding.</div></html>";
        JLabel descLabel = new JLabel(desc);
        descLabel.setFont(REGULAR_FONT);
        descLabel.setForeground(TEXT_SECONDARY);
        descLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 30, 40, 30);
        card.add(descLabel, gbc);

        // Modern styled button
        JButton applyButton = new JButton("Start New Application");
        applyButton.setBackground(new Color(37, 99, 235));  // Rich blue color
        applyButton.setForeground(Color.WHITE);
        applyButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        applyButton.setBorderPainted(false);
        applyButton.setFocusPainted(false);
        applyButton.setPreferredSize(new Dimension(250, 40));

        // Add this line to make the button work:
        applyButton.addActionListener(e -> showApplicationForm());

        // Add hover effect
        applyButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                applyButton.setBackground(new Color(29, 78, 216));  // Darker blue
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                applyButton.setBackground(new Color(37, 99, 235));  // Back to original blue
            }
        });

        // Create a panel to hold the button with fixed position
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(applyButton);

        // Add constraints to prevent movement
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Add the button panel to your main panel
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 30, 30, 30);
        card.add(buttonPanel, gbc);

        // Add animated hover effect
        applyButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                applyButton.setBackground(ACCENT_COLOR);
                Timer timer = new Timer(50, e -> {
                    if (applyButton.getSize().width < 270) {
                        applyButton.setPreferredSize(
                            new Dimension(applyButton.getWidth() + 2, 50)
                        );
                        applyButton.revalidate();
                    }
                });
                timer.setRepeats(true);
                timer.start();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                applyButton.setBackground(PRIMARY_COLOR);
                Timer timer = new Timer(50, e -> {
                    if (applyButton.getSize().width > 250) {
                        applyButton.setPreferredSize(
                            new Dimension(applyButton.getWidth() - 2, 50)
                        );
                        applyButton.revalidate();
                    }
                });
                timer.setRepeats(true);
                timer.start();
            }
        });

        // Add subtle animation effect
        Timer pulseTimer = new Timer(2000, e -> {
            iconPanel.repaint();
        });
        pulseTimer.start();

        return card;
    }

    private JPanel createRequirementsCard() {
        JPanel card = createCard("Required Documents");
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 15, 5, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        String[] requirements = {
            "Valid Government ID",
            "Barangay Certificate",
            "Certificate of Indigency",
            "Latest Proof of Income/Payslip",
            "Sworn Statement of No Income (if unemployed)",
            "Photos of Current Living Condition"
        };

        for (int i = 0; i < requirements.length; i++) {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setOpaque(false);
            
            JLabel statusIcon = new JLabel("⭕"); // Can be changed to ✓ when uploaded
            row.add(statusIcon, BorderLayout.WEST);
            
            JLabel reqLabel = new JLabel(requirements[i]);
            reqLabel.setFont(REGULAR_FONT);
            row.add(reqLabel, BorderLayout.CENTER);
            
            JButton uploadButton = new JButton("Upload");
            styleButton(uploadButton, new Color(99, 102, 241), Color.WHITE);
            uploadButton.setPreferredSize(new Dimension(100, 30));
            row.add(uploadButton, BorderLayout.EAST);
            
            gbc.gridy = i;
            card.add(row, gbc);
        }

        return card;
    }

    private JPanel createCard(String title) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                    RenderingHints.VALUE_ANTIALIAS_ON);

                // Create glass effect background
                g2d.setColor(CARD_BG);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                // Add subtle gradient overlay
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 10),
                    0, getHeight(), new Color(255, 255, 255, 5)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };
        card.setLayout(new BorderLayout(15, 15));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        card.setOpaque(false);

        if (!title.isEmpty()) {
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(TITLE_FONT);
            titleLabel.setForeground(TEXT_PRIMARY);
            titleLabel.setBorder(new EmptyBorder(10, 15, 10, 15));
            card.add(titleLabel, BorderLayout.NORTH);
        }

        return card;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int y, String label, String value) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        
        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(REGULAR_FONT);
        row.add(labelComponent, BorderLayout.WEST);
        
        JLabel valueComponent = new JLabel(value);
        valueComponent.setFont(REGULAR_FONT);
        valueComponent.setForeground(PRIMARY_COLOR);
        row.add(valueComponent, BorderLayout.EAST);
        
        gbc.gridy = y;
        panel.add(row, gbc);
    }

    private void styleButton(JButton button, Color bgColor, Color fgColor) {
        Color blueColor = new Color(37, 99, 235);  // Rich blue color
        
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(blueColor);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add padding
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(29, 78, 216));  // Darker blue on hover
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(blueColor);
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                button.setBackground(new Color(30, 64, 175));  // Even darker when pressed
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                button.setBackground(new Color(29, 78, 216));  // Back to hover color
            }
        });
    }

    private void styleModernButton(JButton button) {
        // Modern color scheme with richer contrast
        Color buttonColor = new Color(79, 70, 229);     // Rich indigo
        Color hoverColor = new Color(67, 56, 202);      // Darker indigo for hover
        Color pressedColor = new Color(55, 48, 163);    // Darkest indigo for press
        
        button.setBackground(buttonColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setOpaque(true);
        
        // Enhanced shadow and border effect
        button.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(4, 4, 6, 4),
            new RoundedBorder(10, buttonColor)
        ));
        
        // Add glass-like effect
        button.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Paint background with indigo color
                g2d.setColor(c.getBackground());
                g2d.fillRoundRect(0, 0, c.getWidth(), c.getHeight() - 2, 10, 10);
                
                // Add subtle gradient overlay
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 40),
                    0, c.getHeight(), new Color(255, 255, 255, 0)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, c.getWidth(), c.getHeight() - 2, 10, 10);
                
                super.paint(g, c);
            }
        });
        
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Enhanced hover effects
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                    new EmptyBorder(4, 4, 6, 4),
                    new RoundedBorder(10, hoverColor)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(buttonColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                    new EmptyBorder(4, 4, 6, 4),
                    new RoundedBorder(10, buttonColor)
                ));
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                button.setBackground(pressedColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                    new EmptyBorder(5, 4, 5, 4),  // Adjust padding for pressed state
                    new RoundedBorder(10, pressedColor)
                ));
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                    new EmptyBorder(4, 4, 6, 4),
                    new RoundedBorder(10, hoverColor)
                ));
            }
        });
    }    private void showApplicationForm() {
        try {
            final JFrame applicationFrame = new JFrame("Financial Aid Application");
            applicationFrame.setLayout(new BorderLayout());

            // Set frame size and properties for proper window decorations
            applicationFrame.setSize(1200, 800);
            applicationFrame.setLocationRelativeTo(this);
            applicationFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            
            // Ensure proper window decorations are enabled (title bar with buttons)
            applicationFrame.setResizable(true);
            applicationFrame.setExtendedState(JFrame.NORMAL); // Start in normal state
            
            // Explicitly enable window decorations if they were disabled somewhere
            applicationFrame.setUndecorated(false);
            
            // Set application icon if available (optional)
            try {
                Frame parentFrame = JOptionPane.getFrameForComponent(this);
                if (parentFrame != null && parentFrame.getIconImages() != null && !parentFrame.getIconImages().isEmpty()) {
                    applicationFrame.setIconImages(parentFrame.getIconImages());
                }
            } catch (Exception ignored) {
                // Icon setting is optional, continue without it
            }

            // Create main panel with modern gradient background
            final JPanel mainPanel = new JPanel(new GridBagLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    // Create a more vibrant gradient background
                    GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(17, 24, 39),
                        0, getHeight(), new Color(29, 78, 216)
                    );
                    g2d.setPaint(gradient);
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                    
                    // Add subtle grid pattern
                    g2d.setColor(new Color(255, 255, 255, 10));
                    int spacing = 20;
                    for (int i = 0; i < getWidth(); i += spacing) {
                        g2d.drawLine(i, 0, i, getHeight());
                    }
                    for (int i = 0; i < getHeight(); i += spacing) {
                        g2d.drawLine(0, i, getWidth(), i);
                    }
                }
            };
            mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40)); // Standard padding for windowed view

            // Create two-column layout with more space
            JPanel contentPanel = new JPanel(new GridBagLayout());
            contentPanel.setOpaque(false);

            // Left column - Form fields
            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setOpaque(false);
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(8, 0, 8, 0); // Reduced horizontal insets for better alignment
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.WEST;

            // Initialize form fields with proper size
            nameField = createStyledTextField(300, 35);
            emailField = createStyledTextField(300, 35);
            addressField = createStyledTextField(300, 35);
            contactField = createStyledTextField(300, 35);
            monthlyIncomeField = createStyledTextField(300, 35);
            dependentsField = createStyledTextField(300, 35);
            amountField = createStyledTextField(300, 35);
            purposeField = createStyledTextArea();

            // Add form fields with labels outside
            addFormField(formPanel, gbc, "Full Name:", nameField);
            gbc.gridy++;
            addFormField(formPanel, gbc, "Email:", emailField);
            
            // Add email hint
            JLabel emailHint = new JLabel("If no email, just type n/a");
            emailHint.setForeground(new Color(200, 200, 200)); // Light gray
            emailHint.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            gbc.insets = new Insets(0, 5, 10, 0); // Small left indent and bottom margin
            formPanel.add(emailHint, gbc);
            gbc.insets = new Insets(5, 0, 5, 0); // Reset to default spacing
            
            gbc.gridy++;
            addFormField(formPanel, gbc, "Address:", addressField);
            gbc.gridy++;
            addFormField(formPanel, gbc, "Contact Number:", contactField);
            gbc.gridy++;
            addFormField(formPanel, gbc, "Monthly Income:", monthlyIncomeField);
            gbc.gridy++;
            addFormField(formPanel, gbc, "Number of Dependents:", dependentsField);
            gbc.gridy++;
            addFormField(formPanel, gbc, "Amount Requested:", amountField);
            gbc.gridy++;

            // Add purpose field
            JLabel purposeLabel = new JLabel("Reason for Request:");
            purposeLabel.setForeground(TEXT_PRIMARY);
            purposeLabel.setFont(REGULAR_FONT);
            formPanel.add(purposeLabel, gbc);
            
            gbc.gridy++;
            formPanel.add(purposeField, gbc);

            // Add form to the left side
            GridBagConstraints columnGbc = new GridBagConstraints();
            columnGbc.fill = GridBagConstraints.BOTH;
            columnGbc.weightx = 0.6;
            columnGbc.weighty = 1.0;
            columnGbc.insets = new Insets(15, 20, 15, 20);
            contentPanel.add(formPanel, columnGbc);

            // Right column - Documents section
            columnGbc.gridx = 1;
            columnGbc.weightx = 0.4;
            JPanel docsPanel = createDocumentUploadSection(applicationFrame);
            contentPanel.add(docsPanel, columnGbc);

            // Add content to main panel
            GridBagConstraints mainGbc = new GridBagConstraints();
            mainGbc.fill = GridBagConstraints.BOTH;
            mainGbc.weightx = 1.0;
            mainGbc.weighty = 1.0;
            mainPanel.add(contentPanel, mainGbc);

            // Add scroll pane for vertical scrolling
            JScrollPane scrollPane = new JScrollPane(mainPanel);
            scrollPane.setBorder(null);
            scrollPane.setOpaque(false);
            scrollPane.getViewport().setOpaque(false);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());

            // Create submit button
            JPanel submitPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            submitPanel.setOpaque(true);
            submitPanel.setBackground(new Color(30, 41, 59));  // Changed to blue background
            submitPanel.setBorder(new EmptyBorder(25, 0, 25, 0));

            JButton submitButton = new JButton("Submit Application");
            styleModernButton(submitButton);
            submitButton.setPreferredSize(new Dimension(250, 50));
            submitButton.addActionListener(e -> handleSubmit(applicationFrame));

            submitPanel.add(submitButton);

            // Create wrapper panel
            JPanel wrapperPanel = new JPanel(new BorderLayout());
            wrapperPanel.setOpaque(false);
            wrapperPanel.add(scrollPane, BorderLayout.CENTER);
            wrapperPanel.add(submitPanel, BorderLayout.SOUTH);

            applicationFrame.add(wrapperPanel);
            applicationFrame.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                "An error occurred while opening the application form: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
            ex.printStackTrace();
        }
    }

    private JPanel createDocumentUploadSection(Component parentWindow) {
        JPanel docsPanel = new JPanel();
        docsPanel.setLayout(new BoxLayout(docsPanel, BoxLayout.Y_AXIS));
        docsPanel.setBackground(new Color(15, 23, 42));
        docsPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 15, 15));

        // Title
        JLabel docsTitle = new JLabel("Required Documents");
        docsTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        docsTitle.setForeground(new Color(226, 232, 240));
        docsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        docsPanel.add(docsTitle);
        
        // Subtle file format guide
        JLabel formatGuide = new JLabel("Accepted formats: PDF, JPG, PNG files up to 5MB each");
        formatGuide.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        formatGuide.setForeground(new Color(148, 163, 184, 200));
        formatGuide.setAlignmentX(Component.LEFT_ALIGNMENT);
        docsPanel.add(formatGuide);
        
        docsPanel.add(Box.createVerticalStrut(15));

        // Document rows
        for (String docType : REQUIRED_DOCUMENTS) {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setOpaque(false);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50)); // Slightly taller for the guide
            
            // Create main document label
            JLabel docLabel = new JLabel(docType);
            docLabel.setForeground(Color.WHITE);
            docLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            
            // Create subtle file type guide
            JLabel fileTypeGuide = new JLabel("PDF, JPG, PNG - Max 5MB");
            fileTypeGuide.setForeground(new Color(148, 163, 184, 180)); // More subtle
            fileTypeGuide.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            
            // Stack document label and file guide
            JPanel labelStack = new JPanel();
            labelStack.setLayout(new BoxLayout(labelStack, BoxLayout.Y_AXIS));
            labelStack.setOpaque(false);
            labelStack.add(docLabel);
            labelStack.add(fileTypeGuide);
            
            JLabel statusLabel = new JLabel("Not uploaded");
            statusLabel.setForeground(new Color(148, 163, 184));
            statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            
            JButton uploadBtn = new JButton("Upload");
            uploadBtn.setPreferredSize(new Dimension(100, 30));
            styleButton(uploadBtn, new Color(79, 70, 229), Color.WHITE);
            
            // Create cancel button (initially hidden)
            JButton cancelBtn = new JButton("Cancel");
            cancelBtn.setPreferredSize(new Dimension(80, 30));
            styleButton(cancelBtn, new Color(220, 38, 127), Color.WHITE);
            cancelBtn.setVisible(false);
            
            // Add action listener to upload button
            uploadBtn.addActionListener(e -> handleFileUpload(docType, statusLabel, uploadBtn, cancelBtn, parentWindow));
            
            // Add action listener to cancel button
            cancelBtn.addActionListener(e -> handleFileCancel(docType, statusLabel, uploadBtn, cancelBtn, parentWindow));
            
            JPanel labelPanel = new JPanel(new BorderLayout());
            labelPanel.setOpaque(false);
            labelPanel.add(labelStack, BorderLayout.CENTER); // Use labelStack instead of docLabel
            labelPanel.add(statusLabel, BorderLayout.EAST);
            
            // Create button panel to hold both upload and cancel buttons
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
            buttonPanel.setOpaque(false);
            buttonPanel.add(uploadBtn);
            buttonPanel.add(cancelBtn);
            
            row.add(labelPanel, BorderLayout.CENTER);
            row.add(buttonPanel, BorderLayout.EAST);
            docsPanel.add(row);
            docsPanel.add(Box.createVerticalStrut(15)); // Slightly more space
        }

        return docsPanel;
    }

    private JPanel createDocumentUploadSection() {
        return createDocumentUploadSection(this);
    }

    private JPanel createEnhancedDocumentSection() {
        JPanel docsPanel = new JPanel(new GridBagLayout());
        docsPanel.setOpaque(false);
        docsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(75, 85, 99)),
            new EmptyBorder(0, 30, 0, 0)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Add a title for the documents section
        JLabel docsTitle = new JLabel("Required Documents");
        docsTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        docsTitle.setForeground(TEXT_PRIMARY);
        gbc.insets = new Insets(0, 5, 20, 5);
        docsPanel.add(docsTitle, gbc);

        // Add document rows
        gbc.insets = new Insets(5, 5, 5, 5);
        for (String docType : REQUIRED_DOCUMENTS) {
            JPanel docRow = createDocumentRow(docType);
            docsPanel.add(docRow, gbc);
        }

        return docsPanel;
    }

    private JTextField createStyledTextField(int width, int height) {
        JTextField field = new JTextField();
        Dimension fieldSize = new Dimension(width, height);
        field.setPreferredSize(fieldSize);
        field.setMinimumSize(fieldSize);
        field.setMaximumSize(new Dimension(width * 2, height)); // Allow some expansion but limit it
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(Color.WHITE);
        field.setBackground(new Color(30, 41, 59));
        field.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(6, new Color(71, 85, 105)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        field.setCaretColor(Color.WHITE);
        return field;
    }

    private JTextArea createStyledTextArea() {
        JTextArea area = new JTextArea(4, 20);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        area.setForeground(Color.WHITE);
        area.setBackground(new Color(30, 41, 59));
        area.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(8, new Color(71, 85, 105)),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, String label, JComponent field) {
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setForeground(Color.WHITE);
        fieldLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Save current constraints
        GridBagConstraints labelGbc = (GridBagConstraints) gbc.clone();
        labelGbc.fill = GridBagConstraints.NONE;
        labelGbc.weightx = 0.0;
        labelGbc.anchor = GridBagConstraints.WEST;
        
        panel.add(fieldLabel, labelGbc);
        
        gbc.gridy++;
        
        // Ensure field constraints for consistent sizing
        GridBagConstraints fieldGbc = (GridBagConstraints) gbc.clone();
        fieldGbc.fill = GridBagConstraints.HORIZONTAL;
        fieldGbc.weightx = 1.0;
        fieldGbc.anchor = GridBagConstraints.WEST;
        
        panel.add(field, fieldGbc);
        
        gbc.gridy++;
    }

    private JPanel createDocumentRow(String documentName) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        
        JLabel label = new JLabel(documentName);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JButton uploadButton = new JButton("Upload");
        styleButton(uploadButton, new Color(99, 102, 241), Color.WHITE);
        
        row.add(label, BorderLayout.WEST);
        row.add(uploadButton, BorderLayout.EAST);
        return row;
    }

    private void handleSubmit(JFrame applicationFrame) {
        if (validateForm(applicationFrame)) {
            try {
                LocalDate currentDate = LocalDate.now();
                
                Request request = new Request(
                    UUID.randomUUID().toString(),  // id
                    nameField.getText().trim(),    // name
                    emailField.getText().trim(),   // email
                    addressField.getText().trim(), // address
                    "",                            // occupation (empty for now)
                    Double.parseDouble(monthlyIncomeField.getText().trim()), // monthlyIncome
                    Integer.parseInt(dependentsField.getText().trim()),      // dependents
                    Double.parseDouble(amountField.getText().trim()),        // amount
                    "Pending",                     // status
                    currentDate,                   // date
                    currentDate.toString(),        // statusUpdateDate
                    purposeField.getText().trim()  // purpose
                );
                
                // Set the contact field separately
                request.setContact(contactField.getText().trim());

                // Add documents
                if (uploadedDocuments != null) {
                    for (Map.Entry<String, String> entry : uploadedDocuments.entrySet()) {
                        request.addDocument(entry.getKey(), entry.getValue());
                    }
                }

                // Save request
                DataManager
                        .getInstance().saveRequest(request);

                JOptionPane.showMessageDialog(applicationFrame,
                    "Application submitted successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                applicationFrame.dispose();
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(applicationFrame,
                    "Please enter valid numbers for Monthly Income, Dependents, and Amount",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(applicationFrame,
                    "Error submitting application: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean validateEmailFormat(String email) {
        // Allow "n/a" or "no email" as valid input
        if (email.toLowerCase().equals("n/a") || email.toLowerCase().equals("no email")) {
            return true;
        }
        
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        Pattern pattern = Pattern.compile(emailRegex);
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    private boolean validateForm(Window parentWindow) {
        // Get the email text
        String email = emailField.getText().trim();
        
        // Validate email format
        if (!validateEmailFormat(email)) {
            JOptionPane.showMessageDialog(parentWindow,
                "Please enter a valid email address or type 'n/a' if no email available",
                "Invalid Email",
                JOptionPane.ERROR_MESSAGE);
            emailField.requestFocus();
            return false;
        }

        // Check if other required fields are filled
        if (nameField.getText().trim().isEmpty() ||
            addressField.getText().trim().isEmpty() ||
            contactField.getText().trim().isEmpty() ||
            monthlyIncomeField.getText().trim().isEmpty() ||
            dependentsField.getText().trim().isEmpty() ||
            amountField.getText().trim().isEmpty() ||
            purposeField.getText().trim().isEmpty()) {
            
            JOptionPane.showMessageDialog(parentWindow,
                "Please fill in all required fields",
                "Missing Information",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validate that all required documents are uploaded
        if (!validateDocuments(parentWindow)) {
            return false;
        }

        return true;
    }

    private boolean validateDocuments(Window parentWindow) {
        if (uploadedDocuments.isEmpty()) {
            JOptionPane.showMessageDialog(parentWindow,
                "Please upload all required documents",
                "Missing Documents",
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        for (String requiredDoc : REQUIRED_DOCUMENTS) {
            if (!uploadedDocuments.containsKey(requiredDoc)) {
                JOptionPane.showMessageDialog(parentWindow,
                    "Please upload: " + requiredDoc,
                    "Missing Document",
                    JOptionPane.WARNING_MESSAGE);
                return false;
            }
        }
        return true;
    }

    private void updateUploadStatus(JButton button) {
        final JPanel rowPanel = (JPanel) button.getParent();
        Component[] components = rowPanel.getComponents();
        for (Component c : components) {
            if (c instanceof JLabel && c != rowPanel.getComponent(0)) {
                ((JLabel) c).setText("✓ Uploaded");
                ((JLabel) c).setForeground(new Color(34, 197, 94)); // Success green
                break;
            }
        }
        button.setEnabled(false);
        button.setText("Done");
    }

    private void handleFileUpload(String docType, JLabel status, JButton button, JButton cancelButton) {
        handleFileUpload(docType, status, button, cancelButton, this);
    }

    private void handleFileUpload(String docType, JLabel status, JButton button, JButton cancelButton, Component parentWindow) {
        JFileChooser fileChooser = new JFileChooser();
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
            "Documents (PDF, JPG, JPEG, PNG)", "pdf", "jpg", "jpeg", "png"
        );
        fileChooser.setFileFilter(filter);
        
        int result = fileChooser.showOpenDialog(parentWindow);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            
            try {
                // Check file size (5MB limit)
                if (selectedFile.length() > 5 * 1024 * 1024) {
                    JOptionPane.showMessageDialog(parentWindow,
                        "File size must be less than 5MB",
                        "File Too Large",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Store the file path in uploadedDocuments
                uploadedDocuments.put(docType, selectedFile.getAbsolutePath());
                
                // Update UI
                status.setText("Uploaded: " + selectedFile.getName());
                status.setForeground(new Color(34, 197, 94));
                button.setText("Change");
                cancelButton.setVisible(true); // Show cancel button
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(parentWindow,
                    "Error uploading file: " + e.getMessage(),
                    "Upload Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleFileCancel(String docType, JLabel status, JButton uploadButton, JButton cancelButton) {
        handleFileCancel(docType, status, uploadButton, cancelButton, mainWindow);
    }

    private void handleFileCancel(String docType, JLabel status, JButton uploadButton, JButton cancelButton, Component parentWindow) {
        // Show confirmation dialog using the provided parent window
        int confirm = JOptionPane.showConfirmDialog(parentWindow,
            "Are you sure you want to remove the uploaded file for " + docType + "?",
            "Confirm Cancel Upload",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            // Remove the uploaded document
            uploadedDocuments.remove(docType);
            uploadedFiles.remove(docType);
            
            // Reset UI to initial state
            status.setText("Not uploaded");
            status.setForeground(new Color(148, 163, 184));
            uploadButton.setText("Upload");
            cancelButton.setVisible(false); // Hide cancel button
        }
    }
}

