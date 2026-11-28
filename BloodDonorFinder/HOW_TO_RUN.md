## How to Compile & Run

### Prerequisites
- Java JDK 11 or higher
- Any IDE: IntelliJ IDEA, Eclipse, NetBeans, or command line

---

### Option A — Command Line

```bash
# From project root (BloodDonorFinder/)
mkdir -p out

# Compile all sources
javac -d out -sourcepath src \
  src/donor/Person.java \
  src/donor/Searchable.java \
  src/donor/InvalidBloodGroupException.java \
  src/donor/Donor.java \
  src/retailer/Retailer.java \
  src/hospital/BloodRequest.java \
  src/hospital/Hospital.java \
  src/main/BloodDonorGUI.java \
  src/main/Main.java

# Run
java -cp out main.Main
```

### Option B — IntelliJ IDEA
1. File → Open → select `BloodDonorFinder/` folder
2. Right-click `src/` → Mark Directory as → Sources Root
3. Run `main.Main`

### Option C — Eclipse
1. File → New Java Project → point to `BloodDonorFinder/`
2. Set `src/` as source folder
3. Run `main.Main`

---

### Default Login Credentials
| Role  | Username | Password |
|-------|----------|----------|
| User  | user     | 1234     |
| Admin | (any)    | admin123 |

### Suggested First-Time Workflow
1. Login → Go to **Retailers** → Register a blood collection center
2. Go to **Add Donor** → Add a few donors with different blood groups
3. Go to **Hospitals** → Register a hospital
4. Go to **Blood Request** → Select hospital, choose blood group, submit
5. Go to **Search** → Search by blood group or compatibility
6. Admin: check **Statistics** panel
