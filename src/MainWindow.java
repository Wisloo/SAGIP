import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {
    private JPanel mainPanel;
    private JPanel loginPanel;
    private JPanel requestPanel;
    private JPanel adminPanel;
    private JPanel userDashboardPanel;
    private UserRole currentUserRole;
    private CardLayout cardLayout;  // Initialize this properly

    public MainWindow() {
        setTitle("Financial Aid Portal");
        setSize(1200, 800);
        setMinimumSize(new Dimension(800, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Add window controls
        setUndecorated(false);
        setResizable(true);
        
        // Create and initialize CardLayout
        cardLayout = new CardLayout();  // Initialize here
        mainPanel = new JPanel(cardLayout);  // Use the initialized cardLayout
        
        // Initialize user role
        currentUserRole = UserRole.NONE;
        
        // Initialize panels
        loginPanel = new LoginPanel(this);
        requestPanel = new RequestPanel(this);
        adminPanel = new AdminPanel(this);
        userDashboardPanel = new UserDashboardPanel(this);
        
        // Add panels to main panel
        mainPanel.add(loginPanel, "login");
        mainPanel.add(requestPanel, "request");
        mainPanel.add(adminPanel, "admin");
        mainPanel.add(userDashboardPanel, "userdashboard");
        
        // Add main panel to frame
        add(mainPanel);
        
        // Show login panel initially
        navigateTo("login");
        
        // Make the window visible
        setVisible(true);
    }

    public void navigateTo(String panelName) {
        cardLayout.show(mainPanel, panelName);
    }

    public void setUserRole(UserRole role) {
        this.currentUserRole = role;
    }

    public UserRole getUserRole() {
        return currentUserRole;
    }

    public void logout() {
        currentUserRole = UserRole.NONE;
        navigateTo("login");
    }
}