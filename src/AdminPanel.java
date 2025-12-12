import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import java.awt.*;
import java.awt.event.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.time.LocalDate;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.TreeMap;
import java.util.Collections;
import java.io.File;
import java.io.IOException;
import javax.swing.filechooser.FileNameExtensionFilter;

public class AdminPanel extends JPanel {
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    
    private final JLabel pendingLabel;
    private final JLabel approvedTodayLabel;
    private final JLabel rejectedTodayLabel;
    private final JLabel totalLabel;
    private String currentRequestId;
    private final MainWindow mainWindow;

    // Modern color constants matching UserDashboard
    private static final Color PRIMARY_COLOR = new Color(37, 99, 235);       // Rich blue
    private static final Color SECONDARY_COLOR = new Color(51, 65, 85);      // Secondary gray
    private static final Color ACCENT_COLOR = new Color(99, 102, 241);       // Indigo
    private static final Color SUCCESS_COLOR = new Color(34, 197, 94);       // Emerald green
    private static final Color WARNING_COLOR = new Color(245, 158, 11);      // Amber
    private static final Color DANGER_COLOR = new Color(239, 68, 68);        // Red
    private static final Color DARK_BG = new Color(17, 24, 39);             // Dark background
    private static final Color CARD_BG = new Color(31, 41, 55);             // Card background
    private static final Color TEXT_PRIMARY = new Color(243, 244, 246);     // Light text
    private static final Color TEXT_SECONDARY = new Color(156, 163, 175);   // Subtle text
    private static final Color BORDER_COLOR = new Color(75, 85, 99);        // Border color

