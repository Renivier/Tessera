import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;

public class Main {

    public static void main(String[] args) throws IOException{

        try (BinaryReader reader = new BinaryReader(new BufferedInputStream(new FileInputStream("test.dat")))) {
            System.out.println((reader.readString()));
            
            }


    }
    
}
