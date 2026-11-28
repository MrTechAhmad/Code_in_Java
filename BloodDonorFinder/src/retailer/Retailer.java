package retailer;

import donor.Donor;
import donor.InvalidBloodGroupException;
import donor.Person;
import donor.Searchable;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Retailer class - represents a Blood Collection Center.
 * OOP Concepts: Inheritance (extends Person), Aggregation (HAS-A List<Donor>),
 *               Interface implementation (Searchable), File Handling,
 *               Exception Handling, Method Overriding
 */
public class Retailer extends Person implements Searchable<Donor>, Serializable {

    private static final long serialVersionUID = 3L;
    private static final String FILE_PATH = "donors.dat";

    // Aggregation: Retailer HAS-A list of Donors
    private List<Donor> registeredDonors;
    private String licenseNumber;
    private int retailerId;
    private static int totalRetailers = 0;

    // ── Constructors ──────────────────────────────────────────────────────────

    public Retailer() {
        super();
        this.registeredDonors = new ArrayList<>();
        this.retailerId = ++totalRetailers;
    }

    public Retailer(String name, String fatherName, String cnic,
                    String address, String contact, String licenseNumber) {
        super(name, fatherName, cnic, address, contact);
        this.licenseNumber = licenseNumber;
        this.registeredDonors = new ArrayList<>();
        this.retailerId = ++totalRetailers;
    }

    // ── Abstract Method Implementations ──────────────────────────────────────

    @Override
    public String getRole() {
        return "Blood Collection Center";
    }

    @Override
    public String getDisplayInfo() {
        return String.format("[Retailer ID:%d] %s | License: %s | Donors: %d",
                retailerId, name, licenseNumber, registeredDonors.size());
    }

    // ── Donor Management ──────────────────────────────────────────────────────

    public boolean addDonor(Donor donor) {
        if (donor == null) throw new IllegalArgumentException("Donor cannot be null.");
        // Check for duplicate CNIC
        for (Donor d : registeredDonors) {
            if (d.getIdentityCardNumber() != null &&
                d.getIdentityCardNumber().equals(donor.getIdentityCardNumber())) {
                return false; // already registered
            }
        }
        registeredDonors.add(donor);
        saveDonorsToFile();
        return true;
    }

    public boolean removeDonor(String cnic) {
        Iterator<Donor> it = registeredDonors.iterator();
        while (it.hasNext()) {
            Donor d = it.next();
            if (cnic.equals(d.getIdentityCardNumber())) {
                it.remove();
                saveDonorsToFile();
                return true;
            }
        }
        return false;
    }

    public boolean removeDonorById(int id) {
        return registeredDonors.removeIf(d -> d.getDonorId() == id);
    }

    // ── Searchable Interface Implementations ──────────────────────────────────

    @Override
    public List<Donor> searchByBloodGroup(String bloodGroup) {
        return registeredDonors.stream()
                .filter(d -> d.getBloodGroup().equalsIgnoreCase(bloodGroup) && d.isAvailable())
                .collect(Collectors.toList());
    }

    @Override
    public Donor searchByCNIC(String cnic) {
        return registeredDonors.stream()
                .filter(d -> cnic.equals(d.getIdentityCardNumber()))
                .findFirst().orElse(null);
    }

    @Override
    public List<Donor> searchByName(String name) {
        return registeredDonors.stream()
                .filter(d -> d.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    /**
     * Search compatible donors for a required blood group.
     * Demonstrates polymorphic behavior + blood compatibility logic.
     */
    public List<Donor> searchCompatibleDonors(String requiredBloodGroup) {
        return registeredDonors.stream()
                .filter(d -> d.isAvailable() && d.canDonateToGroup(requiredBloodGroup))
                .collect(Collectors.toList());
    }

    // ── File Handling ─────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    public void loadDonorsFromFile() {
        File file = new File(FILE_PATH);
        if (!file.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (obj instanceof List) {
                registeredDonors = (List<Donor>) obj;
            }
        } catch (FileNotFoundException e) {
            System.err.println("Donor file not found. Starting fresh.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading donors: " + e.getMessage());
            registeredDonors = new ArrayList<>();
        }
    }

    public void saveDonorsToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_PATH))) {
            oos.writeObject(registeredDonors);
        } catch (IOException e) {
            System.err.println("Error saving donors: " + e.getMessage());
        }
    }

    // Export donors as readable text
    public void exportDonorsToText(String filePath) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("====== Blood Donor Registry ======");
            pw.println("Retailer: " + name + " | License: " + licenseNumber);
            pw.println("Total Donors: " + registeredDonors.size());
            pw.println("==================================");
            for (Donor d : registeredDonors) {
                pw.println(d.toString());
            }
        } catch (IOException e) {
            System.err.println("Error exporting: " + e.getMessage());
        }
    }

    // ── Statistics ────────────────────────────────────────────────────────────

    public Map<String, Integer> getBloodGroupStats() {
        Map<String, Integer> stats = new HashMap<>();
        for (Donor d : registeredDonors) {
            String bg = d.getBloodGroup();
            stats.put(bg, stats.getOrDefault(bg, 0) + 1);
        }
        return stats;
    }

    public long getAvailableDonorsCount() {
        return registeredDonors.stream().filter(Donor::isAvailable).count();
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public List<Donor> getRegisteredDonors() { return Collections.unmodifiableList(registeredDonors); }

    public int getRetailerId() { return retailerId; }
    public static int getTotalRetailers() { return totalRetailers; }

    @Override
    public String toString() {
        return String.format("Retailer[ID=%d, Name=%s, License=%s, Donors=%d]",
                retailerId, name, licenseNumber, registeredDonors.size());
    }

    public Object[] toTableRow() {
        return new Object[]{retailerId, name, fatherName, identityCardNumber,
                address, contactNumber, licenseNumber, registeredDonors.size()};
    }
}
