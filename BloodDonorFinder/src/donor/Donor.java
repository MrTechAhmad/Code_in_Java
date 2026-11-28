package donor;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;

/**
 * Donor class - inherits from Person.
 * OOP Concepts: Inheritance, Encapsulation, Method Overloading, Method Overriding,
 *               Constructor Chaining, Serializable, Static members
 */
public class Donor extends Person implements Serializable {

    private static final long serialVersionUID = 2L;

    // Valid blood groups constant
    public static final List<String> VALID_BLOOD_GROUPS =
            Arrays.asList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");

    // Static counter for total donors
    private static int totalDonors = 0;

    // Private encapsulated fields
    private String bloodGroup;
    private String healthStatus;
    private int age;
    private String gender;
    private boolean isAvailable;
    private int donorId;

    // ── Constructors with Chaining ──────────────────────────────────────────

    /** Default constructor */
    public Donor() {
        super(); // chaining to Person()
        this.isAvailable = true;
        this.healthStatus = "Healthy";
        this.donorId = ++totalDonors;
    }

    /** Partial parameterized constructor - Constructor Overloading */
    public Donor(String name, String bloodGroup) {
        this(); // chains to default
        this.name = name;
        try {
            setBloodGroup(bloodGroup);
        } catch (InvalidBloodGroupException e) {
            this.bloodGroup = "Unknown";
        }
    }

    /** Full parameterized constructor */
    public Donor(String name, String fatherName, String cnic,
                 String address, String contact,
                 String bloodGroup, String healthStatus,
                 int age, String gender) throws InvalidBloodGroupException {
        super(name, fatherName, cnic, address, contact); // chains to Person
        setBloodGroup(bloodGroup);
        this.healthStatus = healthStatus;
        this.age = age;
        this.gender = gender;
        this.isAvailable = true;
        this.donorId = ++totalDonors;
    }

    // ── Abstract method implementations ─────────────────────────────────────

    @Override
    public String getRole() {
        return "Blood Donor";
    }

    @Override
    public String getDisplayInfo() {
        return String.format("[ID:%d] %s | Blood: %s | Age: %d | Status: %s | Available: %s",
                donorId, name, bloodGroup, age, healthStatus, isAvailable ? "Yes" : "No");
    }

    // ── Method Overloading: updateHealthStatus ───────────────────────────────

    /** Update status with string only */
    public void updateHealthStatus(String status) {
        this.healthStatus = status;
    }

    /** Update status with availability flag (overloaded) */
    public void updateHealthStatus(String status, boolean available) {
        this.healthStatus = status;
        this.isAvailable = available;
    }

    /** Update status with note (overloaded) */
    public void updateHealthStatus(String status, boolean available, String note) {
        this.healthStatus = status + " - " + note;
        this.isAvailable = available;
    }

    // ── Blood Compatibility Logic ─────────────────────────────────────────────

    /**
     * Returns a list of blood groups this donor can donate to.
     * Demonstrates business logic in OOP design.
     */
    public List<String> canDonateTo() {
        switch (bloodGroup) {
            case "O-":  return Arrays.asList("A+","A-","B+","B-","AB+","AB-","O+","O-");
            case "O+":  return Arrays.asList("A+","B+","AB+","O+");
            case "A-":  return Arrays.asList("A+","A-","AB+","AB-");
            case "A+":  return Arrays.asList("A+","AB+");
            case "B-":  return Arrays.asList("B+","B-","AB+","AB-");
            case "B+":  return Arrays.asList("B+","AB+");
            case "AB-": return Arrays.asList("AB+","AB-");
            case "AB+": return Arrays.asList("AB+");
            default:    return Arrays.asList();
        }
    }

    public boolean canDonateToGroup(String targetGroup) {
        return canDonateTo().contains(targetGroup);
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) throws InvalidBloodGroupException {
        if (!VALID_BLOOD_GROUPS.contains(bloodGroup))
            throw new InvalidBloodGroupException("Invalid blood group supplied.", bloodGroup);
        this.bloodGroup = bloodGroup;
    }

    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }

    public int getAge() { return age; }
    public void setAge(int age) {
        if (age < 18 || age > 65)
            throw new IllegalArgumentException("Donor age must be between 18 and 65.");
        this.age = age;
    }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }

    public int getDonorId() { return donorId; }

    public static int getTotalDonors() { return totalDonors; }
    public static void resetTotalDonors() { totalDonors = 0; }

    // ── toString Override ────────────────────────────────────────────────────

    @Override
    public String toString() {
        return String.format("Donor[ID=%d, Name=%s, Blood=%s, Age=%d, Gender=%s, Status=%s, Available=%s]",
                donorId, name, bloodGroup, age, gender, healthStatus, isAvailable);
    }

    // ── Object array for JTable ──────────────────────────────────────────────

    public Object[] toTableRow() {
        return new Object[]{
                donorId, name, fatherName, cnicMasked(),
                bloodGroup, age, gender, contactNumber, healthStatus,
                isAvailable ? "Yes" : "No"
        };
    }

    private String cnicMasked() {
        if (identityCardNumber != null && identityCardNumber.length() >= 5)
            return identityCardNumber.substring(0, 5) + "-XXXXXXX-X";
        return "N/A";
    }
}
