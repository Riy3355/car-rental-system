package model;
import java.io.Serializable;
import java.time.LocalDate;
public class InspectionRecord implements Serializable{
    private int recordId;
    private String vehicleId;
    private LocalDate inspectionDate;
    private String notes;
    private boolean passed;

    public InspectionRecord(int recordId, String vehicleId, LocalDate inspectionDate, String notes, boolean passed) {
        this.recordId = recordId;
        this.vehicleId = vehicleId;
        this.inspectionDate = inspectionDate;
        this.notes = notes;
        this.passed = passed;
    }

    public int getRecordId() { return recordId; }
    public void setRecordId(int recordId) { this.recordId = recordId; }
    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }
    public LocalDate getInspectionDate() { return inspectionDate; }
    public void setInspectionDate(LocalDate inspectionDate) { this.inspectionDate = inspectionDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public boolean isPassed() { return passed; }
    public void setPassed(boolean passed) { this.passed = passed; }
}

