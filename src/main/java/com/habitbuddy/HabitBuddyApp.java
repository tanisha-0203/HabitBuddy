package com.habitbuddy;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.time.LocalDate;
import java.util.*;

public class HabitBuddyApp {
    private static final Scanner scanner = new Scanner(System.in);
    private static User currentUser = null;
    private static SessionFactory sessionFactory;

    public static void main(String[] args) {
        sessionFactory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(User.class)
                .addAnnotatedClass(Habit.class)
                .addAnnotatedClass(HabitHistory.class)
                .buildSessionFactory();

        while (true) {
            if (currentUser == null) {
                showWelcomeMenu();
            } else {
                showMainMenu();
            }
        }
    }

    private static void showWelcomeMenu() {
        System.out.println("\nWelcome to HabitBuddy!");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("3. Exit");
        System.out.print("> ");
        String choice = scanner.nextLine();
        switch (choice) {
            case "1":
                register();
                break;
            case "2":
                login();
                break;
            case "3":
                sessionFactory.close();
                System.exit(0);
        }
    }

    private static void register() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            User user = new User(username, password);
            session.persist(user);
            session.getTransaction().commit();
            System.out.println("User registered successfully!");
        } catch (Exception e) {
            System.out.println("Username already exists or error occurred.");
        }
    }

    private static void login() {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        try (Session session = sessionFactory.openSession()) {
            User user = session.createQuery("FROM User WHERE username = :u AND password = :p", User.class)
                    .setParameter("u", username)
                    .setParameter("p", password)
                    .uniqueResult();
            if (user != null) {
                currentUser = user;
                System.out.println("Login successful!");
            } else {
                System.out.println("Invalid credentials.");
            }
        }
    }

    private static void showMainMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Add Habit");
        System.out.println("2. View Habits");
        System.out.println("3. Mark Habit as Completed");
        System.out.println("4. View Habit History");
        System.out.println("5. View Statistics");
        System.out.println("6. Delete Habit");
        System.out.println("7. Help");
        System.out.println("8. Logout");
        System.out.print("> ");
        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                addHabit();
                break;
            case "2":
                viewHabits();
                break;
            case "3":
                markHabitCompleted();
                break;
            case "4":
                viewHabitHistory();
                break;
            case "5":
                viewStatistics();
                break;
            case "6":
                deleteHabit();
                break;
            case "7":
                showHelp();
                break;
            case "8":
                currentUser = null;
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
                break;

        }
    }

    private static void addHabit() {
        System.out.print("Habit name: ");
        String name = scanner.nextLine();

        // Let user choose from predefined categories
        System.out.println("Choose Category:");
        for (int i = 0; i < Category.values().length; i++) {
            System.out.printf("%d. %s\n", i + 1, Category.values()[i]);
        }
        System.out.print("> ");
        int choice;
        try {
            choice = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
            return;
        }
        if (choice < 1 || choice > Category.values().length) {
            System.out.println("Invalid category choice.");
            return;
        }

        Category category = Category.values()[choice - 1]; // get enum based on user choice

        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            Habit habit = new Habit(name, category, currentUser); // use enum instead of String
            session.persist(habit);
            session.getTransaction().commit();
            System.out.println("Habit added!");
        }
    }

    private static void viewHabits() {
        try (Session session = sessionFactory.openSession()) {
            List<Habit> habits = session.createQuery("FROM Habit WHERE user.id = :uid", Habit.class)
                    .setParameter("uid", currentUser.getId())
                    .list();
            System.out.println("Your Habits:");
            int idx = 1;
            for (Habit h : habits) {
                System.out.printf("%d. %s [%s]\n", idx++, h.getName(), h.getCategory());
            }
        }
    }

    private static void markHabitCompleted() {
        try (Session session = sessionFactory.openSession()) {
            List<Habit> habits = session.createQuery("FROM Habit WHERE user.id = :uid", Habit.class)
                    .setParameter("uid", currentUser.getId())
                    .list();
            if (habits.isEmpty()) {
                System.out.println("No habits found.");
                return;
            }
            int idx = 1;
            for (Habit h : habits) {
                System.out.printf("%d. %s\n", idx++, h.getName());
            }
            System.out.print("Select habit to mark as completed: ");
            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                return;
            }

            if (choice < 1 || choice > habits.size()) {
                System.out.println("Invalid choice.");
                return;
            }
            Habit habit = habits.get(choice - 1);
            session.beginTransaction();
            HabitHistory history = new HabitHistory(habit, LocalDate.now(), true);
            session.persist(history);
            session.getTransaction().commit();
            System.out.println("Habit marked as completed for today!");
        }
    }

    private static void viewHabitHistory() {
        try (Session session = sessionFactory.openSession()) {
            List<Habit> habits = session.createQuery("FROM Habit WHERE user.id = :uid", Habit.class)
                    .setParameter("uid", currentUser.getId())
                    .list();
            if (habits.isEmpty()) {
                System.out.println("No habits found.");
                return;
            }
            int idx = 1;
            for (Habit h : habits) {
                System.out.printf("%d. %s\n", idx++, h.getName());
            }
            System.out.print("Select habit to view history: ");
            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                return;
            }

            if (choice < 1 || choice > habits.size()) {
                System.out.println("Invalid choice.");
                return;
            }
            Habit habit = habits.get(choice - 1);
            List<HabitHistory> history = session.createQuery(
                    "FROM HabitHistory WHERE habit.id = :hid ORDER BY entryDate DESC", HabitHistory.class)
                    .setParameter("hid", habit.getId())
                    .list();
            System.out.println("Habit History for " + habit.getName() + ":");
            for (HabitHistory h : history) {
                String status = h.isCompleted() ? "Done" : "[X]";
                System.out.printf("%s %s\n", h.getDate(), status);
            }
        }
    }

    private static void viewStatistics() {
        try (Session session = sessionFactory.openSession()) {
            List<Habit> habits = session.createQuery("FROM Habit WHERE user.id = :uid", Habit.class)
                    .setParameter("uid", currentUser.getId())
                    .list();
            System.out.println("Statistics:");
            System.out.println("-------------------------------");
            System.out.println("Habit         | Completion Rate");
            System.out.println("-------------------------------");
            for (Habit habit : habits) {
                List<HabitHistory> history = session.createQuery(
                        "FROM HabitHistory WHERE habit.id = :hid", HabitHistory.class)
                        .setParameter("hid", habit.getId())
                        .list();
                int total = history.size();
                int completed = (int) history.stream().filter(HabitHistory::isCompleted).count();
                int rate = (total == 0) ? 0 : (completed * 100 / total);
                String bar = "[" + "#".repeat(rate / 10) + "-".repeat(10 - rate / 10) + "] " + rate + "%";
                System.out.printf("%-13s | %s\n", habit.getName(), bar);
            }
            System.out.println("-------------------------------");
            // Longest streak calculation
            int longestStreak = 0;
            String longestHabit = "";
            for (Habit habit : habits) {
                List<HabitHistory> history = session.createQuery(
                        "FROM HabitHistory WHERE habit.id = :hid ORDER BY entryDate ASC", HabitHistory.class)
                        .setParameter("hid", habit.getId())
                        .list();
                int streak = 0, maxStreak = 0;
                for (HabitHistory h : history) {
                    if (h.isCompleted()) {
                        streak++;
                        if (streak > maxStreak)
                            maxStreak = streak;
                    } else {
                        streak = 0;
                    }
                }
                if (maxStreak > longestStreak) {
                    longestStreak = maxStreak;
                    longestHabit = habit.getName();
                }
            }
            System.out.printf("Longest Streak: %s (%d %s)\n",
                    longestHabit,
                    longestStreak,
                    (longestStreak == 1 ? "day" : "days"));

        }
    }

    private static void deleteHabit() {
        try (Session session = sessionFactory.openSession()) {
            List<Habit> habits = session.createQuery("FROM Habit WHERE user.id = :uid", Habit.class)
                    .setParameter("uid", currentUser.getId())
                    .list();
            if (habits.isEmpty()) {
                System.out.println("No habits found.");
                return;
            }
            int idx = 1;
            for (Habit h : habits) {
                System.out.printf("%d. %s [%s]\n", idx++, h.getName(), h.getCategory());
            }
            System.out.print("Select habit to delete: ");
            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                return;
            }

            if (choice < 1 || choice > habits.size()) {
                System.out.println("Invalid choice.");
                return;
            }
            Habit habit = habits.get(choice - 1);
            session.beginTransaction();

            // First delete habit history
            session.createQuery("DELETE FROM HabitHistory WHERE habit.id = :hid")
                    .setParameter("hid", habit.getId())
                    .executeUpdate();

            // Then delete habit itself
            session.remove(habit);
            session.getTransaction().commit();
            System.out.println("Habit deleted successfully!");
        }
    }

    private static void showHelp() {
        System.out.println("\nHabitBuddy Help:");
        System.out.println("1. Add Habit - Add a new habit for tracking");
        System.out.println("2. View Habits - See your habits and categories");
        System.out.println("3. Mark Habit as Completed - Mark a habit as done for today");
        System.out.println("4. View Habit History - View past completion of a habit");
        System.out.println("5. View Statistics - See completion rates and streaks");
        System.out.println("6. Delete Habit - Permanently delete a habit");
        System.out.println("7. Help - Show this help menu");
        System.out.println("8. Logout - Log out of your account");
    }

}