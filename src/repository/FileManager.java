package repository;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.FileWriter;
import java.io.BufferedReader;
import java.util.ArrayList;

public class FileManager {

    private static void ensureDataDirectory() {
        File dir = new File("data");
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public static void createFile(String fileName) {
        ensureDataDirectory();
        File file = new File("data/" + fileName);
        try {
            if (file.createNewFile()) {
                System.out.println("file created successfully! ");
            } else {
                System.out.println(" file already exists!");
            }
        } catch (IOException e) {
            System.out.println("An error occurred: " + e.getMessage());
        }
    }

    public static void writeFile(String fileName, String data) {
        ensureDataDirectory();
        try (FileWriter writer = new FileWriter("data/" + fileName)) {
            writer.write(data + "\n");
            System.out.println("Data written successfully!");
        } catch (IOException e) {
            System.out.println("An error occurred: " + e.getMessage());
        }
    }

    public static void appendFile(String fileName, String data) {
        ensureDataDirectory();
        try (FileWriter writer = new FileWriter("data/" + fileName, true)) {
            writer.write(data + "\n");
            System.out.println("Data appended successfully!");
        } catch (IOException e) {
            System.out.println("An error occurred: " + e.getMessage());
        }
    }

    public static void readFile(String fileName) {
        try (BufferedReader reader = new BufferedReader(new FileReader("data/" + fileName))) {
            String line = reader.readLine();
            while (line != null) {
                System.out.println(line);
                line = reader.readLine();
            }
        } catch (IOException e) {
            System.out.println("An error occurred: " + e.getMessage());
        }
    }

    public static boolean fileExists(String fileName) {
        File file = new File("data/" + fileName);
        return file.exists();
    }

    public static ArrayList<String> readAllLines(String fileName) {
        ArrayList<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("data/" + fileName))) {
            String line = reader.readLine();
            while (line != null) {
                lines.add(line);
                line = reader.readLine();
            }
        } catch (IOException e) {
            System.out.println("An error occurred " + e.getMessage());
        }
        return lines;
    }
}
