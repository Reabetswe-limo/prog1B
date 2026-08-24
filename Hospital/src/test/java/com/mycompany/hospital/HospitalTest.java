package com.mycompany.hospital;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;

public class HospitalTest {
    private PatientManager pm;
    private BedManager bm;

    @BeforeEach
    public void setUp() {
        pm = new PatientManager();
        bm = new BedManager();
    }

    // Register a patient
    @Test public void testRegisterPatient(){
        boolean ok = pm.registerPatient(new Patient("P001","John","Doe",30,"Male","Flu",PatientCategory.OUTPATIENT));
        assertTrue(ok);
    }
    // Search for a patient
    @Test public void testSearchPatient(){
        pm.registerPatient(new Patient("P001","John","Doe",30,"Male","Flu",PatientCategory.OUTPATIENT));
        assertNotNull(pm.findById("P001"));
    }
    // Update patient details
    @Test public void testUpdatePatient(){
        pm.registerPatient(new Patient("P001","John","Doe",30,"Male","Flu",PatientCategory.OUTPATIENT));
        assertTrue(pm.updatePatient("P001","Jane","Doe",31,"Female","Cured",PatientCategory.OUTPATIENT));
    }
    //  Delete a patient
    @Test public void testDeletePatient(){
        pm.registerPatient(new Patient("P001","John","Doe",30,"Male","Flu",PatientCategory.OUTPATIENT));
        assertTrue(pm.deletePatient("P001"));
        assertNull(pm.findById("P001"));
    }
    // Allocate a bed
    @Test public void testAllocateBed(){
        Inpatient ip = new Inpatient("P001","John","Doe",30,"Male","Flu");
        pm.registerPatient(ip);
        assertTrue(bm.allocateBed("B01", ip));
    }
    // Release a bed
    @Test public void testReleaseBed(){
        Inpatient ip = new Inpatient("P001","John","Doe",30,"Male","Flu");
        pm.registerPatient(ip);
        bm.allocateBed("B01", ip);
        assertTrue(bm.releaseBed("B01"));
    }
    // Prevent duplicate Patient IDs
    @Test public void testPreventDuplicateIDs(){
        pm.registerPatient(new Patient("P001","John","Doe",30,"Male","Flu",PatientCategory.OUTPATIENT));
        boolean dup = pm.registerPatient(new Patient("P001","Mike","Smith",25,"Male","Cold",PatientCategory.OUTPATIENT));
        assertFalse(dup);
    }
    // Prevent allocating an occupied bed
    @Test public void testPreventDoubleBooking(){
        Inpatient inpatient1 = new Inpatient("P001","John","Alpha",30,"Male","Flu");
        Inpatient inpatient2 = new Inpatient("P005","Mike","Omega",35,"Male","Surgery");
        pm.registerPatient(inpatient1); pm.registerPatient(inpatient2);
        bm.allocateBed("B05", inpatient1);
        boolean doubleBooked = bm.allocateBed("B05", inpatient2);
        assertFalse(doubleBooked, "System must block allocation procedures onto non-vacant coordinates.");
    }
    // Prevent bed allocation when all beds are occupied
    @Test public void testPreventBedAllocationWhenAllBedsAreOccupied(){
        for(int i=1;i<=20;i++){
            String pid = String.format("P%03d", i);
            Inpatient ip = new Inpatient(pid,"N"+i,"S"+i,30,"Male","C");
            pm.registerPatient(ip);
            bm.allocateBed(i<10?"B0"+i:"B"+i, ip);
        }
        assertTrue(bm.isWardFull());
        Inpatient extra = new Inpatient("P999","Extra","Patient",30,"Male","Test");
        pm.registerPatient(extra);
        assertFalse(bm.allocateBed("B01", extra));
    }
    //  Sort patients by surname or Patient ID
    @Test public void testSorting(){
        pm.registerPatient(new Patient("P005","John","Omega",30,"Male","Flu",PatientCategory.OUTPATIENT));
        pm.registerPatient(new Patient("P001","John","Alpha",30,"Male","Flu",PatientCategory.OUTPATIENT));
        ArrayList<Patient> sortedById = pm.getSortedPatients();
        assertEquals("P001", sortedById.get(0).getPatientId(), "Index 0 must resolve lowest primary tracking");
        ArrayList<Patient> sortedBySurname = pm.getSortedBySurname();
        assertEquals("Alpha", sortedBySurname.get(0).getLastName(), "Index 0 must resolve alphabetical first");
    }
}