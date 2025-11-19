import java.math.BigInteger;
import java.util.HashMap;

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
        if (this.exp == 0) {
            Poly poly = new Poly();
            Unit unit = new Unit(new BigInteger("1"), 0, new HashMap<>(), new HashMap<>());
            poly.addUnit(unit);
            return poly;
        }
        else {
            return this.expr.toPoly().pow(this.exp);
        }
    }

    @Override
    public String toString() {
        return "(" + expr.toString() + ")" + "^" + exp;
    }

    public Term derive() {
        Term term = new Term("+");
        if (this.exp == 0) {
            term.addFactor(new Number("0"));
        }
        else {
            term.addFactor(new Number(String.valueOf(this.exp)));
            term.addFactor(new SubExpr(this.expr, String.valueOf(this.exp - 1)));

            Expr deExpr = this.expr.derive();
            term.addFactor(new SubExpr(deExpr, "1"));
        }
        return term;
    }
}
