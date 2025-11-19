import java.util.ArrayList;

public class Expr {
    private final ArrayList<Term> terms;

    public Expr() {
        this.terms = new ArrayList<>();
    }

    public static Expr mergeExpr(Expr expr1, Expr expr2) {
        if (expr1 == null) {
            return expr2;
        }
        if (expr2 == null) {
            return expr1;
        }
        Expr expr = new Expr();
        expr1.terms.forEach(expr::addTerm);
        expr2.terms.forEach(expr::addTerm);
        return expr;
    }

    public void addTerm(Term term) {
        this.terms.add(term);
    }

    public Poly toPoly() {
        Poly poly = new Poly();
        for (Term it : this.terms) {
            poly = poly.add(it.toPoly());
        }
        return poly;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Term term : terms) {
            sb.append(term.toString());
        }
        return sb.toString();
    }

    public Expr derive() {
        Expr expr = new Expr();
        for (Term it : this.terms) {
            expr = Expr.mergeExpr(expr, it.derive());
        }
        return expr;
    }

    public void negate() {
        for (Term it : this.terms) {
            it.negate();
        }
    }
}
