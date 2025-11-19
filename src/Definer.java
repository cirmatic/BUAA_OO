import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Definer {
    private static final HashMap<String, ArrayList<String>> formalPara = new HashMap<>();
    public static final HashMap<String, String> defineExpr = new HashMap<>();

    public static void defNormalFunc(String defineStr) {
        /*存入定义式*/
        String str = defineStr.replaceAll(".*?=", "");
        defineExpr.put(String.valueOf(defineStr.charAt(0)), str);

        /*存入形参*/
        ArrayList<String> paraList = new ArrayList<>();
        paraList.add(String.valueOf(defineStr.charAt(2)));
        if (defineStr.charAt(4) == 'x' || defineStr.charAt(4) == 'y') {
            paraList.add(String.valueOf(defineStr.charAt(4)));
        }
        formalPara.put(String.valueOf(defineStr.charAt(0)), paraList);
    }

    public static void defRecurFunc(ArrayList<String> defineStr) {
        /*存入定义式*/
        for (String item : defineStr) {
            String str = item.replaceAll(".*?=", "");
            defineExpr.put(String.valueOf(item.charAt(2)), str);
        }

        /*存入形参列表*/
        String expr = defineStr.get(0);
        ArrayList<String> paraList = new ArrayList<>();
        paraList.add(String.valueOf(expr.charAt(5)));
        if (expr.charAt(7) == 'x' || expr.charAt(7) == 'y') {
            paraList.add(String.valueOf(expr.charAt(7)));
        }
        formalPara.put(String.valueOf(expr.charAt(0)), paraList);
    }

    public static HashMap<String, ArrayList<String>> getFormalPara() {
        return new HashMap<>(formalPara);
    }

    public static HashMap<String, String> getDefineExpr() {
        return new HashMap<>(defineExpr);
    }

    public static void clean() {
        formalPara.clear();
        defineExpr.clear();
    }

    public static Expr callNormalFunc(String funcName, ArrayList<Factor> actualParas) {
        ArrayList<String> formalList = formalPara.get(funcName);
        HashMap<String, String> paras = new HashMap<>();
        int paraNum = formalList.size();
        int i = 0;

        /*建立形参实参映射*/
        for (i = 0; i < paraNum; i++) {
            paras.put(formalList.get(i), "(" + actualParas.get(i).toString() + ")");
        }

        /*形参正则表达式*/
        StringBuffer sb = new StringBuffer();
        Pattern pattern = getParaPattern(funcName);
        Matcher matcher = pattern.matcher(defineExpr.get(funcName));

        while (matcher.find()) {
            String group = matcher.group();
            matcher.appendReplacement(sb, paras.get(group));
        }
        matcher.appendTail(sb);

        Preprocessor preprocessor = new Preprocessor(sb.toString());
        String funcExpr = preprocessor.getString();
        Lexer lexer = new Lexer(funcExpr);
        Parser parser = new Parser(lexer);
        return parser.parseExpr();
    }

    public static Expr callRecurFunc(Number deep, String funcName, ArrayList<Factor> actualParas) {
        ArrayList<String> paraList = formalPara.get(funcName);
        HashMap<String, String> paras = new HashMap<>();
        int i = 0;
        int paraNum = paraList.size();
        int depth = deep.getNum().intValue();

        /*建立形参实参映射*/
        for (i = 0; i < paraNum; i++) {
            paras.put(paraList.get(i), "(" + actualParas.get(i).toString() + ")");
        }

        /*形参正则表达式*/
        Pattern paraPattern = getParaPattern(funcName);

        StringBuilder sb = getRecurFuncStr(depth, paraPattern, paras);

        Preprocessor preprocessor = new Preprocessor(sb.toString());
        String funcExpr = preprocessor.getString();
        Lexer lexer = new Lexer(funcExpr);
        Parser parser = new Parser(lexer);
        return parser.parseExpr();
    }

    private static Pattern getParaPattern(String funcName) {
        ArrayList<String> paraList = formalPara.get(funcName);
        int paraNum = paraList.size();
        StringBuilder paraPattern = new StringBuilder("[");
        int i = 0;
        for (i = 0; i < paraNum; i++) {
            paraPattern.append(paraList.get(i));
        }
        paraPattern.append("]");
        return Pattern.compile(paraPattern.toString());
    }

    private static StringBuilder getRecurFuncStr(int depth, Pattern paraPattern,
        HashMap<String, String> paras) {

        Pattern pattern = paraPattern;
        Matcher matcher;
        StringBuffer sb = new StringBuffer();
        if (depth == 0 || depth == 1) {
            matcher = pattern.matcher(defineExpr.get(String.valueOf(depth)));
            while (matcher.find()) {
                String group = matcher.group();
                matcher.appendReplacement(sb, paras.get(group));
            }
            matcher.appendTail(sb);
        } else {
            matcher = pattern.matcher(defineExpr.get("n"));
            while (matcher.find()) {
                String group = matcher.group();
                matcher.appendReplacement(sb, paras.get(group));
            }
            matcher.appendTail(sb);

            pattern = Pattern.compile("n-[12]");
            matcher = pattern.matcher(sb.toString());
            sb.setLength(0);
            while (matcher.find()) {
                String group = matcher.group();
                matcher.appendReplacement(sb, String.valueOf(depth - (group.charAt(2) - '0')));
            }
            matcher.appendTail(sb);
        }
        return new StringBuilder(sb.toString());
    }
}
