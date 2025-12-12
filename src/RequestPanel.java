import javax.swing.*;
import java.awt.*;

public class RequestPanel extends JPanel {
    private final MainWindow mainWindow;
    private JTextField requestTitleField;
    private JTextArea requestDescriptionArea;
    private JTextField locationField;
    private JComboBox<String> aidTypeComboBox;

    public RequestPanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel titleLabel = new JLabel("Request Aid Form", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);

        // Request Title
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        add(new JLabel("Request Title:"), gbc);

        requestTitleField = new JTextField(20);
        gbc.gridx = 1;
        add(requestTitleField, gbc);

        // Aid Type
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("Aid Type:"), gbc);

        String[] aidTypes = {"Food", "Medical", "Shelter", "Clothing", "Other"};
        aidTypeComboBox = new JComboBox<>(aidTypes);
        gbc.gridx = 1;
        add(aidTypeComboBox, gbc);

        // Location
        gbc.gridx = 0;
        gbc.gridy = 3;
        add(new JLabel("Location:"), gbc);

        locationField = new JTextField(20);
        gbc.gridx = 1;
        add(locationField, gbc);

        // Description
        gbc.gridx = 0;
        gbc.gridy = 4;
        add(new JLabel("Description:"), gbc);

        requestDescriptionArea = new JTextArea(5, 20);
        requestDescriptionArea.setLineWrap(true);
        requestDescriptionArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(requestDescriptionArea);
        gbc.gridx = 1;
        add(scrollPane, gbc);

        // Submit Button
        JButton submitButton = new JButton("Submit Request");
        submitButton.addActionListener(e -> submitRequest());
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        add(submitButton, gbc);

        // Back Button
        JButton backButton = new JButton("Back to Dashboard");
        backButton.addActionListener(e -> mainWindow.navigateTo("userdashboard"));
        gbc.gridy = 6;
        add(backButton, gbc);
    }

    private void submitRequest() {
        // Validate inputs
        if (requestTitleField.getText().trim().isEmpty() ||
            locationField.getText().trim().isEmpty() ||
            requestDescriptionArea.getText().trim().isEmpty()) {
            
            JOptionPane.showMessageDialog(mainWindow,
                "Please fill in all fields",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Here you would typically save the request to a database
        // For now, just show a success message
        JOptionPane.showMessageDialog(mainWindow,
            "Request submitted successfully!",
            "Success",
            JOptionPane.INFORMATION_MESSAGE);

        // Clear the form
        clearForm();
    }

    private void clearForm() {
        requestTitleField.setText("");
        locationField.setText("");
        requestDescriptionArea.setText("");
        aidTypeComboBox.setSelectedIndex(0);
    }
}