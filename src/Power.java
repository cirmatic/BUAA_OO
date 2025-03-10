import java.math.BigInteger;
import java.util.HashMap;

public class Power implements Factor {
    private final Token var;
    private final int exp;

    public Power(Token var, String exp) {
        this.var = var;
        this.exp = Integer.parseInt(exp);
    }

    public Token getVar() {
        return this.var;
    }

    public int getExp() {
        return this.exp;
    }

    public Poly toPoly() {
        Poly poly = new Poly();
        Unit unit = new Unit(new BigInteger("1"), this.exp, new HashMap<>(), new HashMap<>());
        poly.addUnit(unit);
        return poly;
    }

    @Override
    public String toString() {
        return var.getContent() + "^" + exp;
    }
}