    private static AdminPanel instance;
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 28);
    private final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    private final Font REGULAR_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font STATS_FONT = new Font("Segoe UI", Font.BOLD, 36);

    // Change all List declarations to explicitly use java.util.List
    private java.util.List<Request> requests;
    
    // Add these at the class level, after the existing field declarations
    private Map<String, String> uploadedDocuments = new HashMap<>();
    private final String[] REQUIRED_DOCUMENTS = {
        "Valid Government ID",
        "Barangay Certificate", 
        "Certificate of Indigency",
        "Latest Proof of Income/Payslip",
        "Sworn Statement of No Income",
        "Photos of Current Living Condition"
    };

    // Keep only one constructor
    public AdminPanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        
        // Initialize labels with modern large stats font
        pendingLabel = createStatsLabel("3", STATS_FONT);
        approvedTodayLabel = createStatsLabel("1", STATS_FONT);
        rejectedTodayLabel = createStatsLabel("1", STATS_FONT);
        totalLabel = createStatsLabel("5", STATS_FONT);
        
        initializeUI();
        loadApplicationData(); // Add this line
    }

    // Keep only one createStatsLabel method
    private JLabel createStatsLabel(String initialValue, Font font) {
        JLabel label = new JLabel(initialValue, SwingConstants.CENTER);
        label.setFont(font);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    // Keep only one initializeUI method
    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(DARK_BG);
        
        // Create gradient background effect
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, DARK_BG,
                    0, getHeight(), new Color(30, 41, 59)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Draw subtle grid
                g2d.setColor(new Color(255, 255, 255, 8));
                int gridSize = 40;
                for (int x = 0; x < getWidth(); x += gridSize) {
                    g2d.drawLine(x, 0, x, getHeight());
                }
                for (int y = 0; y < getHeight(); y += gridSize) {
                    g2d.drawLine(0, y, getWidth(), y);
                }
            }
        };
        backgroundPanel.setLayout(new BorderLayout());
        
        // Add modern header with glass effect
        backgroundPanel.add(createModernHeaderPanel(), BorderLayout.NORTH);
        
        // Main content panel with enhanced styling
        JPanel contentPanel = new JPanel(new BorderLayout(0, 20));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 25, 25));

        // Modern applications panel
        contentPanel.add(createModernApplicationsPanel(), BorderLayout.CENTER);
        
        backgroundPanel.add(contentPanel, BorderLayout.CENTER);
        add(backgroundPanel, BorderLayout.CENTER);

        // Set up search functionality
        setupSearchListener();
        
        // Load initial data
        loadApplicationData();
    }

    private JPanel createModernHeaderPanel() {
        JPanel headerWrapper = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Solid background
                g2d.setColor(new Color(31, 41, 55));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                // Solid border
                g2d.setColor(new Color(75, 85, 99));
                g2d.setStroke(new BasicStroke(1f));
                g2d.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
            }
        };
        headerWrapper.setLayout(new BorderLayout());
        headerWrapper.setOpaque(false);
        headerWrapper.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Top section with title and controls
        JPanel topSection = new JPanel(new BorderLayout());
        topSection.setOpaque(false);

        // Left side with title and subtitle
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("Admin Dashboard");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Financial Aid Management System");
        subtitleLabel.setFont(REGULAR_FONT);
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitleLabel);
        
        topSection.add(titlePanel, BorderLayout.WEST);

        // Right side with action buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        buttonPanel.setOpaque(false);
        
        // Timeline button
        JButton timelineButton = createModernButton("Timeline", PRIMARY_COLOR);
        timelineButton.addActionListener(e -> showTimelineDialog());
        
        // Logout button
        JButton logoutButton = createModernButton("Logout", DANGER_COLOR);
        logoutButton.addActionListener(e -> mainWindow.logout());
        
        buttonPanel.add(timelineButton);
        buttonPanel.add(logoutButton);
        
        topSection.add(buttonPanel, BorderLayout.EAST);
        headerWrapper.add(topSection, BorderLayout.NORTH);

        // Stats section with enhanced cards
        JPanel statsSection = new JPanel(new GridLayout(1, 4, 20, 0));
        statsSection.setOpaque(false);
        statsSection.setBorder(BorderFactory.createEmptyBorder(25, 0, 0, 0));
        
        statsSection.add(createEnhancedStatCard("Pending", pendingLabel, WARNING_COLOR, ""));
        statsSection.add(createEnhancedStatCard("Approved Today", approvedTodayLabel, SUCCESS_COLOR, ""));
        statsSection.add(createEnhancedStatCard("Rejected Today", rejectedTodayLabel, DANGER_COLOR, ""));
        statsSection.add(createEnhancedStatCard("Total Applications", totalLabel, ACCENT_COLOR, ""));

        headerWrapper.add(statsSection, BorderLayout.CENTER);
        
        return headerWrapper;
    }

    private JButton createModernButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(130, 38));
        
        // Add rounded corners and hover effect
        button.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2d.setColor(c.getBackground());
                g2d.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 12, 12);
                
                // Add subtle gradient
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 30),
                    0, c.getHeight(), new Color(255, 255, 255, 5)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 12, 12);
                
                super.paint(g, c);
            }
        });
        
        // Hover effects
        Color originalColor = bgColor;
        Color hoverColor = bgColor.darker();
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(originalColor);
            }
        });
        
        return button;
    }

    private JPanel createEnhancedStatCard(String title, JLabel valueLabel, Color accentColor, String emoji) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Solid background
                g2d.setColor(new Color(31, 41, 55));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                
                // Solid accent color border
                g2d.setColor(accentColor);
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 16, 16);
            }
        };
        card.setLayout(new BorderLayout(15, 15));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Only add icon panel if emoji is not empty
        if (!emoji.isEmpty()) {
            // Left side - Icon
            JPanel iconPanel = new JPanel();
            iconPanel.setOpaque(false);
            iconPanel.setLayout(new BoxLayout(iconPanel, BoxLayout.Y_AXIS));
            
            JLabel emojiLabel = new JLabel(emoji);
            emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
            emojiLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            iconPanel.add(emojiLabel);
            
            card.add(iconPanel, BorderLayout.WEST);
        }

        // Content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        
        // Value with enhanced styling - centered for cleaner look
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        valueLabel.setFont(STATS_FONT);
        valueLabel.setForeground(TEXT_PRIMARY);
        
        // Add title label if provided
        if (title != null && !title.trim().isEmpty()) {
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            titleLabel.setForeground(TEXT_SECONDARY);
            titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
            
            contentPanel.add(Box.createVerticalGlue());
            contentPanel.add(valueLabel);
            contentPanel.add(Box.createVerticalStrut(8));
            contentPanel.add(titleLabel);
            contentPanel.add(Box.createVerticalGlue());
        } else {
            // Only add the main value, no descriptive text for cleaner appearance
            contentPanel.add(Box.createVerticalGlue());
            contentPanel.add(valueLabel);
            contentPanel.add(Box.createVerticalGlue());
        }
        
        card.add(contentPanel, BorderLayout.CENTER);

        // Hover effect
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                card.repaint();
            }
        });
        
        return card;
    }

    private JPanel createModernApplicationsPanel() {
        JPanel applicationsPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Solid background
                g2d.setColor(new Color(31, 41, 55));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                // Solid border
                g2d.setColor(new Color(75, 85, 99));
                g2d.setStroke(new BasicStroke(1f));
                g2d.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
            }
        };
        applicationsPanel.setLayout(new BorderLayout(0, 20));
        applicationsPanel.setOpaque(false);
        applicationsPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Header with search and controls
        JPanel headerPanel = new JPanel(new BorderLayout(20, 0));
        headerPanel.setOpaque(false);
        
        // Left side - Title
        JLabel applicationsTitle = new JLabel("Financial Aid Applications");
        applicationsTitle.setFont(TITLE_FONT);
        applicationsTitle.setForeground(TEXT_PRIMARY);
        headerPanel.add(applicationsTitle, BorderLayout.WEST);
        
        // Right side - Search and refresh
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        controlsPanel.setOpaque(false);
        
        // Modern search field
        searchField = createModernSearchField();
        controlsPanel.add(searchField);
        
        // Refresh button
        JButton refreshButton = createModernButton("Refresh", ACCENT_COLOR);
        refreshButton.addActionListener(e -> {
            loadApplicationData();
            updateStats();
            table.repaint();
            revalidate();
            repaint();
        });
        controlsPanel.add(refreshButton);
        
        headerPanel.add(controlsPanel, BorderLayout.EAST);
        applicationsPanel.add(headerPanel, BorderLayout.NORTH);

        // Applications table with modern styling
        table = createModernApplicationsTable();
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scrollPane.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        
        // Style scrollpane background with solid color
        scrollPane.getViewport().setBackground(new Color(30, 41, 59));
        
        applicationsPanel.add(scrollPane, BorderLayout.CENTER);
        
        return applicationsPanel;
    }

    private JTextField createModernSearchField() {
        JTextField searchField = new JTextField(25) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Solid background
                g2d.setColor(new Color(30, 41, 59));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                // Border
                g2d.setColor(new Color(75, 85, 99));
                g2d.setStroke(new BasicStroke(1f));
                g2d.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                
                super.paintComponent(g);
                
                // Placeholder text
                if (getText().isEmpty() && !hasFocus()) {
                    g2d.setColor(TEXT_SECONDARY);
                    g2d.setFont(REGULAR_FONT);
                    g2d.drawString("Search applications...", 15, (getHeight() + g2d.getFontMetrics().getAscent()) / 2 - 2);
                }
            }
        };
        
        searchField.setOpaque(false);
        searchField.setFont(REGULAR_FONT);
        searchField.setForeground(TEXT_PRIMARY);
        searchField.setCaretColor(TEXT_PRIMARY);
        searchField.setBorder(BorderFactory.createEmptyBorder(12, 45, 12, 15));
        searchField.setPreferredSize(new Dimension(300, 45));
        
        return searchField;
    }

    private JTable createModernApplicationsTable() {
        String[] columns = {"ID", "Name", "Email", "Amount", "Purpose", "Status", "Actions"};
        tableModel = new DefaultTableModel(columns, 0);
        
        table = new JTable(tableModel) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Only action column is editable
            }
            
            @Override
            public String getToolTipText(MouseEvent event) {
                return null; // Disable all tooltips
            }
            
            @Override
            public void changeSelection(int rowIndex, int columnIndex, boolean toggle, boolean extend) {
                // Only change selection for action column clicks
                if (columnIndex == 6) {
                    super.changeSelection(rowIndex, columnIndex, toggle, extend);
                }
            }
        };
        
        // Enhanced table styling with solid colors
        table.setBackground(new Color(30, 41, 59));
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(51, 65, 85));
        table.setRowHeight(55);
        table.setSelectionBackground(new Color(37, 99, 235));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        
        // Disable focus traversal
        table.setFocusable(false);
        
        // Header styling with solid colors
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(15, 23, 42));
        header.setForeground(TEXT_PRIMARY);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 50));
        header.setReorderingAllowed(false); // Prevent column reordering
        header.setResizingAllowed(false); // Prevent column resizing
        
        // Custom header renderer with solid colors
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBackground(new Color(15, 23, 42));
                setForeground(TEXT_PRIMARY);
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                setHorizontalAlignment(JLabel.CENTER);
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 1, new Color(37, 99, 235)),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)
                ));
                setToolTipText(null); // Disable tooltips
                return this;
            }
        };
        
        // Apply header renderer to all columns
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        // Enhanced cell renderer with solid colors
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (isSelected) {
                    setBackground(new Color(37, 99, 235));
                } else {
                    setBackground(row % 2 == 0 ? 
                        new Color(30, 41, 59) : 
                        new Color(25, 35, 52));
                }
                
                setForeground(TEXT_PRIMARY);
                setFont(REGULAR_FONT);
                setHorizontalAlignment(JLabel.CENTER);
                setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
                setToolTipText(null); // Disable tooltips
                
                return this;
            }
        };
        
        // Apply cell renderer to most columns
        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i != 5 && i != 6) { // Skip status and actions columns
                table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
            }
        }
        
        // Enhanced status column renderer
        TableColumn statusColumn = table.getColumnModel().getColumn(5);
        statusColumn.setCellRenderer(new EnhancedStatusRenderer());

        // Enhanced action column
        TableColumn actionColumn = table.getColumnModel().getColumn(6);
        actionColumn.setCellRenderer(new EnhancedButtonRenderer());
        actionColumn.setCellEditor(new EnhancedButtonEditor(new JCheckBox()));
        actionColumn.setPreferredWidth(120);
        
        return table;
    }

    private class EnhancedStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            setHorizontalAlignment(JLabel.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            
            if (value != null) {
                String status = value.toString();
                Color bgColor;
                
                switch (status) {
                    case "Pending":
                        bgColor = WARNING_COLOR;
                        break;
                    case "Approved":
                        bgColor = SUCCESS_COLOR;
                        break;
                    case "Rejected":
                        bgColor = DANGER_COLOR;
                        break;
                    default:
                        bgColor = BORDER_COLOR;
                }
                
                setText(status);
                setBackground(bgColor);
                setForeground(Color.WHITE);
            }
            
            setOpaque(true);
            setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(8, new Color(0, 0, 0, 0)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
            
            return this;
        }
    }

    private class EnhancedButtonRenderer extends JButton implements TableCellRenderer {
        public EnhancedButtonRenderer() {
            setOpaque(true);
            setBorderPainted(false);
            setFocusPainted(false);
            setToolTipText(null); // Disable tooltips
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            String status = (String) table.getValueAt(row, 5);
            
            if (status.equals("Pending")) {
                setText("Review");
                setBackground(new Color(147, 51, 234));
            } else {
                setText("View");
                setBackground(PRIMARY_COLOR);
            }
            
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(8, getBackground()),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
            setToolTipText(null); // Ensure no tooltips
            
            return this;
        }
    }

    private class EnhancedButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean clicked;
        private int currentRow;
        private JTable table; // Store reference to the table

        public EnhancedButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            button.setToolTipText(null); // Disable tooltips
            button.addActionListener(e -> {
                clicked = true;
                fireEditingStopped();
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.table = table; // Store the table reference
            this.currentRow = row; // Store the visual row index
            String status = (String) table.getValueAt(row, 5);
            
            if (status.equals("Pending")) {
                label = "Review";
                button.setBackground(new Color(147, 51, 234));
            } else {
                label = "View";
                button.setBackground(PRIMARY_COLOR);
            }
            
            button.setText(label);
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Segoe UI", Font.BOLD, 12));
            button.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(8, button.getBackground()),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
            button.setToolTipText(null); // Ensure no tooltips
            
            clicked = false; // Reset clicked state
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (clicked && currentRow >= 0 && table != null) {
                // Convert visual row index to model row index for filtered tables
                int modelRow = table.convertRowIndexToModel(currentRow);
                String requestId = (String) tableModel.getValueAt(modelRow, 0);
                SwingUtilities.invokeLater(() -> showDetailsDialog(requestId));
            }
            clicked = false;
            return label;
        }
    }

    private void showStatusSummary(String status) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            status + " Requests Summary", true);
        dialog.setLayout(new BorderLayout());
        
        // Create table for summary with more columns
        String[] columns = {"Date", "Name", "Email", "Contact", "Amount", "Purpose"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable summaryTable = new JTable(model);
        summaryTable.setBackground(new Color(30, 41, 59));
        summaryTable.setForeground(Color.WHITE);
        summaryTable.setGridColor(new Color(51, 65, 85));
        summaryTable.setRowHeight(35);
        
        // Style header
        JTableHeader header = summaryTable.getTableHeader();
        header.setBackground(new Color(15, 23, 42));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        // Get requests with specified status
        List<Request> requests = DataManager.getInstance().getRequests();
        for (Request request : requests) {
            if (request.getStatus().equals(status)) {
                model.addRow(new Object[]{
                    request.getStatusUpdateDate(),
                    request.getName(),
                    request.getEmail(),
                    request.getContact(),
                    String.format("₱%,.2f", request.getAmount()),
                    request.getPurpose()
                });
            }
        }
        
        // Fix the scrollbar UI setup
        JScrollPane scrollPane = new JScrollPane(summaryTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(15, 23, 42));
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI()); // Fixed line
        
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void setupSearchListener() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filterTable(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filterTable(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filterTable(); }
        });
    }

    private void filterTable() {
        String searchText = searchField.getText().toLowerCase().trim();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        
        if (searchText.length() == 0) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + searchText));
        }
    }

    // Keep only this version of updateStats()
    private void updateStats() {
        int pending = 0, approvedToday = 0, rejectedToday = 0, total = 0;
        LocalDate today = LocalDate.now();
        List<Request> requests = DataManager.getInstance().getRequests();

        for (Request request : requests) {
            total++;
            switch (request.getStatus().toLowerCase()) {
                case "pending":
                    pending++;
                    break;
                case "approved":
                    // Check if status was updated today
                    if (isStatusUpdatedToday(request.getStatusUpdateDate(), today)) {
                        approvedToday++;
                    }
                    break;
                case "rejected":
                    // Check if status was updated today
                    if (isStatusUpdatedToday(request.getStatusUpdateDate(), today)) {
                        rejectedToday++;
                    }
                    break;
            }
        }

        pendingLabel.setText(String.valueOf(pending));
        approvedTodayLabel.setText(String.valueOf(approvedToday));
        rejectedTodayLabel.setText(String.valueOf(rejectedToday));
        totalLabel.setText(String.valueOf(total));
    }

    // Update table styling for better contrast
    private JTable createApplicationsTable() {
        String[] columns = {"ID", "Name", "Email", "Amount", "Purpose", "Status", "Actions"};
        tableModel = new DefaultTableModel(columns, 0);
        
        table = new JTable(tableModel);
        table.setBackground(new Color(30, 41, 59));  // Dark blue background
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(51, 65, 85));
        table.setRowHeight(45);
        
        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(30, 41, 59));  // Changed from (15, 23, 42) to match cell color
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        // Create a custom header renderer to ensure consistent colors
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBackground(new Color(30, 41, 59));  // Match the cell background color
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(51, 65, 85)),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
                ));
                return c;
            }
        };
        
        // Apply the header renderer to all columns
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        // Create a custom cell renderer for all cells
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                // Set background color for all cells
                if (isSelected) {
                    c.setBackground(new Color(51, 65, 85));  // Slightly lighter when selected
                } else {
                    c.setBackground(new Color(30, 41, 59));  // Dark blue background
                }
                
                c.setForeground(Color.WHITE);
                setHorizontalAlignment(JLabel.CENTER);
                
                // Add border and padding
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(51, 65, 85)),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
                ));
                
                return c;
            }
        };
        
        // Apply the renderer to all columns except status and actions
        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i != 5 && i != 6) { // Skip status and actions columns
                table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
            }
        }
        
        // Status column renderer
        TableColumn statusColumn = table.getColumnModel().getColumn(5);
        statusColumn.setCellRenderer(new EnhancedStatusRenderer());

        // Action column renderer and editor
        TableColumn actionColumn = table.getColumnModel().getColumn(6);
        actionColumn.setCellRenderer(new EnhancedButtonRenderer());
        actionColumn.setCellEditor(new EnhancedButtonEditor(new JCheckBox()));
        actionColumn.setPreferredWidth(100);

        // Make table cells non-editable except for action column
        table.setDefaultEditor(Object.class, null);
        
        return table; // Add return statement
    }



    private JPanel createTimelinePanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Timeline content
        JPanel timelineContent = new JPanel();
        timelineContent.setLayout(new BoxLayout(timelineContent, BoxLayout.Y_AXIS));
        
        // Group and display requests by date
        Map<String, List<Request>> requestsByDate = groupRequestsByDate();
        for (Map.Entry<String, List<Request>> entry : requestsByDate.entrySet()) {
            timelineContent.add(createTimelineEntry(entry.getKey(), entry.getValue()));
            timelineContent.add(Box.createVerticalStrut(20));
        }

        JScrollPane scrollPane = new JScrollPane(timelineContent);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }


    private void loadApplicationData() {
        tableModel.setRowCount(0); // Clear existing data
        
        // Force reload data from file
        DataManager.getInstance().reloadData();
    
        List<Request> requests = DataManager.getInstance().getRequests();
    
        for (Request request : requests) {
            tableModel.addRow(new Object[]{
                request.getId(),
                request.getName(),
                request.getEmail(),
                String.format("₱%,.2f", request.getAmount()),
                request.getPurpose(),
                request.getStatus(),
                request.getStatus().equals("Pending") ? "Review" : "View"
            });
        }
    
        updateStats();
    
        // Force table to repaint with new colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer());
        TableColumn statusColumn = table.getColumnModel().getColumn(5);
        statusColumn.setCellRenderer(new EnhancedStatusRenderer());
    
        TableColumn actionColumn = table.getColumnModel().getColumn(6);
        actionColumn.setCellRenderer(new EnhancedButtonRenderer());
        actionColumn.setCellEditor(new EnhancedButtonEditor(new JCheckBox()));
    
        table.repaint();
        revalidate();
        repaint();
    }


    private void addDetailField(JPanel panel, int row, String label, String value) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 15);

        JLabel lblField = new JLabel(label);
        lblField.setForeground(new Color(148, 163, 184));
        panel.add(lblField, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblValue = new JLabel(value);
        lblValue.setForeground(Color.WHITE);
        panel.add(lblValue, gbc);
    }





    private void showDetailsDialog(String requestId) {
        Request request = DataManager.getInstance().getRequestById(requestId);
        if (request == null) return;

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            "Review Application", true);
        dialog.setBackground(new Color(15, 23, 42));  // Darker background

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(15, 23, 42));  // Darker background
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Application Details Panel
        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setBackground(new Color(30, 41, 59));  // Darker panel background
        detailsPanel.setBorder(BorderFactory.createTitledBorder(null, "Application Details", 
            TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, 
            new Font("Segoe UI", Font.BOLD, 12), Color.WHITE));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Add details with proper styling
        addDetailRow(detailsPanel, gbc, "Name:", request.getName() != null ? request.getName() : "N/A", Color.WHITE);
        addDetailRow(detailsPanel, gbc, "Email:", request.getEmail() != null ? request.getEmail() : "N/A", Color.WHITE);
        addDetailRow(detailsPanel, gbc, "Address:", request.getAddress() != null ? request.getAddress() : "N/A", Color.WHITE);
        addDetailRow(detailsPanel, gbc, "Contact:", request.getContact() != null ? request.getContact() : "N/A", Color.WHITE);
        addDetailRow(detailsPanel, gbc, "Monthly Income:", String.format("₱%,.2f", request.getMonthlyIncome()), Color.WHITE);
        addDetailRow(detailsPanel, gbc, "Dependents:", String.valueOf(request.getDependents()), Color.WHITE);
        addDetailRow(detailsPanel, gbc, "Amount:", String.format("₱%,.2f", request.getAmount()), Color.WHITE);
        addDetailRow(detailsPanel, gbc, "Purpose:", request.getPurpose() != null ? request.getPurpose() : "N/A", Color.WHITE);
        addDetailRow(detailsPanel, gbc, "Status:", request.getStatus(), Color.WHITE);
        addDetailRow(detailsPanel, gbc, "Date Submitted:", request.getSubmissionDate().toString(), Color.WHITE);

        // Documents Panel with darker theme
        JPanel docsPanel = new JPanel(new GridBagLayout());
        docsPanel.setBackground(new Color(30, 41, 59));  // Darker panel background
        docsPanel.setBorder(BorderFactory.createTitledBorder(null, "Required Documents",
            TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
            new Font("Segoe UI", Font.BOLD, 12), Color.WHITE));

        GridBagConstraints docGbc = new GridBagConstraints();
        docGbc.anchor = GridBagConstraints.WEST;
        docGbc.insets = new Insets(5, 5, 5, 5);
        docGbc.gridx = 0;
        docGbc.gridy = 0;
        docGbc.fill = GridBagConstraints.HORIZONTAL;
        docGbc.weightx = 1.0;

        String[] requiredDocs = {
            "Valid Government ID",
            "Barangay Certificate",
            "Certificate of Indigency",
            "Latest Proof of Income/Payslip",
            "Sworn Statement of No Income",
            "Photos of Current Living Condition"
        };

        Map<String, String> documents = request.getDocuments();
        for (String docType : requiredDocs) {
            JPanel docRow = new JPanel(new BorderLayout(10, 0));
            docRow.setBackground(new Color(30, 41, 59));  // Darker panel background
            
            JLabel docLabel = new JLabel(docType);
            docLabel.setForeground(Color.WHITE);
            docRow.add(docLabel, BorderLayout.WEST);
            
            if (documents != null && documents.containsKey(docType)) {
                JButton viewButton = new JButton("View");
                viewButton.setBackground(new Color(59, 130, 246));
                viewButton.setForeground(Color.WHITE);
                viewButton.setBorderPainted(false);
                viewButton.setFocusPainted(false);
                
                final String filePath = documents.get(docType);
                viewButton.addActionListener(e -> openDocument(filePath));
                
                docRow.add(viewButton, BorderLayout.EAST);
            } else {
                JLabel statusLabel = new JLabel("Not uploaded");
                statusLabel.setForeground(new Color(239, 68, 68));  // Red color
                docRow.add(statusLabel, BorderLayout.EAST);
            }
            
            docsPanel.add(docRow, docGbc);
            docGbc.gridy++;
        }

        // Action buttons for pending requests
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(new Color(30, 41, 59));  // Darker panel background

        if ("Pending".equals(request.getStatus())) {
            JButton approveButton = new JButton("Approve");
            approveButton.setBackground(new Color(34, 197, 94));  // Green
            approveButton.setForeground(Color.WHITE);
            approveButton.setBorderPainted(false);
            
            JButton rejectButton = new JButton("Reject");
            rejectButton.setBackground(new Color(239, 68, 68));  // Red
            rejectButton.setForeground(Color.WHITE);
            rejectButton.setBorderPainted(false);
            
            approveButton.addActionListener(e -> {
                updateRequestStatus(requestId, "Approved");
                dialog.dispose();
            });
            
            rejectButton.addActionListener(e -> {
                updateRequestStatus(requestId, "Rejected");
                dialog.dispose();
            });
            
            buttonPanel.add(approveButton);
            buttonPanel.add(rejectButton);
        }

        // Combine all panels
        JPanel contentPanel = new JPanel(new BorderLayout(0, 20));
        contentPanel.setBackground(new Color(30, 41, 59));  // Darker panel background
        contentPanel.add(detailsPanel, BorderLayout.NORTH);
        contentPanel.add(docsPanel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(contentPanel);
        dialog.add(mainPanel);
        dialog.setSize(500, 700);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // Update the addDetailRow method to include text color
    private void addDetailRow(JPanel panel, GridBagConstraints gbc, String label, String value, Color textColor) {
        JLabel lblField = new JLabel(label);
        lblField.setForeground(new Color(148, 163, 184));  // Light gray for labels
        gbc.gridx = 0;
        gbc.weightx = 0.3;
        panel.add(lblField, gbc);

        JLabel lblValue = new JLabel(value);
        lblValue.setForeground(textColor);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(lblValue, gbc);

        gbc.gridy++;
    }

    private void openDocument(String filePath) {
        try {
            File file = new File(filePath);
            if (file.exists()) {
                Desktop.getDesktop().open(file);
            } else {
                JOptionPane.showMessageDialog(mainWindow,
                    "Document not found: " + filePath,
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(mainWindow,
                "Error opening document: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }



    private boolean matchesSearch(Request request, String searchText) {
        return request.getName().toLowerCase().contains(searchText) ||
               request.getEmail().toLowerCase().contains(searchText) ||
               request.getId().toLowerCase().contains(searchText) ||
               request.getStatus().toLowerCase().contains(searchText);
    }

    private Map<String, List<Request>> groupRequestsByDate() {
        Map<String, List<Request>> grouped = new TreeMap<>(Collections.reverseOrder());
        List<Request> requests = DataManager.getInstance().getRequests();
        
        for (Request request : requests) {
            // Convert LocalDate to String before using it as a key
            String date = request.getSubmissionDate().toString();
            grouped.computeIfAbsent(date, k -> new ArrayList<>()).add(request);
        }
        
        return grouped;
    }

    private void updateRequestStatus(String requestId, String newStatus) {
        DataManager.getInstance().updateRequestStatus(requestId, newStatus);
        loadApplicationData(); // Reload data
        table.repaint(); // Force repaint
        updateStats(); // Update statistics
        revalidate();
        repaint();
    }

    // Add these methods to the AdminPanel class before the closing brace

    private JButton createActionButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }



    private JPanel createTimelineEntry(String date, List<Request> requests) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(30, 41, 59));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel dateLabel = new JLabel(date);
        dateLabel.setForeground(Color.WHITE);
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(dateLabel, BorderLayout.NORTH);

        JPanel requestsPanel = new JPanel();
        requestsPanel.setLayout(new BoxLayout(requestsPanel, BoxLayout.Y_AXIS));
        requestsPanel.setBackground(new Color(30, 41, 59));

        for (Request request : requests) {
            JPanel requestEntry = new JPanel(new BorderLayout());
            requestEntry.setBackground(new Color(30, 41, 59));
            requestEntry.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
            
            JLabel requestInfo = new JLabel(String.format("%s - %s", 
                request.getName(), request.getStatus()));
            requestInfo.setForeground(Color.WHITE);
            requestEntry.add(requestInfo, BorderLayout.CENTER);
            
            requestsPanel.add(requestEntry);
            requestsPanel.add(Box.createVerticalStrut(5));
        }

        panel.add(requestsPanel, BorderLayout.CENTER);
        return panel;
    }

    private void showTimelineDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            "Request Timeline", true);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(new Color(15, 23, 42));
        
        String[] columns = {"Date", "Time", "Name", "Status", "Amount", "Purpose"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable timelineTable = new JTable(model);
        timelineTable.setBackground(new Color(30, 41, 59));
        timelineTable.setForeground(Color.WHITE);
        timelineTable.setGridColor(new Color(51, 65, 85));
        timelineTable.setRowHeight(35);
        
        // Style header with dark background and white text
        JTableHeader header = timelineTable.getTableHeader();
        header.setBackground(new Color(15, 23, 42));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        // Custom header renderer to ensure dark background
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(new Color(15, 23, 42));
                c.setForeground(Color.WHITE);
                c.setFont(new Font("Segoe UI", Font.BOLD, 12));
                setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(51, 65, 85)));
                return c;
            }
        };
        
        // Apply the header renderer to all columns
        for (int i = 0; i < timelineTable.getColumnCount(); i++) {
            timelineTable.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
        
        // Add status color renderer
        timelineTable.getColumn("Status").setCellRenderer(new EnhancedStatusRenderer());
        
        // Center align all columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        centerRenderer.setBackground(new Color(30, 41, 59));
        centerRenderer.setForeground(Color.WHITE);
        
        for (int i = 0; i < timelineTable.getColumnCount(); i++) {
            if (!timelineTable.getColumnName(i).equals("Status")) {
                timelineTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
        
        // Add data to the table
        List<Request> requests = DataManager.getInstance().getRequests();
        requests.sort((r1, r2) -> {
            String date1 = r1.getStatusUpdateDate();
            String date2 = r2.getStatusUpdateDate();
            return date2.compareTo(date1);
        });
        
        for (Request request : requests) {
            if (!request.getStatus().equals("Pending")) {
                String statusDate = request.getStatusUpdateDate();
                String date = statusDate;
                String time = "N/A";
                
                if (statusDate.contains(" ")) {
                    String[] parts = statusDate.split(" ");
                    date = parts[0];
                    time = parts[1];
                }
                
                model.addRow(new Object[]{
                    date,
                    time,
                    request.getName(),
                    request.getStatus(),
                    String.format("₱%,.2f", request.getAmount()),
                    request.getPurpose()
                });
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(timelineTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(15, 23, 42));
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // New method to create the document upload section
    private JPanel createDocumentUploadSection() {
        JPanel docsPanel = new JPanel();
        docsPanel.setLayout(new BoxLayout(docsPanel, BoxLayout.Y_AXIS));
        docsPanel.setBackground(new Color(15, 23, 42));
        docsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel docsTitle = new JLabel("Required Documents");
        docsTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        docsTitle.setForeground(new Color(226, 232, 240));
        docsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        docsPanel.add(docsTitle);
        docsPanel.add(Box.createVerticalStrut(15));

        // Document rows
        for (String docType : REQUIRED_DOCUMENTS) {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setOpaque(false);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            
            JLabel docLabel = new JLabel(docType);
            docLabel.setForeground(Color.WHITE);
            docLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            
            JPanel labelPanel = new JPanel(new BorderLayout());
            labelPanel.setOpaque(false);
            labelPanel.add(docLabel, BorderLayout.CENTER);

            JLabel statusLabel = new JLabel("Not uploaded", JLabel.RIGHT);
            statusLabel.setForeground(new Color(148, 163, 184));  // Changed color for better visibility
            statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            labelPanel.add(statusLabel, BorderLayout.EAST);
            
            JButton uploadBtn = new JButton("Upload");
            uploadBtn.setPreferredSize(new Dimension(100, 30));
            styleButton(uploadBtn, new Color(37, 99, 235), Color.WHITE);  // Changed to blue color
            
            // Add action listener to upload button
            uploadBtn.addActionListener(e -> handleFileUpload(docType, statusLabel, uploadBtn));
            
            row.add(labelPanel, BorderLayout.CENTER);
            row.add(uploadBtn, BorderLayout.EAST);
            docsPanel.add(row);
            docsPanel.add(Box.createVerticalStrut(10));
        }

        return docsPanel;
    }

    // Update the handleFileUpload method to better show upload status
    private void handleFileUpload(String docType, JLabel status, JButton button) {
        JFileChooser fileChooser = new JFileChooser();
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
            "Documents (PDF, JPG, JPEG, PNG)", "pdf", "jpg", "jpeg", "png"
        );
        fileChooser.setFileFilter(filter);
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            
            try {
                // Check file size (5MB limit)
                if (selectedFile.length() > 5 * 1024 * 1024) {
                    JOptionPane.showMessageDialog(mainWindow,
                        "File size must be less than 5MB",
                        "File Too Large",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Store the file path
                uploadedDocuments.put(docType, selectedFile.getAbsolutePath());
                
                // Update UI with file name and success color
                status.setText(selectedFile.getName());
                status.setForeground(new Color(34, 197, 94));  // Success green color
                button.setText("Change");
                button.setBackground(new Color(37, 99, 235));  // Blue color
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(mainWindow,
                    "Error uploading file: " + e.getMessage(),
                    "Upload Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Add this method to style buttons
    private void styleButton(JButton button, Color bgColor, Color fgColor) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(fgColor);
        button.setBackground(bgColor);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                button.setBackground(bgColor.darker().darker());
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
        });
    }

    // Helper method to check if status was updated today
    private boolean isStatusUpdatedToday(String statusUpdateDate, LocalDate today) {
        if (statusUpdateDate == null || statusUpdateDate.trim().isEmpty()) {
            return false;
        }
        
        try {
            // Handle both formats: "2025-06-25" and "2025-06-25 12:12:02"
            String dateOnly;
            if (statusUpdateDate.contains(" ")) {
                // Extract just the date part before the space
                dateOnly = statusUpdateDate.split(" ")[0];
            } else {
                dateOnly = statusUpdateDate;
            }
            
            LocalDate updateDate = LocalDate.parse(dateOnly);
            return updateDate.equals(today);
        } catch (Exception e) {
            System.err.println("Error parsing status update date: " + statusUpdateDate);
            return false;
        }
    }
}