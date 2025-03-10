import java.util.ArrayList;
import java.util.Scanner;

public class Interact {
    private static final ArrayList<String> input = new ArrayList<>();

    public static ArrayList<String> getInput() {
        Scanner scanner = new Scanner(System.in);
        input.add(scanner.nextLine());

        if (input.get(0).equals("0")) {
            input.add(scanner.nextLine());
        }
        else {
            int i = 4;
            while (i > 0) {
                input.add(scanner.nextLine());
                i--;
            }
        }
        return input;
    }

    public static void printOutput(String output) {
        System.out.println(output);
    }
}
