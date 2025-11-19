import java.util.ArrayList;

public class Parser {
    private final Lexer lexer;

    public Parser(Lexer lexer) {
        this.lexer = lexer;
    }

    public Expr parseExpr() {
        Expr expr = new Expr();
        expr.addTerm(parseTerm());

        while (!lexer.isEnd() && (lexer.getCurToken().getType() == Token.Type.ADD
                || lexer.getCurToken().getType() == Token.Type.SUB)) {
            expr.addTerm(parseTerm());
        }
        return expr;
    }

    public Term parseTerm() {
        String signal;
        if (lexer.isEnd()) {
            return new Term("+");
        }

        if (lexer.getCurToken().getType() == Token.Type.ADD
            || lexer.getCurToken().getType() == Token.Type.SUB) {
            signal = lexer.getCurToken().getContent();
            lexer.nextToken();
        }
        else {
            signal = "+";
        }
        Term term = new Term(signal);
        term.addFactor(parseFactor());

        while (!lexer.isEnd() && lexer.getCurToken().getType() == Token.Type.MUL) {
            lexer.nextToken();
            term.addFactor(parseFactor());
        }
        return term;
    }

    public Factor parseFactor() {
        if (lexer.isEnd()) {
            return null;
        }

        if (lexer.getCurToken().getType() == Token.Type.ADD
            || lexer.getCurToken().getType() == Token.Type.SUB
            || lexer.getCurToken().getType() == Token.Type.NUM) {
            return parseNumber();
        }
        else if (lexer.getCurToken().getType() == Token.Type.VAR) {
            return parsePower();
        }
        else if (lexer.getCurToken().getType() == Token.Type.SIN) {
            return parseSin();
        }
        else if (lexer.getCurToken().getType() == Token.Type.COS) {
            return parseCos();
        }
        else if (lexer.getCurToken().getType() == Token.Type.FUNC) {
            return parseFunc(lexer.getCurToken().getContent());
        }
        else if (lexer.getCurToken().getType() == Token.Type.DX) {
            return parseDerivation();
        }
        else {
            return parseSubExpr();
        }
    }

    public Derivation parseDerivation() {
        lexer.nextToken();
        lexer.nextToken();

        Expr expr = parseExpr();
        lexer.nextToken(); // next
        return new Derivation(expr);
    }

    public Sin parseSin() {
        lexer.nextToken();
        lexer.nextToken();

        Factor factor = parseFactor();
        lexer.nextToken();

        String exp = "1";
        if (!lexer.isEnd()) {
            exp = parseExp();
        }
        return new Sin(factor, exp);
    }

    public Cos parseCos() {
        lexer.nextToken();
        lexer.nextToken();

        Factor factor = parseFactor();
        lexer.nextToken();

        String exp = "1";
        if (!lexer.isEnd()) {
            exp = parseExp();
        }
        return new Cos(factor, exp);
    }

    public Function parseFunc(String funcName) {
        if (funcName.equals("f")) {
            return parseRecurFunc(funcName);
        }
        else {
            return parseNormalFunc(funcName);
        }
    }

    public Function parseRecurFunc(String funcName) {
        final ArrayList<Factor> factors = new ArrayList<>();
        final Number depth;

        lexer.nextToken(); // {
        lexer.nextToken(); // number

        depth = parseNumber(); // }

        lexer.nextToken(); // (
        lexer.nextToken(); // factor

        factors.add(parseFactor()); // , or )

        if (lexer.getCurToken().getType() == Token.Type.CM) {
            lexer.nextToken();
            factors.add(parseFactor());
        } // )

        lexer.nextToken(); // next one

        return new Function(depth, funcName, factors);
    }

    public Function parseNormalFunc(String funcName) {
        ArrayList<Factor> factors = new ArrayList<>();

        lexer.nextToken(); // (
        lexer.nextToken(); // factor

        factors.add(parseFactor()); // , or )

        if (lexer.getCurToken().getType() == Token.Type.CM) {
            lexer.nextToken();
            factors.add(parseFactor());
        } // )

        lexer.nextToken(); // next

        return new Function(funcName, factors);
    }

    public Number parseNumber() {
        String signal = "+";
        if (lexer.getCurToken().getType() == Token.Type.SUB
            || lexer.getCurToken().getType() == Token.Type.ADD) {
            signal = lexer.getCurToken().getContent();
            lexer.nextToken();
        }

        String num = signal + lexer.getCurToken().getContent();
        lexer.nextToken();
        return new Number(num);
    }

    public Power parsePower() {
        Token var = lexer.getCurToken();
        lexer.nextToken();

        String exp = "1";
        if (!lexer.isEnd()) {
            exp = parseExp();
        }
        return new Power(var, exp);
    }

    public SubExpr parseSubExpr() {
        lexer.nextToken();

        Expr expr = parseExpr();
        lexer.nextToken();

        String exp = "1";
        if (!lexer.isEnd()) {
            exp = parseExp();
        }
        return new SubExpr(expr, exp);

    }

    public String parseExp() {
        String exp;
        if (lexer.getCurToken().getType() == Token.Type.EXP) {
            lexer.nextToken();
            if (lexer.getCurToken().getType() == Token.Type.ADD) {
                String signal = lexer.getCurToken().getContent();
                lexer.nextToken();
                String num = lexer.getCurToken().getContent();
                exp = signal + num;
            }
            else {
                exp = lexer.getCurToken().getContent();
            }
            lexer.nextToken();
        }
        else {
            exp = "1";
        }
        return exp;
    }
}
