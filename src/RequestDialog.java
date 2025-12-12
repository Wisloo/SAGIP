import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class RequestDialog extends JDialog {
    private final MainWindow mainWindow;
    private final Request request;

    public RequestDialog(Request request, MainWindow mainWindow) {
        super((Frame) SwingUtilities.getWindowAncestor(mainWindow), "Request Details", true);
        this.request = request;
        this.mainWindow = mainWindow;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(30, 41, 59));
        
        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(30, 41, 59));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Details panel
        JPanel detailsPanel = new JPanel(new GridLayout(0, 2, 15, 10));
        detailsPanel.setBackground(new Color(30, 41, 59));
        detailsPanel.setBorder(createSectionBorder("Request Details"));

        // Add details
        addDetailRow(detailsPanel, "Request ID:", request.getId());
        addDetailRow(detailsPanel, "Name:", request.getName());
        addDetailRow(detailsPanel, "Email:", request.getEmail());
        addDetailRow(detailsPanel, "Amount:", String.format("₱%,.2f", request.getAmount()));
        addDetailRow(detailsPanel, "Status:", request.getStatus());
        addDetailRow(detailsPanel, "Date:", request.getSubmissionDate().toString());

        mainPanel.add(detailsPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(new Color(30, 41, 59));

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);

        mainPanel.add(buttonPanel);

        add(mainPanel);
        pack();
        setMinimumSize(new Dimension(500, getHeight()));
    }

    private void addDetailRow(JPanel panel, String label, String value) {
        JLabel labelComponent = new JLabel(label);
        labelComponent.setForeground(Color.WHITE);
        labelComponent.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JLabel valueComponent = new JLabel(value);
        valueComponent.setForeground(new Color(203, 213, 225));
        valueComponent.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        panel.add(labelComponent);
        panel.add(valueComponent);
    }

    private Border createSectionBorder(String title) {
        return BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105)),
            title,
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14),
            Color.WHITE
        );
    }
}