public class Derivation implements Factor {
    private final Expr expr;

    public Derivation(Expr expr) {
        this.expr = expr.derive();
    }

    @Override
    public String toString() {
        return "(" + expr.toString() + ")";
    }

    public Poly toPoly() {
        return expr.toPoly();
    }

    public Term derive() {
        Term term = new Term("+");
        term.addFactor(new SubExpr(expr.derive(), "1"));
        return term;
    }
}
