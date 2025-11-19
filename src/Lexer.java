import java.util.ArrayList;

public class Lexer {
    private final ArrayList<Token> tokens = new ArrayList<Token>();
    private int index = 0;

    /*构造函数，将预处理的input解析为tokens*/
    public Lexer(String input) {
        int pos = 0;
        int lenth = input.length();

        while (pos < lenth) {
            if (input.charAt(pos) == '(') {
                tokens.add(new Token(Token.Type.LP, "("));
                pos++;
            } else if (input.charAt(pos) == ')') {
                tokens.add(new Token(Token.Type.RP, ")"));
                pos++;
            } else if (input.charAt(pos) == '{') {
                tokens.add(new Token(Token.Type.LB, "{"));
                pos++;
            } else if (input.charAt(pos) == '}') {
                tokens.add(new Token(Token.Type.RB, "}"));
                pos++;
            } else if (input.charAt(pos) == ',') {
                tokens.add(new Token(Token.Type.CM, ","));
                pos++;
            } else if (input.charAt(pos) == '+') {
                tokens.add(new Token(Token.Type.ADD, "+"));
                pos++;
            } else if (input.charAt(pos) == '-') {
                tokens.add(new Token(Token.Type.SUB, "-"));
                pos++;
            } else if (input.charAt(pos) == '*') {
                tokens.add(new Token(Token.Type.MUL, "*"));
                pos++;
            } else if (input.charAt(pos) == '^') {
                tokens.add(new Token(Token.Type.EXP, "^"));
                pos++;
            } else if (input.charAt(pos) == 'x') {
                tokens.add(new Token(Token.Type.VAR, "x"));
                pos++;
            } else if (input.charAt(pos) == 'f' || input.charAt(pos) == 'g'
                || input.charAt(pos) == 'h') {
                tokens.add(new Token(Token.Type.FUNC, String.valueOf(input.charAt(pos))));
                pos++;
            } else if (input.charAt(pos) == 's') {
                tokens.add(new Token(Token.Type.SIN, "sin"));
                pos += 3;
            } else if (input.charAt(pos) == 'c') {
                tokens.add(new Token(Token.Type.COS, "cos"));
                pos += 3;
            } else if (input.charAt(pos) == 'd') {
                tokens.add(new Token(Token.Type.DX, "dx"));
                pos += 2;
            } else {
                pos = getNumber(pos, input);
            }
        }
    }

    private int getNumber(int pos, String input) {
        int lenth = input.length();
        int newPos = pos;
        StringBuilder sb = new StringBuilder();
        char nowChar = input.charAt(newPos);
        while (nowChar >= '0' && nowChar <= '9') {
            sb.append(nowChar);
            newPos++;
            if (newPos >= lenth) {
                break;
            }
            nowChar = input.charAt(newPos);
        }
        tokens.add(new Token(Token.Type.NUM, sb.toString()));
        return newPos;
    }

    public Token getCurToken() {
        return tokens.get(index);
    }

    public void nextToken() {
        this.index++;
    }

    public boolean isEnd() {
        return this.index >= tokens.size();
    }
}
