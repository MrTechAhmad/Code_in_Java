package donor;

import java.util.List;

/**
 * Searchable Interface - demonstrates Interface concept.
 * OOP Concepts: Interface, Abstraction
 */
public interface Searchable<T> {
    List<T> searchByBloodGroup(String bloodGroup);
    T searchByCNIC(String cnic);
    List<T> searchByName(String name);
}
