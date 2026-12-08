
public class ÉpreuveSecando {

        public static void main(String[] args) {

            System.out.print(toHexademical(1434));
    }

    public static String toHexademical(int number) {
        StringBuilder hex = new StringBuilder();

        while (number > 0) {
            int remainder = number % 16;
            char hexDigit = (char) (remainder < 10 ? '0' + remainder: 'A' + (remainder - 10));
            hex.append(hexDigit);
            number /= 16;
        }
        return hex.reverse().toString();
    }
    
}
