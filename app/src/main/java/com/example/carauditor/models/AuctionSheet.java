package com.example.carauditor.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;
import com.example.carauditor.data.Converters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity(tableName = "auction_sheets")
@TypeConverters(Converters.class)
public class AuctionSheet {
    @PrimaryKey
    private int carId;

    private Map<String, String> exteriorGrades = new HashMap<>();
    private Map<String, DamageInfo> damages = new HashMap<>();
    private Map<String, String> interiorConditions = new HashMap<>();

    private String engineCondition = "A";
    private String transmissionCondition = "A";
    private String suspensionCondition = "A";
    private String brakesCondition = "A";
    private String electricalCondition = "A";

    private String specialNotes = "";
    private boolean hasAccidentHistory = false;
    private boolean hasRust = false;
    private boolean hasFloodDamage = false;
    private boolean hasRepaint = false;
    private boolean hasReplacementParts = false;

    private List<String> selectedFeatures = new ArrayList<>();
    private String overallGrade = "-";
    private String inspectorName = "";
    private String inspectionDate = "";
    private int auctionSheetNumber = 0;

    public static class DamageInfo {
        private String size;
        private String type;
        private String location;
        private boolean isRepainted;
        private String notes;
        private String photoPath;

        public DamageInfo() {
            this.size = "S";
            this.type = "царапина";
            this.location = "";
            this.isRepainted = false;
            this.notes = "";
            this.photoPath = null;
        }

        public String getSize() { return size; }
        public void setSize(String size) { this.size = size; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        public boolean isRepainted() { return isRepainted; }
        public void setRepainted(boolean repainted) { isRepainted = repainted; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
        public String getPhotoPath() { return photoPath; }
        public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
    }

    public AuctionSheet(int carId) {
        this.carId = carId;
        initializeJapaneseStructure();
    }

    private void initializeJapaneseStructure() {
        String[] parts = {"FRONT_BUMPER", "HOOD", "ROOF", "TRUNK", "FRONT_FENDER_LEFT", "FRONT_FENDER_RIGHT",
                "DOOR_FRONT_LEFT", "DOOR_FRONT_RIGHT", "DOOR_REAR_LEFT", "DOOR_REAR_RIGHT",
                "QUARTER_PANEL_LEFT", "QUARTER_PANEL_RIGHT", "REAR_BUMPER"};

        for (String part : parts) {
            exteriorGrades.put(part, "---"); // Новое стандартное значение
            damages.put(part, new DamageInfo());
        }
    }

    // Getters and Setters
    public int getCarId() { return carId; }
    public void setCarId(int carId) { this.carId = carId; }
    public Map<String, String> getExteriorGrades() { return exteriorGrades; }
    public void setExteriorGrades(Map<String, String> exteriorGrades) { this.exteriorGrades = exteriorGrades; }
    public Map<String, DamageInfo> getDamages() { return damages; }
    public void setDamages(Map<String, DamageInfo> damages) { this.damages = damages; }
    public Map<String, String> getInteriorConditions() { return interiorConditions; }
    public void setInteriorConditions(Map<String, String> interiorConditions) { this.interiorConditions = interiorConditions; }
    public String getEngineCondition() { return engineCondition; }
    public void setEngineCondition(String engineCondition) { this.engineCondition = engineCondition; }
    public String getTransmissionCondition() { return transmissionCondition; }
    public void setTransmissionCondition(String transmissionCondition) { this.transmissionCondition = transmissionCondition; }
    public String getSuspensionCondition() { return suspensionCondition; }
    public void setSuspensionCondition(String suspensionCondition) { this.suspensionCondition = suspensionCondition; }
    public String getBrakesCondition() { return brakesCondition; }
    public void setBrakesCondition(String brakesCondition) { this.brakesCondition = brakesCondition; }
    public String getElectricalCondition() { return electricalCondition; }
    public void setElectricalCondition(String electricalCondition) { this.electricalCondition = electricalCondition; }
    public String getSpecialNotes() { return specialNotes; }
    public void setSpecialNotes(String specialNotes) { this.specialNotes = specialNotes; }
    public boolean isHasAccidentHistory() { return hasAccidentHistory; }
    public void setHasAccidentHistory(boolean hasAccidentHistory) { this.hasAccidentHistory = hasAccidentHistory; }
    public boolean isHasRust() { return hasRust; }
    public void setHasRust(boolean hasRust) { this.hasRust = hasRust; }
    public boolean isHasFloodDamage() { return hasFloodDamage; }
    public void setHasFloodDamage(boolean hasFloodDamage) { this.hasFloodDamage = hasFloodDamage; }
    public boolean isHasRepaint() { return hasRepaint; }
    public void setHasRepaint(boolean hasRepaint) { this.hasRepaint = hasRepaint; }
    public boolean isHasReplacementParts() { return hasReplacementParts; }
    public void setHasReplacementParts(boolean hasReplacementParts) { this.hasReplacementParts = hasReplacementParts; }
    public List<String> getSelectedFeatures() { return selectedFeatures; }
    public void setSelectedFeatures(List<String> selectedFeatures) { this.selectedFeatures = selectedFeatures; }
    public String getOverallGrade() { return overallGrade; }
    public void setOverallGrade(String overallGrade) { this.overallGrade = overallGrade; }
    public String getInspectorName() { return inspectorName; }
    public void setInspectorName(String inspectorName) { this.inspectorName = inspectorName; }
    public String getInspectionDate() { return inspectionDate; }
    public void setInspectionDate(String inspectionDate) { this.inspectionDate = inspectionDate; }
    public int getAuctionSheetNumber() { return auctionSheetNumber; }
    public void setAuctionSheetNumber(int auctionSheetNumber) { this.auctionSheetNumber = auctionSheetNumber; }

    public String getExteriorGrade(String part) {
        return exteriorGrades.getOrDefault(part, "---");
    }

    public void setExteriorGrade(String part, String grade) {
        exteriorGrades.put(part, grade);
    }

    public DamageInfo getDamageInfo(String part) {
        if (!damages.containsKey(part)) {
            damages.put(part, new DamageInfo());
        }
        return damages.get(part);
    }
}
