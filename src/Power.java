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

    public Term derive() {
        Term term = new Term("+");
        if (this.exp == 0) {
            term.addFactor(new Number("0"));
        }
        else {
            term.addFactor(new Number(String.valueOf(this.exp)));
            term.addFactor(new Power(new Token(Token.Type.VAR, "x"), String.valueOf(this.exp - 1)));
        }
        return term;
    }
}
