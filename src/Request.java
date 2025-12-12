import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class Request {
    private String id;
    private String name;
    private String email;
    private String address;
    private String occupation;
    private double income;
    private int dependents;
    private double amount;
    private String status;
    private LocalDate submissionDate;
    private String statusUpdateDate;
    private String purpose;
    private Map<String, String> documents = new HashMap<>();  // Initialize at declaration
    private LocalDate date;  // Add this field

    // Add these new fields
    private String contactNumber;
    private double monthlyIncome;
    private double requestedAmount;
    private String contact; // Add this field
    private String statusUpdateDateTime; // Add this field

    // Update constructor to make contactNumber and monthlyIncome optional
    public Request(String id, String name, String email, String address, 
                  String occupation, double income, int dependents, 
                  double amount, String status, LocalDate submissionDate, 
                  String statusUpdateDate, String purpose) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.address = address;
        this.occupation = occupation;
        this.monthlyIncome = income;  // Use income as monthlyIncome
        this.dependents = dependents;
        this.requestedAmount = amount; // Use amount as requestedAmount
        this.status = status;
        this.submissionDate = submissionDate;
        this.statusUpdateDate = statusUpdateDate;
        this.purpose = purpose;
        this.contactNumber = ""; // Default empty contact number
        this.documents = new HashMap<>();  // Initialize the documents Map
        this.contact = ""; // Default empty contact
    }

    // Add overloaded constructor with all parameters
    public Request(String id, String name, String email, String address, 
                  String occupation, double income, int dependents, 
                  double amount, String status, LocalDate submissionDate, 
                  String statusUpdateDate, String purpose,
                  String contactNumber, double monthlyIncome) {
        this(id, name, email, address, occupation, income, dependents,
             amount, status, submissionDate, statusUpdateDate, purpose);
        this.contactNumber = contactNumber;
        this.monthlyIncome = monthlyIncome;
    }
    
    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public String getOccupation() { return occupation; }
    public double getIncome() { return income; }
    public int getDependents() { return dependents; }    public double getAmount() { return requestedAmount; }  // Return requestedAmount for consistency
    public String getStatus() { return status; }
    public LocalDate getSubmissionDate() { return submissionDate; }
    public String getStatusUpdateDate() { return statusUpdateDate; }
    public String getPurpose() { return purpose; }
    public LocalDate getDate() { return date; }  // Add this getter method

    // Add these new getter methods
    public String getContactNumber() {
        return contactNumber;
    }

    public double getMonthlyIncome() {
        return monthlyIncome;
    }

    public double getRequestedAmount() {
        return requestedAmount;
    }

    public String getContact() {
        return contact;
    }

    // Setters
    public void setStatus(String status) { this.status = status; }
    public void setStatusUpdateDate(String date) { this.statusUpdateDate = date; }
    public void setDate(LocalDate date) { this.date = date; }  // Add this setter method if needed

    // Add these setter methods if needed
    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public void setMonthlyIncome(double monthlyIncome) {
        this.monthlyIncome = monthlyIncome;
    }

    public void setRequestedAmount(double requestedAmount) {
        this.requestedAmount = requestedAmount;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    // Add this method to store both date and time
    public void setStatusUpdateDateTime(String dateTime) {
        this.statusUpdateDateTime = dateTime;
    }

    public String getStatusUpdateDateTime() {
        return this.statusUpdateDate;
    }

    // Document management methods
    public void addDocument(String docType, String filePath) {
        documents.put(docType, filePath);
    }

    public Map<String, String> getDocuments() {
        return documents;
    }

    public String getDocument(String docType) {
        return documents.get(docType);
    }

    public void removeDocument(String docType) {
        documents.remove(docType);
    }

    public boolean hasDocument(String docType) {
        return documents.containsKey(docType);
    }
}