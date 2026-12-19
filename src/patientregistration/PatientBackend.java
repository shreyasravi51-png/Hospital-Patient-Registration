package patientregistration;

import java.io.*;
import java.util.ArrayList;

public class PatientBackend {
    private final String FILE = "patients.dat";
    private ArrayList<Patient> patients;

    public PatientBackend() { patients = loadPatients(); }

    @SuppressWarnings("unchecked")
    private ArrayList<Patient> loadPatients() {
        File file = new File(FILE);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (ArrayList<Patient>) in.readObject();
        } catch (Exception e) {
            throw new RuntimeException("Cannot load patient records", e);
        }
    }

    private void save() throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE))) {
            out.writeObject(patients);
        }
    }

    public Patient register(String name, int age, String gender, String phone,
                            String email, String blood, String address) throws IOException {
        int id = 1001;
        for (Patient p : patients) if (p.id >= id) id = p.id + 1;
        Patient p = new Patient(id, name, age, gender, phone, email, blood, address);
        patients.add(p);
        save();
        return p;
    }

    public Patient search(int id) {
        for (Patient p : patients) if (p.id == id) return p;
        return null;
    }

    public boolean update(int id, String name, int age, String gender, String phone,
                          String email, String blood, String address) throws IOException {
        Patient p = search(id);
        if (p == null) return false;
        p.name = name; p.age = age; p.gender = gender; p.phone = phone;
        p.email = email; p.blood = blood; p.address = address;
        save();
        return true;
    }

    public boolean delete(int id) throws IOException {
        Patient p = search(id);
        if (p == null) return false;
        patients.remove(p);
        save();
        return true;
    }

    public ArrayList<Patient> getAllPatients() { return new ArrayList<>(patients); }
}