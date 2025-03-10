import java.math.BigInteger;
import java.util.HashMap;

public class Sin implements Factor {
    private final Factor factor;
    private final int exp;

    public Sin(Factor factor, String exp) {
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
            unit = new Unit(new BigInteger("0"), 0, new HashMap<>(), new HashMap<>());
            poly.addUnit(unit);
            return poly;
        }
        HashMap<Poly, BigInteger> sin = new HashMap<>();
        sin.put(factorPoly, new BigInteger(String.valueOf(this.exp)));
        unit = new Unit(new BigInteger("1"), 0, sin, new HashMap<>());
        poly.addUnit(unit);
        return poly;
    }

    @Override
    public String toString() {
        return "sin(" + factor.toString() + ")" + "^" + exp;
    }
}
