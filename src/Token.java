public class Token {
    public enum Type {
        NUM, VAR,
        ADD, SUB, MUL, EXP,
        LP, RP, LB, RB, CM,
        FUNC,
        SIN, COS,
        DX
    }

    private final Type type;
    private final String content;

    /*构造函数*/
    public Token(Type type, String content) {
        this.type = type;
        this.content = content;
    }

    /*获取type*/
    public Type getType() {
        return this.type;
    }

    /*获取content*/
    public String getContent() {
        return this.content;
    }
}
