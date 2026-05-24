import java.sql.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws SQLException {
        Scanner scan = new Scanner(System.in);
        lab3 a = new lab3();
        a.sozd();
        while (true) {
            System.out.println("Выберите действие");
            System.out.println("1.Ввести числа");
            System.out.println("2.Вывести числа");
            System.out.println("3.Вывести числа в таблицу");
            System.out.println("4.Вывести таблицу в массив чисел");
            System.out.println("5.Вывод всех таблиц");
            System.out.println("6.Вывод данных в excel");
            System.out.println("0.Завершение работы");
            int vib = scan.nextInt();
            if (vib == 0) break;
            if (vib == 1) a.zadan();
            if (vib == 2) a.viv();
            if (vib == 3) a.zap();
            if (vib == 4) a.otkr();
            if (vib == 5) a.tabli();
            if (vib == 6) a.exel();
        }
    }
}

class lab3 {
    int[] chisla = new int[6];
    Scanner scan = new Scanner(System.in);
    String tablename;
    Statement stat;
    Connection conn;

    void sozd() throws SQLException {
        Scanner scan = new Scanner(System.in);
        String url = "jdbc:postgresql://localhost:5432/postgres";
        System.out.println("Введите название таблицы");
        tablename = scan.nextLine();
        try {
            conn = DriverManager.getConnection(url, "postgres", "postgres");
            System.out.println("Подключение прошло успешно");
        } catch (SQLException e) {
            System.out.println("Не удалось подключиться к базе данных");
            System.out.println(e);
        }
        if (conn == null) System.out.println("Нет подключения к БД");
        stat = conn.createStatement();
    }

    void zadan() {
        for (int i = 0; i < 6; i++) {
            System.out.print("Введите число: ");
            if (scan.hasNextInt()) {
                int number = scan.nextInt();
                chisla[i] = number;
                System.out.println(number + " - это целое число");
            } else if (scan.hasNextLong()) {
                long number = scan.nextLong();
                chisla[i] = (int) number;
                System.out.println(number + " - это целое число");
            } else {
                System.out.println("Это НЕ целое число!");
                scan.next();
                i--;
                continue;
            }
            if (chisla[i] % 2 == 0) System.out.println("Чётное число");
            else System.out.println("Нечётное число");
        }
    }

    void viv() {
        for (int i = 0; i < 6; i++) {
            System.out.println(chisla[i] + " - " + (chisla[i] % 2 == 0 ? "чётное" : "нечётное"));
        }
    }

    void zap() throws SQLException {
        stat.executeUpdate("CREATE TABLE IF NOT EXISTS " + tablename + " (tt1 INT)");
        System.out.println("Таблица '" + tablename + "' создана");
        stat.executeUpdate("DELETE FROM " + tablename);
        PreparedStatement ps = conn.prepareStatement("INSERT INTO " + tablename + " (tt1) VALUES (?)");
        for (int i = 0; i < 6; i++) {
            ps.setInt(1, chisla[i]);
            ps.executeUpdate();
        }
        System.out.println("Таблица заполнена 6 строками данных!");
        ps.close();
    }

    void otkr() throws SQLException {
        ResultSet rs = stat.executeQuery("SELECT tt1 FROM " + tablename);
        int i = 0;
        while (rs.next() && i < 6) { chisla[i] = rs.getInt("tt1"); i++; }
        System.out.println("Загружено " + i + " строк из таблицы в массив");
        rs.close();
    }

    void tabli() throws SQLException {
        ResultSet rs = stat.executeQuery("SELECT table_name FROM information_schema.tables " +
                "WHERE table_schema = 'public' AND table_type = 'BASE TABLE' ORDER BY table_name");
        System.out.println("\n=== Список всех таблиц в базе данных ===");
        int count = 0;
        while (rs.next()) { count++; System.out.println(count + ". " + rs.getString("table_name")); }
        if (count == 0) System.out.println("Таблиц не найдено");
        else System.out.println("Всего таблиц: " + count);
        rs.close();
    }

    void exel() throws SQLException {
        ResultSet rs = stat.executeQuery("SELECT tt1 FROM " + tablename);
        String filePath = System.getProperty("user.home") + "/Desktop/table_" + tablename + ".csv";
        try (java.io.FileWriter writer = new java.io.FileWriter(filePath, false)) {
            writer.write("num;chis;chet\n");
            int rowNum = 1;
            while (rs.next()) {
                int number = rs.getInt("tt1");
                String parity = (number % 2 == 0) ? "chet" : "nechet";
                writer.write(rowNum + ";" + number + ";" + parity + "\n");
                rowNum++;
            }
            System.out.println("\nТаблица '" + tablename + "' успешно экспортирована в Excel!");
            System.out.println("Файл сохранён: " + filePath);
            System.out.println("Откройте файл в Excel (разделитель - точка с запятой)");
        } catch (java.io.IOException e) {
            System.out.println("Ошибка при создании файла: " + e.getMessage());
        } finally {
            rs.close();
        }
    }
}