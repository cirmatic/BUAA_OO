import java.util.ArrayList;
import java.util.Scanner;

public class Interact {
    private static final ArrayList<String> input = new ArrayList<>();

    public static ArrayList<String> getInput() {
        int i = 0;
        Scanner scanner = new Scanner(System.in);

        input.add(scanner.nextLine());
        int normalNum = Integer.parseInt(input.get(0));
        for (i = 0; i < normalNum; i++) {
            input.add(scanner.nextLine());
        }

        input.add(scanner.nextLine());
        int recurNum = Integer.parseInt(input.get(normalNum + 1));
        if (recurNum == 1) {
            for (i = 0; i < 3; i++) {
                input.add(scanner.nextLine());
            }
        }
        input.add(scanner.nextLine());

        return input;
    }

    public static void printOutput(String output) {
        System.out.println(output);
    }

    public static String preprocess(ArrayList<String> input) {
        Preprocessor preprocessor;
        String prepInput;
        int i = 0;

        int normalNum = Integer.parseInt(input.get(0));
        if (normalNum > 0) {
            for (i = 1; i < normalNum + 1; i++) {
                preprocessor = new Preprocessor(input.get(i));
                Definer.defNormalFunc(preprocessor.getString());
            }
        }

        int recurNum = Integer.parseInt(input.get(normalNum + 1));
        if (recurNum == 1) {
            ArrayList<String> defineStr = new ArrayList<>();
            for (i = normalNum + 2; i < normalNum + 5; i++) {
                preprocessor = new Preprocessor(input.get(i));
                defineStr.add(preprocessor.getString());
            }
            Definer.defRecurFunc(defineStr);
            preprocessor = new Preprocessor(input.get(normalNum + 5));
        }
        else {
            preprocessor = new Preprocessor(input.get(normalNum + 2));
        }
        prepInput = preprocessor.getString();

        return prepInput;
    }
}
