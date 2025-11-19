import java.math.BigInteger;
import java.util.HashMap;

public class Number implements Factor {
    private final BigInteger num;

    public Number(String num) {
        this.num = new BigInteger(num);
    }

    public BigInteger getNum() {
        return this.num;
    }

    public Poly toPoly() {
        Poly poly = new Poly();
        Unit unit = new Unit(this.num, 0, new HashMap<>(), new HashMap<>());
        poly.addUnit(unit);
        return poly;
    }

    @Override
    public String toString() {
        return num.toString();
    }

    public Term derive() {
        Term term = new Term("+");
        term.addFactor(new Number("0"));
        return term;
    }
}
