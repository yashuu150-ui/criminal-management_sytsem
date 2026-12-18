import java.io.*;
import java.util.*;

public class CriminalManager {
    private final String FILE_NAME = "criminals.txt";

    public List<Criminal> loadCriminals() {
        List<Criminal> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                list.add(Criminal.fromString(line));
            }
        } catch (IOException e) {
            
        }
        return list;
    }

    public void saveCriminals(List<Criminal> criminals) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Criminal cr : criminals) {
                writer.write(cr.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving data.");
        }
    }

    public int generateId(List<Criminal> list) {
        return list.stream().mapToInt(Criminal::getId).max().orElse(0) + 1;
    }
}
