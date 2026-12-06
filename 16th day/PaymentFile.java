import java.io.*;
import java.nio.file.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public class PaymentFile {
    static class PaymentException extends Exception {
        PaymentException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static class ValidationException extends PaymentException {
        ValidationException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static class InvalidAmountException extends ValidationException {
        InvalidAmountException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static class ReconciliationException extends PaymentException {
        ReconciliationException(String message) {
            super(message, null);
        }
    }

    record Payment(String mode, BigDecimal amount) {}

    static class Audit implements AutoCloseable {
        BufferedWriter writer;

        Audit() throws IOException {
            writer = Files.newBufferedWriter(Path.of("payment_audit.txt"));
        }

        void write(String message) throws IOException {
            writer.write(message);
            writer.newLine();
        }

        public void close() throws IOException {
            writer.close();
            System.out.println("Audit closed");
        }
    }

    static Payment readPayment(String line) throws PaymentException {
        String[] parts = line.split(",", -1);
        if (parts.length != 3) throw new ValidationException("Expected three fields", null);

        BigDecimal amount;
        try {
            amount = new BigDecimal(parts[2]);
        } catch (NumberFormatException e) {
            throw new InvalidAmountException("Invalid number " + parts[2], e);
        }
        if (amount.signum() <= 0) throw new InvalidAmountException("Amount must be positive", null);
        if (!Set.of("UPI", "Card", "Bank").contains(parts[1])) {
            throw new ReconciliationException("Unknown payment mode " + parts[1]);
        }
        return new Payment(parts[1], amount);
    }

    static void log(Audit audit, List<String> errors, int row, PaymentException e) throws IOException {
        String type = e.getClass().getSimpleName();
        errors.add(type);
        String message = "Row " + row + " " + type + ": " + e.getMessage();
        if (e.getCause() != null) message += " (" + e.getCause().getClass().getSimpleName() + ")";
        audit.write(message);
    }

    public static void main(String[] args) {
        List<Payment> payments = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        System.out.println("Task 1 - Read payment rows");
        try (BufferedReader reader = new BufferedReader(Files.newBufferedReader(Path.of("payments.csv"))) {
                 public void close() throws IOException {
                     super.close();
                     System.out.println("Reader closed");
                 }
             };
             Audit audit = new Audit()) {
            reader.readLine();
            String line;
            int row = 0;
            while ((line = reader.readLine()) != null) {
                row++;
                try {
                    payments.add(readPayment(line));
                } catch (InvalidAmountException e) {
                    log(audit, errors, row, e);
                } catch (ValidationException e) {
                    log(audit, errors, row, e);
                } catch (ReconciliationException e) {
                    log(audit, errors, row, e);
                } catch (PaymentException e) {
                    log(audit, errors, row, e);
                }
            }
            System.out.println("Rows read: " + row + ", valid: " + payments.size());
            System.out.println("Task 2 - Closing order");
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
            return;
        }

        System.out.println("Task 3 - Catch child exceptions before PaymentException");
        System.out.println("Task 4 - Report each bad row and use specific catch blocks.");
        System.out.println("The audit records failures so they are visible. IOException handles file errors.");

        System.out.println("Task 5");
        System.out.println("Failures: " + errors.stream().collect(Collectors.groupingBy(
                type -> type, TreeMap::new, Collectors.counting())));
        System.out.println("Totals: " + payments.stream().collect(Collectors.groupingBy(
                Payment::mode, TreeMap::new,
                Collectors.reducing(BigDecimal.ZERO, Payment::amount, BigDecimal::add))));
    }
}
