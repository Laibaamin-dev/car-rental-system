package carrental.model;

import java.io.Serializable;

/** A registered customer who can rent vehicles. */
public class Customer implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String phone;
    private String email;
    private String licenseNo;

    public Customer() { }

    public Customer(String id, String name, String phone, String email, String licenseNo) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.licenseNo = licenseNo;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getLicenseNo() { return licenseNo; }
    public void setLicenseNo(String licenseNo) { this.licenseNo = licenseNo; }

    @Override
    public String toString() { return name + "  (" + id + ")"; }
}
