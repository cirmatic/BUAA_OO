import java.math.BigInteger;
import java.util.HashMap;

public class Cos implements Factor {
    private final Factor factor;
    private final int exp;

    public Cos(Factor factor, String exp) {
        this.factor = factor;
        this.exp = Integer.parseInt(exp);
    }

    public Factor getFactor() {
        return this.factor;
    }

    public int getExp() {
        return this.exp;
    }

    public Poly toPoly() {
        Poly poly = new Poly();
        Unit unit;
        if (this.exp == 0) {
            unit = new Unit(new BigInteger("1"), 0, new HashMap<>(), new HashMap<>());
            poly.addUnit(unit);
            return poly;
        }
        Poly factorPoly = this.factor.toPoly();
        if (factorPoly.isZero()) {
            unit = new Unit(new BigInteger("1"), 0, new HashMap<>(), new HashMap<>());
            poly.addUnit(unit);
            return poly;
        }
        HashMap<Poly, BigInteger> cos = new HashMap<>();
        cos.put(factorPoly, new BigInteger(String.valueOf(this.exp)));
        unit = new Unit(new BigInteger("1"), 0, new HashMap<>(), cos);
        poly.addUnit(unit);
        return poly;
    }

    @Override
    public String toString() {
        return "cos(" + factor.toString() + ")" + "^" + exp;
    }

    public Term derive() {
        Term term = new Term("-"); // cos 求导一定有负号
        if (this.exp == 0) {
            term.addFactor(new Number("0"));
            return term;
        }

        if (this.exp > 1) {
            term.addFactor(new Number(String.valueOf(this.exp)));
            term.addFactor(new Cos(this.factor, String.valueOf(this.exp - 1)));
        }
        term.addFactor(new Sin(this.factor, "1"));
        term = Term.mergeTerm(term, this.factor.derive());

        return term;
    }
}
