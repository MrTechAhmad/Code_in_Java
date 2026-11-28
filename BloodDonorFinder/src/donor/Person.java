package donor;

import java.io.Serializable;

/**
 * Abstract class Person - demonstrates Abstraction and serves as base class.
 * OOP Concepts: Abstraction, Inheritance base, Encapsulation
 */
public abstract class Person implements Serializable {

    private static final long serialVersionUID = 1L;

    // Encapsulated private fields
    protected String name;
    protected String fatherName;
    protected String identityCardNumber; // CNIC
    protected String address;
    protected String contactNumber;

    // Static variable to track all persons (demonstrates Static members)
    private static int totalPersonsCount = 0;

    // Default constructor
    public Person() {
        totalPersonsCount++;
    }

    // Parameterized constructor
    public Person(String name, String fatherName, String identityCardNumber,
                  String address, String contactNumber) {
        this(); // Constructor chaining
        this.name = name;
        this.fatherName = fatherName;
        this.identityCardNumber = identityCardNumber;
        this.address = address;
        this.contactNumber = contactNumber;
    }

    // Abstract methods - forces subclasses to implement (Abstraction)
    public abstract String getRole();
    public abstract String getDisplayInfo();

    // Getters & Setters (Encapsulation)
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }

    public String getIdentityCardNumber() { return identityCardNumber; }
    public void setIdentityCardNumber(String cnic) {
        if (validateCNIC(cnic)) this.identityCardNumber = cnic;
        else throw new IllegalArgumentException("Invalid CNIC format. Use: XXXXX-XXXXXXX-X");
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) {
        if (validateContact(contactNumber)) this.contactNumber = contactNumber;
        else throw new IllegalArgumentException("Invalid contact number. Use: 03XX-XXXXXXX");
    }

    // Static method
    public static int getTotalPersonsCount() { return totalPersonsCount; }

    // Validation methods
    public boolean validateCNIC(String cnic) {
        return cnic != null && cnic.matches("\\d{5}-\\d{7}-\\d{1}");
    }

    public boolean validateContact(String contact) {
        return contact != null && contact.matches("03\\d{2}-\\d{7}");
    }

    // Method Overriding base (toString)
    @Override
    public String toString() {
        return String.format("Name: %s | Father: %s | CNIC: %s | Contact: %s",
                name, fatherName, identityCardNumber, contactNumber);
    }
}
