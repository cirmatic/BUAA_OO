import java.util.ArrayList;

public class Function implements Factor {
    private final Expr expr;

    public Function(Number depth, ArrayList<Factor> actualParas) {
        expr = Definer.callFunc(depth, actualParas);
    }

    public Poly toPoly() {
        return expr.toPoly();
    }

    @Override
    public String toString() {
        return "(" + expr.toString() + ")"; // 防止三角函数内出现Expr
    }
}
