import java.util.ArrayList;

public class MainClass {
    public static void main(String[] args) {
        ArrayList<String> input = Interact.getInput(); // 返回所有输入组成的数组
        String prepInput;
        Preprocessor preprocessor;

        if (input.get(0).equals("0")) {
            preprocessor = new Preprocessor(input.get(1));
        }
        else {
            int i = 1;
            ArrayList<String> defineStr = new ArrayList<>();
            for (i = 1; i < 4; i++) {
                preprocessor = new Preprocessor(input.get(i));
                defineStr.add(preprocessor.getString());
            }
            Definer.defineFunc(defineStr);
            preprocessor = new Preprocessor(input.get(4));
        }
        prepInput = preprocessor.getString();

        Lexer lexer = new Lexer(prepInput);
        Parser parser = new Parser(lexer);

        Expr expr = parser.parseExpr();
        Poly poly = expr.toPoly();

        String resExpr = poly.polyToString();
        Interact.printOutput(resExpr);
    }
}
