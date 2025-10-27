package pharmacy.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Acts as an in-memory database.
 * Holds all application data in static lists.
 * Data is lost when the application closes.
 */
public class DataStorage {

    // private lists to hold data
    private static final List<Medicine> medicineList = new ArrayList<>();
    private static final List<User> userList = new ArrayList<>();

    // Static block to initialize dummy data
    static {
        // Add a default user
        userList.add(new User("admin", "pass123"));
        userList.add(new User("archi", "a3"));
        userList.add(new User("arundati", "a3"));

        // Add some sample medicines
        medicineList.add(new Medicine("Paracetamol 500mg", "Cipla", "P123",
                LocalDate.of(2026, 12, 31), "Paracetamol",
                0.8, 1.5, 1000));
        medicineList.add(new Medicine("Amoxicillin 250mg", "Sun Pharma", "A456",
                LocalDate.of(2025, 11, 30), "Amoxicillin",
                2.2, 4.0, 500));
        medicineList.add(new Medicine("Aspirin 75mg", "Bayer", "B789",
                LocalDate.of(2027, 5, 15), "Acetylsalicylic acid",
                0.5, 1.0, 800));
        medicineList.add(new Medicine("Cetirizine 10mg", "Dr. Reddy's", "C101",
                LocalDate.of(2025, 10, 28), "Cetirizine Dihydrochloride",
                0.2, 0.5, 1200));
    }

    // --- User Methods ---

    /**
     * Finds a user by username and validates the password.
     */
    public static User findUser(String username, String password) {
        for (User user : userList) {
            if (user.getUsername().equals(username) && user.checkPassword(password)) {
                return user;
            }
        }
        return null; // User not found or password incorrect
    }

    // --- Medicine Methods ---

    /**
     * Returns a copy of the medicine list to prevent external modification.
     */
    public static List<Medicine> getAllMedicines() {
        return new ArrayList<>(medicineList);
    }

    /**
     * Adds a new medicine to the list.
     */
    public static void addMedicine(Medicine medicine) {
        medicineList.add(medicine);
    }

    /**
     * Finds a medicine by its name (case-insensitive).
     */
    public static Medicine findMedicineByName(String name) {
        for (Medicine med : medicineList) {
            if (med.getName().equalsIgnoreCase(name)) {
                return med;
            }
        }
        return null;
    }

    /**
     * Deletes a medicine from the list.
     */
    public static void deleteMedicine(Medicine medicine) {
        medicineList.remove(medicine);
    }

    /**
     * Returns a list of medicines expiring on or before the given date.
     */
    public static List<Medicine> getExpiringMedicines(LocalDate beforeDate) {
        return medicineList.stream()
                .filter(med -> !med.getExpiryDate().isAfter(beforeDate))
                .collect(Collectors.toList());
    }
}