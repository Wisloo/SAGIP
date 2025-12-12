import java.util.Map;

public class AidRequest {
    private String id;
    private String name;
    private String email;
    private double amount;
    private String status;
    private String submissionDate;
    private Map<String, String> documents;

    public AidRequest(String id, String name, String email, double amount, String status, String submissionDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.amount = amount;
        this.status = status;
        this.submissionDate = submissionDate;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getSubmissionDate() { return submissionDate; }
    public Map<String, String> getDocuments() { return documents; }

    // Setters
    public void setStatus(String status) { this.status = status; }
    public void setDocuments(Map<String, String> documents) { this.documents = documents; }
}