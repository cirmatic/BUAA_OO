public class SubExpr implements Factor {
    private final Expr expr;
    private final int exp;

    public SubExpr(Expr expr, String exp) {
        this.expr = expr;
        this.exp = Integer.parseInt(exp);
    }

    public Expr getExpr() {
        return this.expr;
    }

    public int getExp() {
        return this.exp;
    }

    public Poly toPoly() {
        return this.expr.toPoly().pow(this.exp);
    }

    @Override
    public String toString() {
        return "(" + expr.toString() + ")" + "^" + exp;
    }
}
