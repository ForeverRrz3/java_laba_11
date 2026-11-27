import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ArrayList<Performance> performances = loadPerformances();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n1. Показать афишу");
            System.out.println("2. Добавить спектакль");
            System.out.println("3. Найти по названию");
            System.out.println("4. Найти по дате");
            System.out.println("0. Выход");
            System.out.print("Выберите пункт: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                showPerformances(performances);
            } else if (choice.equals("2")) {
                addPerformance(performances, scanner);
            } else if (choice.equals("3")) {
                searchByTitle(performances, scanner);
            } else if (choice.equals("4")) {
                searchByDate(performances, scanner);
            } else if (choice.equals("0")) {
                break;
            } else {
                System.out.println("Такого выбора нет");
            }
        }
    }

    public static ArrayList<Performance> loadPerformances() {
        ArrayList<Performance> performances = new ArrayList<>();
        File file = new File("afisha.txt");
        if (!file.exists()) {
            return performances;
        }

        try (Scanner fileScanner = new Scanner(file, "UTF-8")) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\s+", 5);
                if (parts.length < 5) {
                    System.out.println("Не удалось прочитать строку: " + line);
                    continue;
                }

                try {
                    int day = Integer.parseInt(parts[0]);
                    int month = Integer.parseInt(parts[1]);
                    int year = Integer.parseInt(parts[2]);
                    if (year < 100) {
                        year += 2000;
                    }
                    performances.add(new Performance(day, month, year, parts[3], parts[4]));
                } catch (NumberFormatException e) {
                    System.out.println("Не удалось прочитать строку: " + line);
                }

            }
        } catch (FileNotFoundException e) {
            System.out.println("Файл не найдкн");
        }
        return performances;
    }

    public static void showPerformances(ArrayList<Performance> performances) {
        if (performances.isEmpty()) {
            System.out.println("Спектакли не найдены");
        }
        for (Performance performance : performances) {
            System.out.println(performance);
        }
    }

    public static void addPerformance(ArrayList<Performance> performances, Scanner scanner) {
        try {
            System.out.print("День: ");
            int day = Integer.parseInt(scanner.nextLine());
            System.out.print("Месяц: ");
            int month = Integer.parseInt(scanner.nextLine());
            System.out.print("Год: ");
            int year = Integer.parseInt(scanner.nextLine());
            if (year >= 0 && year < 100) {
                year += 2000;
            }
            if (year < 1 || year > 2030) {
                throw new DateTimeException("Неверный год");
            }
            LocalDate.of(year, month, day);

            System.out.print("Время в формате чч:мм : ");
            String time = scanner.nextLine().trim();
            LocalTime.parse(time);

            System.out.print("Название: ");
            String title = scanner.nextLine().trim();
            if (title.isEmpty()) {
                System.out.println("Название не должно быть пустым");
                return;
            }

            Performance performance = new Performance(day, month, year, time, title);
            performances.add(performance);

            if (savePerformances(performances)) {
                System.out.println("Спектакль добавлен.");
            } else {
                performances.remove(performance);
            }
        } catch (NumberFormatException e) {
            System.out.println("День, месяц и год нужно вводить числами.");
        } catch (DateTimeException e) {
            System.out.println("Неверная дата или время");

        }
    }

    public static boolean savePerformances(ArrayList<Performance> performances) {
        try (PrintWriter writer = new PrintWriter("afisha.txt", "UTF-8")) {
            for (Performance performance : performances) {
                writer.println(performance);
            }
            if (writer.checkError()) {
                System.out.println("Не удалось сохранить афишу.");
                return false;
            }
            return true;
        } catch (IOException e) {
            System.out.println("Не удалось сохранить афишу " + e.getMessage());
            return false;
        }
    }

    public static void searchByTitle(ArrayList<Performance> performances, Scanner scanner) {
         System.out.print("Название или часть названия: ");

        String title = scanner.nextLine().trim();
        if (title.isEmpty()) {
            System.out.println("Название или часть названия не должно быть пустым");
            return;
        }

        ArrayList<Performance> results = new ArrayList<>();
        for (Performance performance : performances) {
            if (performance.getTitle().toLowerCase().contains(title.toLowerCase())) {
                results.add(performance);
            }
        }
        saveResults("Название: " + title, results);
    }

    public static void searchByDate(ArrayList<Performance> performances, Scanner scanner) {
        try {
            System.out.print("День: ");
            int day = Integer.parseInt(scanner.nextLine());
            System.out.print("Месяц: ");
            int month = Integer.parseInt(scanner.nextLine());
            System.out.print("Год: ");
            int year = Integer.parseInt(scanner.nextLine());
            if (year >= 0 && year < 100) year += 2000;
            if (year < 1 || year > 2030) throw new DateTimeException("Неверный год");
            LocalDate.of(year, month, day);

            ArrayList<Performance> results = new ArrayList<>();
            for (Performance performance : performances) {
                if (performance.getDay() == day && performance.getMonth() == month && performance.getYear() == year) {
                    results.add(performance);
                };
            }

            saveResults("Дата: " + day + " " + month + " " + year, results);
        } catch (NumberFormatException e) {
            System.out.println("День, месяц и год нужно вводить числами ");
        } catch (DateTimeException e) {
            System.out.println("Неверная дата");

        }
    }

    public static void saveResults(String type, ArrayList<Performance> results) {
        try (PrintWriter writer = new PrintWriter("search_results.txt", "UTF-8")) {
            writer.println(type);
            for (Performance performance : results) {
                writer.println(performance);
            }
            if (writer.checkError()) {
                System.out.println("Не удалось записать результаты");
                return;
            }
            showPerformances(results);
            System.out.println("Результаты в search_results.txt");
        } catch (IOException e) {
            System.out.println("Не удалось записать результаты: " + e.getMessage());
        }
    }

}
