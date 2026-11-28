# Blood Donor Finder System
## Project Documentation Report
### Course: Object Oriented Programming (CSC241)
### Institution: COMSATS University Islamabad – Attock Campus

---

## 1. Problem Understanding

Blood donation is a critical lifesaving process, yet matching donors to hospitals and blood banks
remains largely manual and time-consuming. The **Blood Donor Finder System** automates this by
providing a desktop GUI application where:

- **Donors** register with complete medical information
- **Retailers** (blood collection centers) manage donor registrations
- **Hospitals** submit blood requests and instantly receive a list of compatible donors
- **Administrators** monitor system statistics and manage all entities

The system addresses blood type compatibility (e.g., O− is the universal donor), donor
availability, and persistent data storage — all through a modern Java Swing interface.

---

## 2. OOP Design

### Class Hierarchy

```
Person  (abstract class)
├── Donor      (extends Person, implements Serializable)
└── Retailer   (extends Person, implements Searchable<Donor>, Serializable)

Hospital       (standalone, HAS-A Retailer — Composition)
BloodRequest   (value object, created by Hospital)
```

### Interfaces
- `Searchable<T>` — generic interface with `searchByBloodGroup()`, `searchByCNIC()`, `searchByName()`

### Custom Exception
- `InvalidBloodGroupException` — thrown when an invalid blood group string is supplied

---

## 3. OOP Concepts — Where Applied

| Concept | Location |
|---|---|
| **Encapsulation** | All private fields + getters/setters in `Person`, `Donor`, `Retailer`, `Hospital` |
| **Inheritance** | `Donor extends Person`, `Retailer extends Person` |
| **Abstraction** | `Person` is abstract; `getRole()` and `getDisplayInfo()` are abstract methods |
| **Interface** | `Searchable<T>` implemented by `Retailer` |
| **Runtime Polymorphism** | `getRole()` and `getDisplayInfo()` overridden in `Donor` and `Retailer`; resolved at runtime |
| **Compile-time Polymorphism** | `updateHealthStatus(String)`, `updateHealthStatus(String, boolean)`, `updateHealthStatus(String, boolean, String)` in `Donor` |
| **Upcasting** | `Person p = donor;` in `BloodDonorGUI.buildAddDonorPanel()` |
| **Downcasting** | `((Donor) p).getRole()` after upcasting |
| **Constructor Chaining** | `Donor()` → `this()` → `super()` (Person default constructor) |
| **Static Members** | `totalDonors` in `Donor`, `totalRetailers` in `Retailer`, `totalHospitals` in `Hospital` |
| **Composition** | `Hospital HAS-A Retailer` (Hospital owns its retailer reference) |
| **Aggregation** | `Retailer HAS-A List<Donor>` (Donors exist independently) |
| **Collections** | `ArrayList<Donor>` in `Retailer`, `HashMap<String,Integer>` for blood group stats |
| **File Handling** | `ObjectOutputStream` / `ObjectInputStream` in `Retailer.saveDonorsToFile()` and `loadDonorsFromFile()` |
| **Custom Exception** | `InvalidBloodGroupException` — thrown in `Donor.setBloodGroup()` |
| **Exception Handling** | `try-catch` blocks throughout GUI forms and `Retailer` file methods |
| **Input Validation** | CNIC format `\\d{5}-\\d{7}-\\d{1}`, contact `03\\d{2}-\\d{7}`, age 18–65 |
| **Event-driven Programming** | `ActionListener` on every button, `MouseListener` for hover effects in navigation |
| **Generics** | `Searchable<T>` interface uses bounded generic type |

---

## 4. Features

### Core Features
- **Login Screen** — User (user/1234) and Admin (admin123) roles
- **Dashboard** — Live stat cards showing donor counts, retailer count, hospital count
- **Add Donor Form** — Full form with CNIC validation, blood group selection, health status
- **Donors List** — `JTable` listing all donors with remove and export functionality
- **Search Panel** — Search by exact blood group, compatible blood group, name, or CNIC
- **Retailers Panel** — Register blood collection centers, listed in table
- **Hospitals Panel** — Register hospitals linked to retailers (Composition demo)
- **Blood Request Panel** — Submit requests; shows matching + compatible donor list
- **Statistics Panel** (Admin) — Blood group breakdown, system-wide counts

### Extra Features Implemented
- ✅ Blood compatibility logic (e.g., O− donates to all, AB+ receives from all)
- ✅ Compatible donor search (broader than exact match)
- ✅ Admin role with extra panel
- ✅ Statistics panel with blood group breakdown
- ✅ Export donors list to `donors_export.txt`
- ✅ Persistent storage via `donors.dat` (binary serialization)
- ✅ CNIC masking in table display for privacy
- ✅ Request history tracking per hospital

---

## 5. UML Class Diagram (Text Format)

