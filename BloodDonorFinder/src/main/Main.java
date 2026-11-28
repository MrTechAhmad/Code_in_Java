package main;

import javax.swing.*;

/**
 * Main entry point for Blood Donor Finder System.
 *
 * OOP Concepts Demonstrated in this project:
 * ────────────────────────────────────────────
 * ✅ Encapsulation       — All fields private with getters/setters in all classes
 * ✅ Inheritance         — Donor extends Person, Retailer extends Person
 * ✅ Abstraction         — Abstract class Person with abstract methods getRole(), getDisplayInfo()
 * ✅ Interface           — Searchable<T> implemented by Retailer
 * ✅ Polymorphism        — Runtime: overridden getRole(), getDisplayInfo()
 *                          Compile-time: overloaded updateHealthStatus() in Donor
 * ✅ Upcasting           — Person p = donor; (in AddDonor form)
 * ✅ Downcasting         — (Donor) p  (in AddDonor form)
 * ✅ Constructor Chaining — Donor() → this() → super()
 * ✅ Static Members      — totalDonors in Donor, totalRetailers in Retailer
 * ✅ Custom Exception    — InvalidBloodGroupException
 * ✅ Collections         — ArrayList<Donor>, HashMap<String, Integer> (stats)
 * ✅ File Handling       — ObjectOutputStream/InputStream in Retailer (donors.dat)
 * ✅ Exception Handling  — try-catch in Retailer, GUI forms
 * ✅ Input Validation    — CNIC, contact, age, blood group
 * ✅ Composition         — Hospital HAS-A Retailer
 * ✅ Aggregation         — Retailer HAS-A List<Donor>
 * ✅ Event-driven GUI    — ActionListener, MouseListener throughout GUI
 * ✅ Generics            — Searchable<T> interface
 */
public class Main {

    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fall back to default look and feel
        }

        // Launch GUI on Event Dispatch Thread (EDT) — Swing thread safety
        SwingUtilities.invokeLater(() -> {
            new BloodDonorGUI();
        });
    }
}
