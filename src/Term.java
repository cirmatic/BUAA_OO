import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;

public class Term {
    private final ArrayList<Factor> factors;
    private final String signal;

    public Term(String signal) {
        this.signal = signal;
        this.factors = new ArrayList<>();
    }

    public void addFactor(Factor factor) {
        this.factors.add(factor);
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
}
