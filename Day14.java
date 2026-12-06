import java.util.*;

public class Day14 {
    public static void main(String[] args) {
        String[] names = {"Priya", "Arun", "Meena", "Ravi", "Divya"};
        String[] issues = {"Login failed", "Wi-Fi down", "Printer jam", "App freezes", "VPN error"};
        String[] groups = {"Account", "Network", "Hardware", "Software", "Network"};
        int[] priorities = {3, 3, 2, 1, 2};
        String[] times = {"09:10", "09:10", "09:20", "09:30", "09:40"};
        List<Ticket> tickets = new ArrayList<>();

        for (String user : names) {
            for (int i = 0; i < issues.length; i++) {
                tickets.add(new Ticket(tickets.size() + 1, user, issues[i],
                        groups[i], priorities[i], times[i], i == 2));
            }
        }

        for (String user : names) {
            tickets.add(new Ticket(tickets.size() + 1, user, "Login failed",
                    "Account", 3, "09:00", false));
        }

        // Task 1
        System.out.println("Task 1");
        System.out.println("Original ticket count: " + tickets.size());

        tickets.sort(Comparator.comparing((Ticket ticket) -> ticket.time)
                .thenComparingInt(ticket -> ticket.number));

        LinkedHashSet<Ticket> unique = new LinkedHashSet<>();
        for (Ticket ticket : tickets) {
            if (!unique.add(ticket)) {
                System.out.println("Duplicate removed: #" + ticket.number);
            }
        }
        System.out.println("Unique ticket count: " + unique.size());
        for (Ticket ticket : unique) {
            System.out.println(ticket);
        }

        // Task 2
        System.out.println("\nTask 2");
        List<Ticket> sorted = new ArrayList<>(unique);
        Comparator<Ticket> order = Comparator.comparing((Ticket ticket) -> ticket.priority)
                .reversed()
                .thenComparing(ticket -> ticket.time)
                .thenComparing(ticket -> ticket.number);
        sorted.sort(order);
        for (Ticket ticket : sorted) {
            System.out.println(ticket);
        }

        // Task 3
        System.out.println("\nTask 3");
        PriorityQueue<Ticket> queue = new PriorityQueue<>(order);
        for (Ticket ticket : sorted) {
            if (!ticket.resolved) {
                queue.offer(ticket);
            }
        }
        while (!queue.isEmpty()) {
            System.out.println("Served: " + queue.poll());
        }

        // Task 4
        System.out.println("\nTask 4");
        HashMap<String, Integer> categories = new HashMap<>();
        TreeMap<String, Integer> users = new TreeMap<>();
        for (Ticket ticket : sorted) {
            categories.put(ticket.category, categories.getOrDefault(ticket.category, 0) + 1);
            users.put(ticket.user, users.getOrDefault(ticket.user, 0) + 1);
        }
        System.out.println("Tickets per category: " + categories);
        System.out.println("Tickets per user: " + users);
        System.out.println("HashMap has no guaranteed key order. TreeMap sorts keys alphabetically here.");

        // Task 5
        System.out.println("\nTask 5");
        Iterator<Ticket> iterator = sorted.iterator();
        while (iterator.hasNext()) {
            Ticket ticket = iterator.next();
            if (ticket.resolved) {
                iterator.remove();
                System.out.println("Resolved ticket removed: #" + ticket.number);
            }
        }
        System.out.println("Remaining tickets: " + sorted.size());
        for (Ticket ticket : sorted) {
            System.out.println(ticket);
        }
        System.out.println("A for-each loop uses an iterator. Calling list.remove() during it can cause ConcurrentModificationException. Iterator.remove() keeps the iterator valid.");
    }
}

class Ticket {
    final int number;
    final String user;
    final String summary;
    final String category;
    final int priority;
    final String time;
    final boolean resolved;

    Ticket(int number, String user, String summary, String category,
           int priority, String time, boolean resolved) {
        this.number = number;
        this.user = user;
        this.summary = summary;
        this.category = category;
        this.priority = priority;
        this.time = time;
        this.resolved = resolved;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Ticket other) {
            return user.equals(other.user) && summary.equals(other.summary);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, summary);
    }

    @Override
    public String toString() {
        String status = resolved ? "Resolved" : "Open";
        return "#" + number + " | " + user + " | " + summary + " | " + category
                + " | Priority " + priority + " | " + time + " | " + status;
    }
}
