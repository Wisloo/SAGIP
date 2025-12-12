import java.io.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.time.LocalDate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DataManager {
    private static final String REQUESTS_FILE = "requests.txt";
    private static DataManager instance;
    private List<Request> requests;

    private DataManager() {
        requests = new ArrayList<>();
        loadRequestsFromFile();
    }

    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    private void loadRequestsFromFile() {
        File requestsFile = new File(REQUESTS_FILE);
        requests = new ArrayList<>();
        
        if (!requestsFile.exists()) {
            System.out.println("Requests file does not exist: " + REQUESTS_FILE);
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(requestsFile))) {
            String line;
            while ((line = reader.readLine()) != null && !line.trim().isEmpty()) {
                try {
                    String[] mainAndDocs = line.split("\\|", 2); // Split only into 2 parts
                    String[] parts = mainAndDocs[0].split(",");
                    
                    if (parts.length >= 12) {
                        Request request = new Request(
                            parts[0].trim(),  // id
                            parts[1].trim(),  // name
                            parts[2].trim(),  // email
                            parts[3].trim(),  // address
                            "",               // occupation (not stored in data, use empty string)
                            Double.parseDouble(parts[5].trim()),  // monthlyIncome
                            Integer.parseInt(parts[6].trim()),    // dependents
                            Double.parseDouble(parts[7].trim()),  // amount
                            parts[8].trim(),  // status
                            LocalDate.parse(parts[9].trim()),  // date
                            parts[10].trim(), // statusUpdateDate
                            parts[11].trim()  // purpose
                        );
                        
                        // Set the contact field separately since it's in parts[4]
                        String contactInfo = parts[4].trim();
                        request.setContact(contactInfo);

                        // Load documents if they exist
                        if (mainAndDocs.length > 1) {
                            String[] documents = mainAndDocs[1].split(";");
                            for (String doc : documents) {
                                if (!doc.trim().isEmpty()) {
                                    // Split on first colon only to handle Windows paths like C:\
                                    String[] docParts = doc.split(":", 2);
                                    if (docParts.length == 2) {
                                        String docType = docParts[0].trim();
                                        String docPath = docParts[1].trim();
                                        request.addDocument(docType, docPath);
                                    }
                                }
                            }
                        }
                        requests.add(request);
                    }
                } catch (Exception e) {
                    System.err.println("Error parsing line: " + line);
                    e.printStackTrace();
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading requests file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Public method to get requests
    public List<Request> getRequests() {
        return new ArrayList<>(requests);
    }

    public void saveRequest(Request request) {
        try {
            // Format request data with all fields
            StringBuilder requestData = new StringBuilder();
            requestData.append(request.getId()).append(",")
                      .append(request.getName()).append(",")
                      .append(request.getEmail()).append(",")
                      .append(request.getAddress()).append(",")
                      .append(request.getContact()).append(",")
                      .append(request.getMonthlyIncome()).append(",")
                      .append(request.getDependents()).append(",")
                      .append(request.getAmount()).append(",")
                      .append(request.getStatus()).append(",")
                      .append(request.getSubmissionDate()).append(",")
                      .append(request.getStatusUpdateDate()).append(",")
                      .append(request.getPurpose().replace(",", ";"));

            // Add document data if present
            Map<String, String> documents = request.getDocuments();
            if (documents != null && !documents.isEmpty()) {
                requestData.append("|");
                for (Map.Entry<String, String> doc : documents.entrySet()) {
                    requestData.append(doc.getKey())
                             .append(":")
                             .append(doc.getValue())
                             .append(";");
                }
            }

            // Write to file with proper line ending
            try (FileWriter fw = new FileWriter(REQUESTS_FILE, true);
                 BufferedWriter writer = new BufferedWriter(fw);
                 PrintWriter out = new PrintWriter(writer)) {
                out.println(requestData.toString());
            }

            // Add to in-memory list
            requests.add(request);
            
            System.out.println("Request saved successfully to: " + REQUESTS_FILE);
            
        } catch (IOException e) {
            System.err.println("Error saving request: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void updateRequestStatus(String requestId, String newStatus) {
        for (Request request : requests) {
            if (request.getId().equals(requestId)) {
                request.setStatus(newStatus);
                // Add current date and time
                LocalDateTime now = LocalDateTime.now();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                String dateTime = now.format(formatter);
                request.setStatusUpdateDate(dateTime);
                saveRequests();
                break;
            }
        }
    }

    private void saveRequests() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(REQUESTS_FILE))) {
            for (Request request : requests) {
                StringBuilder requestData = new StringBuilder();
                requestData.append(request.getId()).append(",")
                          .append(request.getName()).append(",")
                          .append(request.getEmail()).append(",")
                          .append(request.getAddress()).append(",")
                          .append(request.getContact()).append(",")
                          .append(request.getMonthlyIncome()).append(",")
                          .append(request.getDependents()).append(",")
                          .append(request.getAmount()).append(",")
                          .append(request.getStatus()).append(",")
                          .append(request.getSubmissionDate()).append(",")
                          .append(request.getStatusUpdateDate()).append(",")
                          .append(request.getPurpose().replace(",", ";"));

                // Add document data if present
                Map<String, String> documents = request.getDocuments();
                if (documents != null && !documents.isEmpty()) {
                    requestData.append("|");
                    for (Map.Entry<String, String> doc : documents.entrySet()) {
                        requestData.append(doc.getKey())
                                 .append(":")
                                 .append(doc.getValue())
                                 .append(";");
                    }
                }
                writer.println(requestData.toString());
            }
            System.out.println("All requests saved successfully to: " + REQUESTS_FILE);
        } catch (IOException e) {
            System.err.println("Error saving requests: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public String getDataFilePath() {
        return new File(REQUESTS_FILE).getAbsolutePath();
    }

    public Request getRequestById(String requestId) {
        for (Request request : requests) {
            if (request.getId().equals(requestId)) {
                return request;
            }
        }
        return null;
    }

    // Add a method to force reload data from file
    public void reloadData() {
        requests.clear();
        loadRequestsFromFile();
    }
}