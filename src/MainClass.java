import java.util.ArrayList;

public class MainClass {
    public static void main(String[] args) {
        ArrayList<String> input = Interact.getInput(); // 返回所有输入组成的数组
        String prepInput = Interact.preprocess(input);

        Lexer lexer = new Lexer(prepInput);
        Parser parser = new Parser(lexer);

        Expr expr = parser.parseExpr();
        Poly poly = expr.toPoly();

        String resExpr = poly.polyToString();
        Interact.printOutput(resExpr);
    }
}
