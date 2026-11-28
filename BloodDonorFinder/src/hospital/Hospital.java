package hospital;

import donor.Donor;
import retailer.Retailer;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Hospital class - demonstrates Composition (HAS-A Retailer).
 * OOP Concepts: Composition, Polymorphism, Method Overriding,
 *               Collections, Exception Handling
 */
public class Hospital implements Serializable {

    private static final long serialVersionUID = 4L;

    private int hospitalId;
    private String hospitalName;
    private String address;
    private String licenseNumber;
    private String contactNumber;
    private String requiredBloodGroup;
    private int requestedUnits;

    // Composition: Hospital HAS-A Retailer (owns the relationship)
    private Retailer associatedRetailer;

    // Blood request history
    private List<BloodRequest> requestHistory;

    private static int totalHospitals = 0;

    // ── Constructors ──────────────────────────────────────────────────────────

    public Hospital() {
        this.requestHistory = new ArrayList<>();
        this.hospitalId = ++totalHospitals;
    }

    public Hospital(String hospitalName, String address, String licenseNumber,
                    String contactNumber, Retailer retailer) {
        this();
        this.hospitalName = hospitalName;
        this.address = address;
        this.licenseNumber = licenseNumber;
        this.contactNumber = contactNumber;
        this.associatedRetailer = retailer;
    }

    // ── Blood Request Methods ─────────────────────────────────────────────────

    /**
     * Request blood - validates input and creates a request record.
     */
    public BloodRequest requestBlood(String bloodGroup, int units) {
        if (units <= 0)
            throw new IllegalArgumentException("Units requested must be positive.");
        if (!Donor.VALID_BLOOD_GROUPS.contains(bloodGroup))
            throw new IllegalArgumentException("Invalid blood group: " + bloodGroup);

        this.requiredBloodGroup = bloodGroup;
        this.requestedUnits = units;

        List<Donor> matched = searchMatchingDonors(bloodGroup);
        BloodRequest request = new BloodRequest(hospitalName, bloodGroup, units, matched.size());
        requestHistory.add(request);
        return request;
    }

    /**
     * Search exact match donors via associated retailer.
     */
    public List<Donor> searchMatchingDonors(String bloodGroup) {
        if (associatedRetailer == null) return new ArrayList<>();
        return associatedRetailer.searchByBloodGroup(bloodGroup);
    }

    /**
     * Search compatible donors (broader compatibility).
     */
    public List<Donor> searchCompatibleDonors(String bloodGroup) {
        if (associatedRetailer == null) return new ArrayList<>();
        return associatedRetailer.searchCompatibleDonors(bloodGroup);
    }

    /**
     * Display all available donors from retailer.
     */
    public List<Donor> getAvailableDonors() {
        if (associatedRetailer == null) return new ArrayList<>();
        return new ArrayList<>(
                associatedRetailer.getRegisteredDonors()
        );
    }

    // ── Polymorphism Demo: Overridden toString ────────────────────────────────

    @Override
    public String toString() {
        return String.format("Hospital[ID=%d, Name=%s, License=%s, Contact=%s]",
                hospitalId, hospitalName, licenseNumber, contactNumber);
    }

    public String getDisplayInfo() {
        return String.format("[Hospital ID:%d] %s | License: %s | Linked Retailer: %s",
                hospitalId, hospitalName, licenseNumber,
                associatedRetailer != null ? associatedRetailer.getName() : "None");
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public int getHospitalId() { return hospitalId; }
    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public String getRequiredBloodGroup() { return requiredBloodGroup; }
    public int getRequestedUnits() { return requestedUnits; }
    public Retailer getAssociatedRetailer() { return associatedRetailer; }
    public void setAssociatedRetailer(Retailer retailer) { this.associatedRetailer = retailer; }
    public List<BloodRequest> getRequestHistory() { return requestHistory; }
    public static int getTotalHospitals() { return totalHospitals; }

    public Object[] toTableRow() {
        return new Object[]{hospitalId, hospitalName, address, licenseNumber, contactNumber,
                associatedRetailer != null ? associatedRetailer.getName() : "None"};
    }
}
