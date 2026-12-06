import java.util.*;

public class Day13 {
    static String cleanEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    static String[] splitName(String name) {
        return name.trim().split("\\s+", 2);
    }

    static String maskPhone(String phone) {
        int hidden = Math.max(0, phone.length() - 4);
        return "*".repeat(hidden) + phone.substring(hidden);
    }

    public static void main(String[] args) {
        System.out.println("Task 1");
        Customer a = new Customer(" PRIYA@example.com ");
        Customer b = new Customer("priya@example.com");
        Customer c = new Customer("arun@example.com");

        HashSet<Customer> customers = new HashSet<>();
        customers.add(a);
        customers.add(b);
        customers.add(c);
        System.out.println(customers);
        System.out.println("3 entries, " + customers.size() + " unique customers");
        System.out.println("Equal objects must have equal hash codes. Equal hash codes can also occur for different objects.");

        System.out.println("\nTask 2");
        CustomerRecord r1 = new CustomerRecord(" PRIYA@example.com ");
        CustomerRecord r2 = new CustomerRecord("priya@example.com");
        System.out.println("Class equals: " + a.equals(b));
        System.out.println("Record equals: " + r1.equals(r2));
        System.out.println("Class hash codes equal: " + (a.hashCode() == b.hashCode()));
        System.out.println("Record hash codes equal: " + (r1.hashCode() == r2.hashCode()));
        System.out.println(a);
        System.out.println(r1);
        System.out.println("The record generates equals, hashCode and toString using email.");

        System.out.println("\nTask 3");
        String name = "  Priya Sharma  ";
        String trimmed = name.trim();
        System.out.println("Original: [" + name + "]");
        System.out.println("Trimmed: [" + trimmed + "]");
        System.out.println(cleanEmail(" PRIYA@example.com "));
        System.out.println(Arrays.toString(splitName(name)));
        System.out.println(maskPhone("9876543210"));

        String s1 = "Priya";
        String s2 = "Priya";
        String s3 = new String("Priya");
        System.out.println("Two literals with ==: " + (s1 == s2));
        System.out.println("Literal and new String with ==: " + (s1 == s3));
        System.out.println("Literal and new String with equals: " + s1.equals(s3));

        System.out.println("\nTask 4");
        Notifier email = new EmailNotifier();
        Notifier sms = new SmsNotifier();
        email.welcome();
        sms.welcome();

        System.out.println("\nTask 5");
        System.out.println("A marker interface has no methods. Exportable marks customers for export.");
        System.out.println("Can export: " + (a instanceof Exportable));
        System.out.println("A functional interface has one abstract method. A lambda can implement it.");
        Cleaner cleaner = value -> cleanEmail(value);
        System.out.println(cleaner.clean(" ARUN@example.com "));
    }
}

final class Customer implements Exportable {
    private final String email;

    Customer(String email) {
        this.email = Day13.cleanEmail(email);
    }

    public boolean equals(Object obj) {
        if (obj instanceof Customer other) {
            return email.equals(other.email);
        }
        return false;
    }

    public int hashCode() {
        return email.hashCode();
    }

    public String toString() {
        return "Customer[email=" + email + "]";
    }
}

record CustomerRecord(String email) {
    CustomerRecord {
        email = Day13.cleanEmail(email);
    }
}

interface Notifier {
    void send(String msg);

    default void welcome() {
        send(format("Welcome!"));
    }

    static String format(String msg) {
        return "[CRM] " + msg;
    }
}

class EmailNotifier implements Notifier {
    public void send(String msg) {
        System.out.println("Email: " + msg);
    }
}

class SmsNotifier implements Notifier {
    public void send(String msg) {
        System.out.println("SMS: " + msg);
    }
}

interface Exportable {
}

@FunctionalInterface
interface Cleaner {
    String clean(String value);
}
