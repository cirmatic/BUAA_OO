import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.Arrays;
import java.util.HashSet;

public class Poly {
    private final ArrayList<Unit> units;

    public Poly() {
        this.units = new ArrayList<>();
    }

    public void addUnit(Unit unit) {
        this.units.add(unit);
    }

    public ArrayList<Unit> getUnit() {
        return new ArrayList<>(this.units);
    }

    public boolean isZero() {
        for (Unit it : units) {
            if (it.getCoe().signum() != 0) {
                return false;
            }
        }
        return true;
    }

    public boolean singleFactor() {
        Unit unit = this.units.get(0);
        BigInteger coe = unit.getCoe();
        BigInteger exp = unit.getExp();
        HashMap<Poly, BigInteger> sin = unit.getSin();
        HashMap<Poly, BigInteger> cos = unit.getCos();
        if (units.size() != 1) {
            return false;
        }
        else if (coe.equals(new BigInteger("0"))) {
            return true;
        }
        else if (coe.equals(new BigInteger("1")) &&
            ((exp.equals(new BigInteger("0")) && sin.size() + cos.size() <= 1)
            || (exp.signum() > 0 && sin.size() + cos.size() == 0))) {
            return true;
        }
        else {
            return exp.intValue() + sin.size() + cos.size() == 0;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(units);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        else if (o == null || getClass() != o.getClass()) {
            return false;
        }
        else {
            Poly poly = (Poly) o;
            return Objects.equals(this.units, poly.getUnit());
        }
    }

    public Poly add(Poly other) {
        Poly poly = new Poly();
        Unit unit;
        HashSet<Integer> visited = new HashSet<>();
        ArrayList<Unit> resUnits = new ArrayList<>();
        ArrayList<Unit> tempUnits = new ArrayList<>(other.getUnit());
        tempUnits.addAll(this.units);

        int i = 0;
        int j = 0;
        int len = tempUnits.size();
        for (i = 0; i < len; i++) {
            if (visited.contains(i)) {
                continue;
            }
            unit = tempUnits.get(i);
            for (j = i + 1; j < len; j++) {
                if (visited.contains(j)) {
                    continue;
                }
                if (tempUnits.get(j).getCoe().equals(new BigInteger("0"))) {
                    visited.add(j);
                    continue;
                }
                if (tempUnits.get(j).addable(tempUnits.get(i))) {
                    unit = unit.add(tempUnits.get(j));
                    visited.add(j);
                }
            }
            resUnits.add(unit);
        }

        for (Unit it : resUnits) {
            poly.addUnit(it);
        }
        return poly;
    }

    public Poly mul(Poly other) {
        Poly poly = new Poly();
        Poly poly1 = new Poly();
        Unit unit;

        for (Unit it1 : this.units) {
            for (Unit it2 : other.getUnit()) {
                unit = it1.mul(it2);
                poly1.addUnit(unit);
            }
        }
        poly = poly.add(poly1);
        return poly;
    }

    public Poly pow(int exp) {
        Poly poly = new Poly();
        Unit unit = new Unit(new BigInteger("1"), 0, new HashMap<>(), new HashMap<>());;
        poly.addUnit(unit);
        int i = 0;

        if (exp != 0) {
            while (i < exp) {
                poly = poly.mul(this);
                i++;
            }
        }
        return poly;
    }

    public Poly negate() {
        Poly poly = new Poly();
        Unit unit;
        for (Unit it : this.units) {
            unit = new Unit(it.getCoe().negate(), it.getExp().intValue(), it.getSin(), it.getCos());
            poly.addUnit(unit);
        }
        return poly;
    }

    public String polyToString() {
        int i = 0;
        int findPos = 0;
        boolean isFirst = true;
        StringBuilder strPoly = new StringBuilder();

        if (units.isEmpty()) {
            strPoly = new StringBuilder();
        }
        else {
            while (i < units.size() && units.get(i).getCoe().signum() == 0) { //系数为0，不输出
                i++;
            }

            if (i == units.size()) { // 全部为0，输出一个0
                strPoly = new StringBuilder("0");
            }
            else {
                findPos = i;
                while (findPos < units.size() && units.get(findPos).getCoe().signum() <= 0) {
                    findPos++;
                }
                if (findPos != units.size()) {
                    strPoly.append((unitToString(units.get(findPos), isFirst)));
                    isFirst = false;
                }
                else {
                    strPoly.append((unitToString(units.get(i), isFirst)));
                    isFirst = false;
                    i++;
                }
                while (i < units.size()) {
                    if (i == findPos) {
                        i++;
                        continue;
                    }
                    strPoly.append(unitToString(units.get(i), isFirst));
                    i++;
                }
            }
        }
        return strPoly.toString();
    }

    private String unitToString(Unit nowUnit, boolean isFirst) {
        StringBuilder strUnit = new StringBuilder();
        if (nowUnit.getCoe().signum() != 0) {
            String coeStr = nowUnit.getCoe().toString();
            String expStr = expToString(nowUnit.getExp());
            String sinStr = sinToString(nowUnit.getSin());
            String cosStr = cosToString(nowUnit.getCos());
            ArrayList<String> strs = new ArrayList<>(Arrays.asList(expStr, sinStr, cosStr));
            boolean mulSignal = false;

            if (nowUnit.getCoe().signum() > 0) { // 输出第一个不为0的项，系数直接输出即可，不用为正数输出正号
                if (!isFirst) {
                    strUnit.append("+");
                }

                if ((expStr.isEmpty() && sinStr.isEmpty() && cosStr.isEmpty())
                    || !coeStr.equals("1")) {
                    strUnit.append(coeStr);
                    mulSignal = true;
                }

            } else {
                if ((expStr.isEmpty() && sinStr.isEmpty() && cosStr.isEmpty())
                    || !coeStr.equals("-1")) {
                    strUnit.append(coeStr);
                    mulSignal = true;
                } else {
                    strUnit.append("-");
                }
            }

            for (String str : strs) {
                if (!str.isEmpty()) {
                    if (mulSignal) {
                        strUnit.append("*");
                    }
                    mulSignal = true;
                }
                strUnit.append(str);
            }
        }
        return strUnit.toString();
    }

    private String sinToString(HashMap<Poly, BigInteger> sin) {
        StringBuilder sb = new StringBuilder();
        boolean isFirst = true;
        for (Poly it : sin.keySet()) {
            if (sin.get(it).equals(new BigInteger("0"))) {
                continue;
            }
            if (!isFirst) {
                sb.append("*");
            }
            isFirst = false;
            sb.append("sin(");
            if (it.singleFactor()) {
                sb.append(it.polyToString()).append(")");
            }
            else {
                sb.append("(").append(it.polyToString()).append("))");
            }

            if (sin.get(it).compareTo(new BigInteger("1")) > 0) {
                sb.append("^").append(sin.get(it).toString());
            }
        }
        return sb.toString();
    }

    private String cosToString(HashMap<Poly, BigInteger> cos) {
        StringBuilder sb = new StringBuilder();
        boolean isFirst = true;
        for (Poly it : cos.keySet()) {
            if (cos.get(it).equals(new BigInteger("0"))) {
                continue;
            }
            if (!isFirst) {
                sb.append("*");
            }
            isFirst = false;
            sb.append("cos(");
            if (it.singleFactor()) {
                sb.append(it.polyToString()).append(")");
            }
            else {
                sb.append("(").append(it.polyToString()).append("))");
            }

            if (cos.get(it).compareTo(new BigInteger("1")) > 0) {
                sb.append("^").append(cos.get(it).toString());
            }
        }
        return sb.toString();
    }

    private String expToString(BigInteger exp) {
        StringBuilder sb = new StringBuilder();
        if (exp.equals(new BigInteger("1"))) {
            sb.append("x");
        }
        else if (exp.compareTo(new BigInteger("1")) > 0) {
            sb.append("x^").append(exp);
        }
        return sb.toString();
    }
}
