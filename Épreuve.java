import java.io.InputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;








public class Épreuve {
    public static void main(String[] args) {


        HashMap<Integer, String> hash = new HashMap<>(Map.of(
            10, "A",
            11, "B",
            12, "C", 
            13, "D", 
            14, "E", 
            15, "F"));


        


        try (InputStream input = Files.newInputStream(Path.of("any.dat"))) {
            int a = 0;
            while (a != -1) {
                a = input.read();
                System.out.print(a + " ");                
            }
    }
    catch (IOException e) {
        e.printStackTrace();
        }
    }
}