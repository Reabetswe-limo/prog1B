package com.mycompany.hospital;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

enum PatientCategory {
    INPATIENT, OUTPATIENT, EMERGENCY;
    public static PatientCategory fromInput(String input) {
        String s = input.trim().toUpperCase();
        if (s.equals("1") || s.equals("INPATIENT")) return INPATIENT;
        else if (s.equals("2") || s.equals("OUTPATIENT")) return OUTPATIENT;
        else if (s.equals("3") || s.equals("EMERGENCY")) return EMERGENCY;
        else return null;
    }
    @Override public String toString() { String name = name(); return name.charAt(0) + name.substring(1).toLowerCase(); }
}

class Patient {
    private String patientId, firstName, lastName, gender, medicalCondition;
    private int age;
    private PatientCategory category;
    public Patient(String patientId, String firstName, String lastName, int age, String gender, String medicalCondition, PatientCategory category) {
        this.patientId=patientId; this.firstName=firstName; this.lastName=lastName; this.age=age;
        this.gender=gender; this.medicalCondition=medicalCondition; this.category=category;
    }
    public String getPatientId(){return patientId;} public String getFirstName(){return firstName;} public String getLastName(){return lastName;}
    public int getAge(){return age;} public String getGender(){return gender;} public String getMedicalCondition(){return medicalCondition;}
    public PatientCategory getCategory(){return category;}
    public void setFirstName(String v){firstName=v;} public void setLastName(String v){lastName=v;} public void setAge(int v){age=v;}
    public void setGender(String v){gender=v;} public void setMedicalCondition(String v){medicalCondition=v;} public void setCategory(PatientCategory v){category=v;}
    public void displayDetails() {
        //Patient details
        System.out.printf("Patient ID", patientId);
        System.out.printf("First Name", firstName);
        System.out.printf("Last Name", lastName);
        System.out.printf("Age", age);
        System.out.printf("Gender", gender);
        System.out.printf("Condition", medicalCondition);
        System.out.printf("Category", category);
        
    }
    public void display(){ displayDetails(); }
}

class Inpatient extends Patient {
    private String wardNumber;
    private String bedNumber;
    public Inpatient(String patientId, String firstName, String lastName, int age, String gender, String medicalCondition) {
        super(patientId, firstName, lastName, age, gender, medicalCondition, PatientCategory.INPATIENT);
        this.wardNumber = "Not Allocated"; this.bedNumber = "Not Allocated";
    }
    public String getWardNumber(){return wardNumber;} public String getBedNumber(){return bedNumber;}
    public void setWardNumber(String wardNumber){this.wardNumber=wardNumber;}
    public void setBedNumber(String bedNumber){this.bedNumber=bedNumber;}
    @Override
    public void displayDetails() {
        
        System.out.printf("Patient ID", getPatientId());
        System.out.printf("First Name", getFirstName());
        System.out.printf("Last Name", getLastName());
        System.out.printf("Age", getAge());
        System.out.printf("Gender", getGender());
        System.out.printf("Condition", getMedicalCondition());
        System.out.printf("Category", getCategory());
        System.out.printf("Ward Number", wardNumber);
        System.out.printf("Bed Number", bedNumber);
        
    }
}

class PatientManager {
    private ArrayList<Patient> patients = new ArrayList<>();
    public boolean registerPatient(Patient patient) {
        if (findById(patient.getPatientId())!= null) {
            System.out.println("[ERROR] ID \"" + patient.getPatientId() + "\" already exists."); return false;
        }
        patients.add(patient); System.out.println("[SUCCESS] Patient registered."); return true;
    }
    public Patient findById(String patientId) { for(Patient p:patients) if(p.getPatientId().equalsIgnoreCase(patientId)) return p; return null; }
    public boolean updatePatient(String id, String fn, String ln, int age, String gender, String cond, PatientCategory cat) {
        Patient p=findById(id); if(p==null){System.out.println("[ERROR] No patient found."); return false;}
        p.setFirstName(fn); p.setLastName(ln); p.setAge(age); p.setGender(gender); p.setMedicalCondition(cond);
        System.out.println("[SUCCESS] Patient updated."); return true;
    }
    public boolean deletePatient(String id) {
        Patient p=findById(id); if(p==null){System.out.println("[ERROR] No patient found."); return false;}
        patients.remove(p); System.out.println("[SUCCESS] Patient deleted."); return true;
    }

