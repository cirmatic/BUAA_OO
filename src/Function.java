import java.util.ArrayList;

public class Function implements Factor {
    private final Expr expr;

    public Function(Number depth, String funcName, ArrayList<Factor> actualParas) {
        expr = Definer.callRecurFunc(depth, funcName, actualParas);
    }

    public Function(String funcName, ArrayList<Factor> actualParas) {
        expr = Definer.callNormalFunc(funcName, actualParas);
    }

    public Poly toPoly() {
        return expr.toPoly();
    }

    @Override
    public String toString() {
        return "(" + expr.toString() + ")"; // 防止三角函数内出现Expr
    }

    public Term derive() {
        Term term = new Term("+");
        term.addFactor(new SubExpr(this.expr.derive(), "1"));
        return term;
    }
}