```
┌─────────────────────────────────────┐
│  <<abstract>> Person                │
│─────────────────────────────────────│
│ # name: String                      │
│ # fatherName: String                │
│ # identityCardNumber: String        │
│ # address: String                   │
│ # contactNumber: String             │
│ - totalPersonsCount: int {static}   │
│─────────────────────────────────────│
│ + Person()                          │
│ + Person(name, fName, cnic, ...)    │
│ + getRole(): String {abstract}      │
│ + getDisplayInfo(): String {abstract}|
│ + validateCNIC(s): boolean          │
│ + validateContact(s): boolean       │
│ + getTotalPersonsCount(): int {static}|
└──────────────┬──────────────────────┘
               │ extends
    ┌──────────┴───────────────┐
    │                          │
┌───▼─────────────────┐  ┌────▼────────────────────────────────────┐
│ Donor               │  │ Retailer                                │
│─────────────────────│  │──────────────────────────────────────── │
│- bloodGroup: String │  │- licenseNumber: String                  │
│- healthStatus: String│  │- registeredDonors: ArrayList<Donor>    │
│- age: int           │  │- retailerId: int                        │
│- gender: String     │  │- totalRetailers: int {static}           │
│- isAvailable: boolean│  │──────────────────────────────────────── │
│- donorId: int       │  │+ addDonor(d: Donor): boolean            │
│- totalDonors: int   │  │+ removeDonor(cnic): boolean             │
│  {static}           │  │+ searchByBloodGroup(bg): List<Donor>    │
│─────────────────────│  │+ searchCompatibleDonors(bg): List<Donor>│
│+ updateHealthStatus │  │+ saveDonorsToFile(): void               │
│  (overloaded x3)    │  │+ loadDonorsFromFile(): void             │
│+ canDonateTo():List │  │+ getBloodGroupStats(): Map<S,I>         │
│+ toTableRow(): Obj[]│  └──────────────────────┬──────────────────┘
└─────────────────────┘             aggregation │
                                                │ HAS-A List<Donor>
                               ┌────────────────▼──────────────────┐
                               │ <<interface>> Searchable<T>       │
                               │───────────────────────────────────│
                               │+ searchByBloodGroup(s): List<T>   │
                               │+ searchByCNIC(s): T               │
                               │+ searchByName(s): List<T>         │
                               └───────────────────────────────────┘

┌─────────────────────────────────────────────┐
│ Hospital                                    │
│─────────────────────────────────────────────│
│- hospitalName: String                       │
│- address: String                            │
│- licenseNumber: String                      │
│- contactNumber: String                      │
│- associatedRetailer: Retailer  ◆ composition│
│- requestHistory: List<BloodRequest>         │
│─────────────────────────────────────────────│
│+ requestBlood(bg, units): BloodRequest      │
│+ searchMatchingDonors(bg): List<Donor>      │
│+ searchCompatibleDonors(bg): List<Donor>    │
└─────────────────────────────────────────────┘

┌──────────────────────────────────────┐
│ BloodRequest                         │
│──────────────────────────────────────│
│- hospitalName, bloodGroup: String    │
│- unitsRequested, matchingFound: int  │
│- requestTime, status: String         │
└──────────────────────────────────────┘

┌──────────────────────────────────────────────────┐
│ <<Exception>> InvalidBloodGroupException          │
│ extends Exception                                 │
│──────────────────────────────────────────────────│
│- invalidValue: String                             │
│+ InvalidBloodGroupException(msg, value)           │
└──────────────────────────────────────────────────┘
```

---

## 6. Package Structure

```
BloodDonorFinder/
└── src/
    ├── donor/
    │   ├── Person.java                  ← Abstract base class
    │   ├── Donor.java                   ← Main entity, extends Person
    │   ├── Searchable.java              ← Generic interface
    │   └── InvalidBloodGroupException.java ← Custom exception
    ├── retailer/
    │   └── Retailer.java               ← Blood center, extends Person
    ├── hospital/
    │   ├── Hospital.java               ← Hospital with Composition
    │   └── BloodRequest.java           ← Value object for requests
    └── main/
        ├── BloodDonorGUI.java          ← Full Swing GUI
        └── Main.java                   ← Entry point
```

---

## 7. Future Enhancements

1. **Database Integration** — Replace file serialization with MySQL/SQLite via JDBC
2. **SMS/Email Alerts** — Notify donors when their blood group is needed
3. **Donor Appointment System** — Schedule donation appointments with calendar view
4. **Mobile Companion App** — Android app synced to the same backend
5. **Report Generation** — PDF reports for monthly donation summaries
6. **QR Code Donor Cards** — Generate printable donor ID cards with QR codes
7. **Multi-retailer Network** — Allow hospitals to search across multiple retailers
8. **Blockchain Ledger** — Immutable donation history for trust and transparency

---

*Generated for CSC241 — Object Oriented Programming | COMSATS Attock Campus*