    // FEATURE 3
    public ArrayList<Patient> getSortedPatients(){
        ArrayList<Patient> sorted = new ArrayList<>(patients);
        Collections.sort(sorted, Comparator.comparing(Patient::getPatientId, String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }

    public void displayAll() {
        if(patients.isEmpty()){System.out.println(" No patients registered yet."); return;}
        System.out.println(" Total patients: "+patients.size());
        System.out.println(" [Sorted by Patient ID - Exceeds Standard]");
        for(Patient p:getSortedPatients()) p.displayDetails();
    }
    public ArrayList<Patient> getAllPatients(){ return patients; }
    public int getTotalPatients(){ return patients.size(); }

    ArrayList<Patient> getSortedBySurname() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    ArrayList<Patient> getSortedBySurname() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}

class BedManager {
    private final Patient[][] ward = new Patient[4][5];
    public boolean isWardFull(){ for(int r=0;r<4;r++) for(int c=0;c<5;c++) if(ward[r][c]==null) return false; return true;}
    public int getOccupiedCount(){ int count=0; for(int r=0;r<4;r++) for(int c=0;c<5;c++) if(ward[r][c]!=null) count++; return count; }
    public int getAvailableCount(){ return 20 - getOccupiedCount(); }
    public double getOccupancyPercentage(){ return (getOccupiedCount() / 20.0) * 100.0; }
    public String findPatientBed(String pid){
        for(int r=0;r<4;r++) for(int c=0;c<5;c++) if(ward[r][c]!=null && ward[r][c].getPatientId().equalsIgnoreCase(pid)){int n=(r*5)+c+1; return n<10?"B0"+n:"B"+n;} return null;
    }
    public boolean allocateBed(String bedId, Patient patient){
        if(!(patient instanceof Inpatient) && patient.getCategory()!=PatientCategory.INPATIENT){System.out.println("[ERROR] Only Inpatients can get bed."); return false;}
        if(isWardFull()){System.out.println("[ERROR] Ward full."); return false;}
        String cur=findPatientBed(patient.getPatientId()); if(cur!=null){System.out.println("[ERROR] Already in bed "+cur); return false;}
        if(bedId==null||bedId.length()!=3||!bedId.toUpperCase().startsWith("B")){System.out.println("[ERROR] Use B01-B20"); return false;}
        try{
            int num=Integer.parseInt(bedId.substring(1)); if(num<1||num>20){System.out.println("[ERROR] B01-B20 only"); return false;}
            int r=(num-1)/5; int c=(num-1)%5; if(ward[r][c]!=null){System.out.println("[ERROR] Bed "+bedId.toUpperCase()+" occupied"); return false;}
            ward[r][c]=patient;
            if(patient instanceof Inpatient){ ((Inpatient)patient).setBedNumber(bedId.toUpperCase()); ((Inpatient)patient).setWardNumber("W"+(r+1)); }
            System.out.println("[SUCCESS] Bed "+bedId.toUpperCase()+" allocated to "+patient.getPatientId()); return true;
        }catch(Exception e){System.out.println("[ERROR] Invalid Bed ID"); return false;}
    }
    public boolean releaseBed(String bedId){
        if(bedId==null||bedId.length()!=3||!bedId.toUpperCase().startsWith("B")){System.out.println("[ERROR] Use B01-B20"); return false;}
        try{
            int num=Integer.parseInt(bedId.substring(1)); if(num<1||num>20){System.out.println("[ERROR] B01-B20 only"); return false;}
            int r=(num-1)/5; int c=(num-1)%5; if(ward[r][c]==null){System.out.println("[ERROR] Bed "+bedId.toUpperCase()+" already vacant"); return false;}
            Patient p=ward[r][c]; if(p instanceof Inpatient){ ((Inpatient)p).setBedNumber("Not Allocated"); ((Inpatient)p).setWardNumber("Not Allocated"); }
            System.out.println("[SUCCESS] Bed "+bedId.toUpperCase()+" released"); ward[r][c]=null; return true;
        }catch(Exception e){System.out.println("[ERROR] Invalid ID"); return false;}
    }
    public void displayWardLayout(){
        System.out.println("\n Complete Ward Bed Layout (4x5) ");
        for(int r=0;r<4;r++){ for(int c=0;c<5;c++){ int n=(r*5)+c+1; String b=n<10?"B0"+n:"B"+n; if(ward[r][c]==null) System.out.print(b+"[Available] "); else System.out.print(b+"[PID:"+ward[r][c].getPatientId()+"] ");} System.out.println();}
    }
    public void displayAvailableBeds(){System.out.println("\n Available Beds "); for(int r=0;r<4;r++) for(int c=0;c<5;c++) if(ward[r][c]==null){int n=(r*5)+c+1; System.out.print((n<10?"B0"+n:"B"+n)+" ");} System.out.println("\nTotal Available: "+getAvailableCount());}
    public void displayOccupiedBeds(){System.out.println("\n Occupied Beds "); boolean any=false; for(int r=0;r<4;r++) for(int c=0;c<5;c++) if(ward[r][c]!=null){int n=(r*5)+c+1; System.out.println("Bed "+(n<10?"B0"+n:"B"+n)+" -> "+ward[r][c].getPatientId()); any=true;} if(!any) System.out.println("None"); System.out.println("Total Occupied: "+getOccupiedCount());}
    public void releaseByPatient(String id){String b=findPatientBed(id); if(b!=null) releaseBed(b);}
}

public class Hospital {
    private static final Scanner scanner = new Scanner(System.in);
    private static final PatientManager manager = new PatientManager();
    private static final BedManager bedManager = new BedManager();
    public static void main(String[] args) {
        
        System.out.println(" MediCare Hospital - Full System ");
        
        boolean running = true;
        while (running) {
            printMenu(); String choice = scanner.nextLine().trim(); System.out.println();
            if (choice.equals("1")) registerPatient(); else if (choice.equals("2")) searchPatient();
            else if (choice.equals("3")) updatePatient(); else if (choice.equals("4")) deletePatient();
            else if (choice.equals("5")) manager.displayAll(); else if (choice.equals("6")) bedManagementMenu();
            else if (choice.equals("7")) reportsMenu(); else if (choice.equals("0")) {System.out.println("Goodbye!"); running=false;}
            else System.out.println("[ERROR] Invalid option."); System.out.println();
        }
        scanner.close();
    }
    private static void printMenu() {
        System.out.println(" MAIN MENU ");
        
        System.out.println(" 1. Register Patient ");
        System.out.println(" 2. Search Patient ");
        System.out.println(" 3. Update Patient ");
        System.out.println(" 4. Delete Patient ");
        System.out.println(" 5. Display All Patients  ");
        System.out.println(" 6. Bed Management ");
        System.out.println(" 7. Reports ");
        System.out.println(" 0. Exit");
        
        System.out.print(" Enter choice: ");
    }
    private static void reportsMenu(){
        while(true){
            System.out.println("\n REPORTS ");
            System.out.println("1. Display all registered patients [Patient Report]");
            System.out.println("2. Display all available beds [Bed Occupancy Report]");
            System.out.println("3. Display all occupied beds [Bed Occupancy Report]");
            System.out.println("4. Display total number of registered patients [Patient Report]");
            System.out.println("5. Display total number of occupied beds [Bed Occupancy Report]");
            System.out.println("6. Display ward occupancy percentage [Bed Occupancy Report]");
            System.out.println("7. Display FULL REPORT (Sorted + All Reports)");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            String ch=scanner.nextLine().trim();
            if(ch.equals("0")) return;
            if(ch.equals("1")) manager.displayAll();
            else if(ch.equals("2")) bedManager.displayAvailableBeds();
            else if(ch.equals("3")) bedManager.displayOccupiedBeds();
            else if(ch.equals("4")) System.out.println("\nTotal Registered Patients: " + manager.getTotalPatients());
            else if(ch.equals("5")) System.out.println("\nTotal Occupied Beds: " + bedManager.getOccupiedCount());
            else if(ch.equals("6")) System.out.printf("\nWard Occupancy Percentage: %.2f%% (%d / 20 beds occupied)%n", bedManager.getOccupancyPercentage(), bedManager.getOccupiedCount());
            else if(ch.equals("7")){
                System.out.println("\n FULL HOSPITAL REPORT");
                System.out.println("Total Registered Patients: " + manager.getTotalPatients());
                manager.displayAll();
                bedManager.displayAvailableBeds();
                bedManager.displayOccupiedBeds();
                System.out.println("Total Occupied Beds: " + bedManager.getOccupiedCount());
                System.out.printf("Ward Occupancy Percentage: %.2f%% (%d / 20)%n", bedManager.getOccupancyPercentage(), bedManager.getOccupiedCount());
                bedManager.displayWardLayout();
                
            }
        }
    }
    private static void bedManagementMenu(){
        while(true){
            System.out.println("\n BED MANAGEMENT (20 Beds: B01-B20) ");
            System.out.println("1. Allocate Bed"); System.out.println("2. Release Bed");
            System.out.println("3. Display Ward Layout (4x5)"); System.out.println("4. Display Available Beds");
            System.out.println("5. Display Occupied Beds"); System.out.println("0. Back");
            System.out.print("Choice: "); String ch=scanner.nextLine().trim();
            if(ch.equals("0")) return;
            if(ch.equals("1")){
                System.out.print("Enter Patient ID: "); String pid=scanner.nextLine().trim();
                Patient p=manager.findById(pid); if(p==null){System.out.println("[ERROR] No patient found."); continue;}
                System.out.print("Enter Bed ID (B01-B20): "); bedManager.allocateBed(scanner.nextLine().trim(),p);
            } else if(ch.equals("2")){System.out.print("Enter Bed ID: "); bedManager.releaseBed(scanner.nextLine().trim());}
            else if(ch.equals("3")) bedManager.displayWardLayout(); else if(ch.equals("4")) bedManager.displayAvailableBeds(); else if(ch.equals("5")) bedManager.displayOccupiedBeds();
        }
    }
    private static void registerPatient() {
        System.out.println(" Register New Patient ");
        String id=promptNonEmpty("Patient ID"); String fn=promptNonEmpty("First Name"); String ln=promptNonEmpty("Last Name");
        int age=promptAge(); String gender=promptGender(); String cond=promptNonEmpty("Medical Condition"); PatientCategory cat=promptCategory();
        Patient newPatient = (cat == PatientCategory.INPATIENT)? new Inpatient(id, fn, ln, age, gender, cond) : new Patient(id, fn, ln, age, gender, cond, cat);
        manager.registerPatient(newPatient);
    }
    private static void searchPatient() { System.out.println(" Search "); System.out.print(" ID: "); String id=scanner.nextLine().trim(); Patient p=manager.findById(id); if(p==null) System.out.println("[ERROR] Not found."); else p.displayDetails(); }
    private static void updatePatient() {
        System.out.println(" Update "); System.out.print(" ID to update: "); String id=scanner.nextLine().trim();
        Patient existing=manager.findById(id); if(existing==null){System.out.println("[ERROR] Not found."); return;}
        existing.displayDetails(); System.out.println(" Enter new (Enter to keep):");
        String fn=promptWithDefault("First Name", existing.getFirstName()); String ln=promptWithDefault("Last Name", existing.getLastName());
        int age=promptAgeWithDefault(existing.getAge()); String gender=promptGenderWithDefault(existing.getGender()); String cond=promptWithDefault("Medical Condition", existing.getMedicalCondition());
        manager.updatePatient(id, fn, ln, age, gender, cond, existing.getCategory());
    }
    private static void deletePatient() {
        System.out.println(" 1Delete "); System.out.print(" ID to delete: "); String id=scanner.nextLine().trim();
        Patient existing=manager.findById(id); if(existing==null){System.out.println("[ERROR] Not found."); return;}
        existing.displayDetails(); System.out.print(" Confirm? (yes/no): "); String c=scanner.nextLine().trim();
        if(c.equalsIgnoreCase("yes")||c.equalsIgnoreCase("y")){ bedManager.releaseByPatient(id); manager.deletePatient(id); }
    }
    private static String promptNonEmpty(String f){ String v; do{System.out.print(" "+f+": "); v=scanner.nextLine().trim(); if(v.isEmpty()) System.out.println("[ERROR] "+f+" cannot be empty.");}while(v.isEmpty()); return v;}
    private static String promptWithDefault(String f, String cur){System.out.print(" "+f+" ["+cur+"]: "); String i=scanner.nextLine().trim(); return i.isEmpty()?cur:i;}
    private static int promptAge(){while(true){System.out.print(" Age: "); String s=scanner.nextLine().trim(); try{int a=Integer.parseInt(s); if(a>=0&&a<=130) return a; else System.out.println("[ERROR] 0-130");}catch(Exception e){System.out.println("[ERROR] Number");}}}
    private static int promptAgeWithDefault(int cur){while(true){System.out.print(" Age ["+cur+"]: "); String s=scanner.nextLine().trim(); if(s.isEmpty()) return cur; try{int a=Integer.parseInt(s); if(a>=0&&a<=130) return a; else System.out.println("[ERROR] 0-130");}catch(Exception e){System.out.println("[ERROR] Number");}}}
    private static String promptGender(){while(true){System.out.println(" Gender: 1.Male 2.Female 3.Other"); System.out.print(" Choose: "); String i=scanner.nextLine().trim(); if(i.equals("1")) return "Male"; if(i.equals("2")) return "Female"; if(i.equals("3")) return "Other"; System.out.println("[ERROR] 1-3");}}
    private static String promptGenderWithDefault(String cur){while(true){System.out.println(" Gender: 1.Male 2.Female 3.Other"); System.out.print(" Choose ["+cur+"]: "); String i=scanner.nextLine().trim(); if(i.isEmpty()) return cur; if(i.equals("1")) return "Male"; if(i.equals("2")) return "Female"; if(i.equals("3")) return "Other"; System.out.println("[ERROR] 1-3");}}
    private static PatientCategory promptCategory(){while(true){System.out.println(" Category: 1.Inpatient 2.Outpatient 3.Emergency"); System.out.print(" Choose: "); PatientCategory c=PatientCategory.fromInput(scanner.nextLine().trim()); if(c!=null) return c; System.out.println("[ERROR] 1-3");}}
}