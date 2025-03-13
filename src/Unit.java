import java.math.BigInteger;
import java.util.HashMap;
import java.util.Objects;

public class Unit {
    private final BigInteger coe;
    private final BigInteger exp;
    private final HashMap<Poly, BigInteger> sin = new HashMap<>();
    private final HashMap<Poly, BigInteger> cos = new HashMap<>();

    public Unit(BigInteger coe, int exp, HashMap<Poly, BigInteger> sin,
        HashMap<Poly, BigInteger> cos) {
        this.coe = coe;
        this.exp = new BigInteger(String.valueOf(exp));
        this.sin.putAll(sin);
        this.cos.putAll(cos);
    }

    public BigInteger getCoe() {
        return this.coe;
    }

    public BigInteger getExp() {
        return this.exp;
    }

    public HashMap<Poly, BigInteger> getSin() {
        return new HashMap<>(this.sin);
    }

    public HashMap<Poly, BigInteger> getCos() {
        return new HashMap<>(this.cos);
    }

    @Override
    public int hashCode() {
        return Objects.hash(coe, exp, sin, cos);
    }

    @Override
    /*判断两个unit是否为同类项*/
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        else if (o == null || getClass() != o.getClass()) {
            return false;
        }
        else {
            Unit unit = (Unit) o;
            return Objects.equals(this.coe, unit.getCoe())
                    && Objects.equals(this.exp, unit.getExp())
                    && Objects.equals(this.sin, unit.getSin())
                    && Objects.equals(this.cos, unit.getCos());
        }
    }

    public boolean addable(Unit other) {
        //System.out.println(Objects.equals(this.sin, other.getSin()));
        return Objects.equals(this.exp, other.getExp())
                && Objects.equals(this.sin, other.getSin())
                && Objects.equals(this.cos, other.getCos());
    }

    public Unit add(Unit other) {
        return new Unit(this.coe.add(other.getCoe()), this.exp.intValue(), this.sin, this.cos);
    }

    public Unit mul(Unit other) {
        BigInteger coe = this.coe.multiply(other.getCoe());
        if (coe.equals(new BigInteger("0"))) {
            return new Unit(coe, 0, new HashMap<>(), new HashMap<>());
        }

        int exp = this.exp.add(other.getExp()).intValue();
        HashMap<Poly, BigInteger> newSin = other.getSin();
        HashMap<Poly, BigInteger> newCos = other.getCos();

        for (Poly poly : this.sin.keySet()) {
            if (newSin.containsKey(poly)) {
                newSin.put(poly, newSin.get(poly).add(this.sin.get(poly)));
            }
            else if (newSin.containsKey(poly.negate())) {
                Poly polyNegate = poly.negate();
                newSin.put(polyNegate, newSin.get(polyNegate).add(this.sin.get(poly)));
                if (this.sin.get(poly).testBit(0)) {
                    coe = coe.negate();
                }
            }
            else {
                newSin.put(poly, this.sin.get(poly));
            }
        }

        for (Poly poly : this.cos.keySet()) {
            if (newCos.containsKey(poly)) {
                newCos.put(poly, newCos.get(poly).add(this.cos.get(poly)));
            }
            else if (newCos.containsKey(poly.negate())) {
                Poly polyNegate = poly.negate();
                newCos.put(polyNegate, newCos.get(polyNegate).add(this.cos.get(poly)));
            }
            else {
                newCos.put(poly, this.cos.get(poly));
            }
        }
        return new Unit(coe, exp, newSin, newCos);
    }
}
