import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SystemData {

    // Admin Credentials (from login.js)
    public static final String ADMIN_USER = "KANENbuseng";
    public static final String ADMIN_PASS = "pabunan1978";

    // ==================== DATA MODELS ====================

    public static class User {
        public String name;
        public String password;
        public String dob;
        public String phone;
        public String role; // "customer" or "admin"

        public User(String name, String password, String dob, String phone, String role) {
            this.name = name;
            this.password = password;
            this.dob = dob;
            this.phone = phone;
            this.role = role;
        }
    }

    public static class Vehicle {
        public String id;
        public String brand;
        public String name;
        public String category;
        public int seater;
        public double price;
        public String image;
        public boolean maintenance;

        public Vehicle(String id, String brand, String name, String category, int seater, double price, String image, boolean maintenance) {
            this.id = id;
            this.brand = brand;
            this.name = name;
            this.category = category;
            this.seater = seater;
            this.price = price;
            this.image = image;
            this.maintenance = maintenance;
        }

        public String getFullName() {
            return brand + " " + name;
        }
    }

    public static class Reservation {
        public String id;
        public String issuedDate;
        public String riderName;
        public String riderPhone;
        public String vehicleId;
        public String vehicleLabel;
        public String startDate;
        public String endDate;
        public long days;
        public double totalAmount;
        public String status; // "Pending", "Approved", "Rejected", "Cancelled", "Completed"

        public Reservation(String id, String issuedDate, String riderName, String riderPhone,
                           String vehicleId, String vehicleLabel, String startDate, String endDate,
                           long days, double totalAmount, String status) {
            this.id = id;
            this.issuedDate = issuedDate;
            this.riderName = riderName;
            this.riderPhone = riderPhone;
            this.vehicleId = vehicleId;
            this.vehicleLabel = vehicleLabel;
            this.startDate = startDate;
            this.endDate = endDate;
            this.days = days;
            this.totalAmount = totalAmount;
            this.status = status;
        }
    }

    // ==================== APPLICATION STATE ====================

    public User currentUser = null;
    public final List<User> users = new ArrayList<>();
    public final List<Vehicle> vehicles = new ArrayList<>();
    public final List<Reservation> reservations = new ArrayList<>();
    public final Random random = new Random();

    public SystemData() {
        initDefaultData();
    }

    private void initDefaultData() {
        vehicles.add(new Vehicle("VEH-1", "Toyota", "Vios XLE", "Sedan", 5, 1600, "https://images.unsplash.com/photo-1549317661-bd32c8ce0db2?auto=format&fit=crop&w=800&q=80", false));
        vehicles.add(new Vehicle("VEH-2", "Toyota", "Fortuner G", "SUV", 6, 2800, "https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=800&q=80", false));
        vehicles.add(new Vehicle("VEH-3", "Nissan", "Urvan Cargo", "Van", 6, 3200, "https://images.unsplash.com/photo-1544620347-c4fd4a3d5957?auto=format&fit=crop&w=800&q=80", true));
        vehicles.add(new Vehicle("VEH-4", "Mitsubishi", "Mirage G4", "Sedan", 5, 1400, "https://images.unsplash.com/photo-1552519507-da3b142c6e3d?auto=format&fit=crop&w=800&q=80", false));
        vehicles.add(new Vehicle("VEH-5", "Mitsubishi", "L300 FB", "L300/Truck", 3, 2200, "https://images.unsplash.com/photo-1601584115197-04ecc0da31d7?auto=format&fit=crop&w=800&q=80", false));
        vehicles.add(new Vehicle("VEH-6", "Toyota", "Hiace Commuter", "Van", 6, 3500, "https://images.unsplash.com/photo-1570125909232-eb263c1880e7?auto=format&fit=crop&w=800&q=80", false));
        vehicles.add(new Vehicle("VEH-7", "Honda", "Click 160", "Motorcycle", 1, 500, "https://images.unsplash.com/photo-1558981403-c5f9899a28bc?auto=format&fit=crop&w=800&q=80", false));
        vehicles.add(new Vehicle("VEH-8", "Toyota", "Wigo G", "Sedan", 4, 1200, "https://images.unsplash.com/photo-1494976388531-d1058494cdd8?auto=format&fit=crop&w=800&q=80", false));
        vehicles.add(new Vehicle("VEH-9", "Suzuki", "S-Presso", "Sedan", 4, 1100, "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=800&q=80", false));
        vehicles.add(new Vehicle("VEH-10", "Honda", "Brio RS", "Sedan", 4, 1300, "https://images.unsplash.com/photo-1583121274602-3e2820c69888?auto=format&fit=crop&w=800&q=80", false));
        vehicles.add(new Vehicle("VEH-11", "Honda", "City RS", "Sedan", 5, 1800, "https://images.unsplash.com/photo-1542362567-b07e54358753?auto=format&fit=crop&w=800&q=80", false));
        vehicles.add(new Vehicle("VEH-12", "Nissan", "Almera VL", "Sedan", 5, 1700, "https://images.unsplash.com/photo-1550355291-bbee04a92027?auto=format&fit=crop&w=800&q=80", true));
        vehicles.add(new Vehicle("VEH-13", "Toyota", "Innova E", "SUV", 6, 2500, "https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?auto=format&fit=crop&w=800&q=80", false));
        vehicles.add(new Vehicle("VEH-14", "Suzuki", "Carry Utility Van", "L300/Truck", 3, 1900, "https://images.unsplash.com/photo-1586191582112-f87833d28070?auto=format&fit=crop&w=800&q=80", false));
        vehicles.add(new Vehicle("VEH-15", "Yamaha", "NMAX 155", "Motorcycle", 1, 600, "https://images.unsplash.com/photo-1568772585407-9361f9bf3a87?auto=format&fit=crop&w=800&q=80", false));

        reservations.add(new Reservation(
                "VT-1001", "11/25/2026", "Mark Santos", "0917 234 5678",
                "VEH-2", "Toyota Fortuner G", "2026-11-25", "2026-11-27", 3, 8400, "Approved"
        ));
        reservations.add(new Reservation(
                "VT-1002", "11/25/2026", "Angela Reyes", "0918 345 6789",
                "VEH-6", "Toyota Hiace Commuter", "2026-11-26", "2026-11-27", 2, 7000, "Pending"
        ));
    }

    // ==================== BUSINESS LOGIC HELPERS ====================

    public boolean isAtLeast18(String dobString) {
        if (dobString == null || dobString.isEmpty()) return false;
        try {
            LocalDate dob = LocalDate.parse(dobString, DateTimeFormatter.ISO_LOCAL_DATE);
            return Period.between(dob, LocalDate.now()).getYears() >= 18;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public Reservation getActiveBookingForVehicle(String vehicleId) {
        for (Reservation r : reservations) {
            if (r.vehicleId.equals(vehicleId) && ("Pending".equals(r.status) || "Approved".equals(r.status))) {
                return r;
            }
        }
        return null;
    }

    public String getVehicleStatus(Vehicle v) {
        if (v.maintenance) return "Maintenance";
        Reservation active = getActiveBookingForVehicle(v.id);
        if (active != null) {
            return "Approved".equals(active.status) ? "In Use" : "Reserved";
        }
        return "Available";
    }
}
