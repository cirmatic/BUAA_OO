import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;

public class Term {
    private final ArrayList<Factor> factors;
    private String signal;

    public Term(String signal) {
        this.signal = signal;
        this.factors = new ArrayList<>();
    }

    public void addFactor(Factor factor) {
        this.factors.add(factor);
    }

    public static Term mergeTerm(Term term1, Term term2) {
        if (term1 == null) {
            return term2;
        }
        if (term2 == null) {
            return term1;
        }
        Term term;
        if (term1.signal.equals(term2.signal)) {
            term = new Term("+");
        }
        else {
            term = new Term("-");
        }

        term1.factors.forEach(term::addFactor);
        term2.factors.forEach(term::addFactor);
        return term;
    }

    public Poly toPoly() {
        Poly poly = new Poly();
        Unit unit = new Unit(new BigInteger("1"), 0, new HashMap<>(), new HashMap<>());
        poly.addUnit(unit);
        for (Factor it : factors) {
            poly = poly.mul(it.toPoly());
        }
        if (this.signal.equals("-")) {
            poly = poly.negate();
        }
        return poly;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(signal);
        for (Factor factor : factors) {
            sb.append(factor.toString());
            sb.append("*");
        }
        sb.setLength(sb.length() - 1);
        return sb.toString();
    }

    public Expr derive() {
        Expr expr = new Expr();
        Term term;
        int i = 0;
        int j = 0;
        int len = this.factors.size();
        for (i = 0; i < len; i++) {
            term = factors.get(i).derive();
            for (j = 0; j < len; j++) {
                if (i != j) {
                    term.addFactor(factors. get(j));
                }
            }
            expr.addTerm(term);
        }

        if (this.signal.equals("-")) {
            expr.negate();
        }

        return expr;
    }

    public void negate() {
        if (this.signal.equals("+")) {
            this.signal = "-";
        }
        else {
            this.signal = "+";
        }
    }
}
