package patientregistration;

import java.io.Serializable;

public class Patient implements Serializable {
    private static final long serialVersionUID = 1L;
    int id;
    String name, gender, phone, email, blood, address;
    int age;

    public Patient(int id, String name, int age, String gender, String phone,
                   String email, String blood, String address) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
        this.email = email;
        this.blood = blood;
        this.address = address;
    }
}