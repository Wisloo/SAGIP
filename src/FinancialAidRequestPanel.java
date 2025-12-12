import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class FinancialAidRequestPanel extends JPanel {
    private final MainWindow mainWindow;
    private JTextField amountField;
    private JTextArea reasonField;

    public FinancialAidRequestPanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        
        // Create main form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Amount Field
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Amount Needed: "), gbc);
        
        gbc.gridx = 1;
        amountField = new JTextField(20);
        formPanel.add(amountField, gbc);
        
        // Reason Field
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Reason: "), gbc);
        
        gbc.gridx = 1;
        reasonField = new JTextArea(5, 20);
        reasonField.setLineWrap(true);
        reasonField.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(reasonField);
        formPanel.add(scrollPane, gbc);
        
        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton submitButton = new JButton("Submit Request");
        submitButton.addActionListener(e -> submitRequest());
        
        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> {
            if (mainWindow != null) {
                mainWindow.navigateTo("userdashboard");
            }
        });
        
        buttonPanel.add(submitButton);
        buttonPanel.add(backButton);
        
        // Add panels to main panel
        add(new JLabel("Financial Aid Request Form", SwingConstants.CENTER), BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void submitRequest() {
        String amount = amountField.getText();
        String reason = reasonField.getText();
        
        if (amount.isEmpty() || reason.isEmpty()) {
            JOptionPane.showMessageDialog(mainWindow,
                "Please fill in all fields",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Here you would normally save the request to your database
        JOptionPane.showMessageDialog(mainWindow,
            "Financial aid request submitted successfully!",
            "Success",
            JOptionPane.INFORMATION_MESSAGE);
            
        // Clear the fields
        amountField.setText("");
        reasonField.setText("");
        
        // Return to dashboard
        if (mainWindow != null) {
            mainWindow.navigateTo("userdashboard");
        }
    }
}