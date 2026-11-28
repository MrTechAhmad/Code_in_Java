import java.io.*;
import java.util.*;

public class HospitalManagementSystem {
//==========Part A==============//
    static String[] patientId = new String[50];
    static String[] names = new String[50];
    static int[] ages = new int[50];

    static String[] departments = new String[50];
    static int[] numberOfTreatments = new int[50];
    static int[][] treatmentRs = new int[50][10];
    static double[] bills = new double[50];

    static int patientCount = 0;
    static boolean dataLoaded = false;
    public static void loadPatientData(String filename) {
        try {
            BufferedReader Az = new BufferedReader(new FileReader("patient.txt"));
            String line;
            patientCount = 0;

            while ((line = Az.readLine()) != null) {
                String[] data = line.split(",");

                patientId[patientCount] = data[0];
                names[patientCount] = data[1];
                ages[patientCount] = Integer.parseInt(data[2]);
                departments[patientCount] = data[3];
                numberOfTreatments[patientCount] = Integer.parseInt(data[4]);

                for (int i = 0; i < numberOfTreatments[patientCount]; i++) {
                    treatmentRs[patientCount][i] = Integer.parseInt(data[5+i]);
                }
                bills[patientCount] =applyDiscount(calculateTotalBill(treatmentRs[patientCount], numberOfTreatments[patientCount]), ages[patientCount]);
                patientCount++;
            }
            Az.close();
            dataLoaded = true;
            System.out.println("Data is Loaded");

        } catch (FileNotFoundException e) {
            System.out.println("File Not Found");
        } catch (NumberFormatException e) {
            System.out.println("Invalid number data in file");
        } catch (IOException e) {
            System.out.println("error while reading");
        }
    }
//=================Part B=============//
    public static double calculateTotalBill(int[] costs, int count) {
        double sum = 0;
        for (int i = 0; i < count; i++)
            sum += costs[i];
        return sum;
    }

    public static double applyDiscount(double total, int age) {
        if (age >= 60) return total * 0.80;
        else if (age < 18) return total * 0.85;
        else return total * 0.95;
    }
//===========finding the Highest bill======//
    public static int findHighestBillPatient() {
        int highestBiller = 0;
        for (int i = 1; i < patientCount; i++) {
            if (bills[i] > bills[highestBiller])
                highestBiller = i;
        }
        return highestBiller;
    }
//=================counting the pateints==========//
    public static int countPatientsByDepartment(String department) {
        int count = 0;
        for (int i = 0; i < patientCount; i++) {
            if (departments[i]==(department))
                count++;
        }
        return count;
    }
    //===========================Displaying Patients from the pateints.txt=============//
    public static void displayAllPatients() {
        if (!dataLoaded) {
            System.out.println("Load the Data plz");
            return;
        }

        for (int i = 0; i < patientCount; i++) {
            System.out.println(patientId[i] + " " + names[i] + " "
                    + departments[i] + "bill=" + bills[i]);
        }
    }
    //=============searching a pateint by his id=========//
    public static void searchPatient(String  id) {
        for (int i = 0; i < patientCount; i++) {
            if (patientId[i]==(id)) {
                System.out.println("Patient Found:");
                System.out.println("Name: " + names[i]);
                System.out.println("Department: " + departments[i]);
                System.out.println("Total Bill: Rs." + bills[i]);
                return;
            }
        }
    }
    //Part C========================//
//=========It will geanrate final Bill record to me//
    static void generateBillReport() {
        try {
            PrintWriter pw = new PrintWriter("bills_report.txt");
            double totalRevenue = 0;

            for (int i = 0; i < patientCount; i++) {
                pw.println(patientId[i] + " " + names[i] + " Rs." + bills[i]);
                totalRevenue += bills[i];
            }

            pw.println("Total Revenue: Rs." + totalRevenue);
            pw.close();
            System.out.println("Report Generated");

        } catch (Exception e) {
            System.out.println("File Write Error");
        }
    }

    public static void main(String[] args) {
        int choice = 0;

        try (Scanner sc = new Scanner(System.in)) {
            do {
                try {
                    System.out.println("=//HOSPITAL MANAGMENT SYSTEM//==");
                    System.out.println("1: Load Patient Data");
                    System.out.println("2: Display All Patients");
                    System.out.println("3: Search Patient by ID");
                    System.out.println("4: Generate Bill Report");
                    System.out.println("5: Exit");

                    choice = sc.nextInt();
                    sc.nextLine();

                    if (choice == 1)
                        loadPatientData("patients.txt");
                    else if (choice == 2)
                        displayAllPatients();
                    else if (choice == 3) {
                        System.out.print("Enter ID: ");
                        searchPatient(sc.nextLine());
                    } else if (choice == 4)
                        generateBillReport();

                } catch (Exception e){
                    System.out.println("Invalid Input");
                }
            } while (choice != 5);
        }
    }
}