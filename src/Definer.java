import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Definer {
    private static final ArrayList<String> formalPara = new ArrayList<>();
    public static final HashMap<String, String> defineExpr = new HashMap<>();

    public static void defineFunc(ArrayList<String> defineStr) {
        /*存入定义式*/
        for (String item : defineStr) {
            String str = item.replaceAll(".*?=", "");
            defineExpr.put(String.valueOf(item.charAt(2)), str);
        }

        /*存入形参列表*/
        String expr = defineStr.get(0);
        formalPara.add(String.valueOf(expr.charAt(5)));
        if (expr.charAt(7) == 'x' || expr.charAt(7) == 'y') {
            formalPara.add(String.valueOf(expr.charAt(7)));
        }
    }

    public static ArrayList<String> getFormalPara() {
        return formalPara;
    }

    public static HashMap<String, String> getDefineExpr() {
        return defineExpr;
    }

    public static void clean() {
        formalPara.clear();
        defineExpr.clear();
    }

    public static Expr callFunc(Number deep, ArrayList<Factor> actualParas) {
        int i = 0;
        int paraNum = formalPara.size();
        HashMap<String, String> paras = new HashMap<>();
        int depth = deep.getNum().intValue();

        /*建立形参实参映射*/
        for (i = 0; i < paraNum; i++) {
            paras.put(formalPara.get(i), "(" + actualParas.get(i).toString() + ")");
            //System.out.println(actualParas.get(i));
        }

        /*形参正则表达式*/
        Pattern paraPattern = getParaPattern(paraNum);


        StringBuilder sb = getFuncStr(depth, paraPattern, paras);

        //System.out.println(sb);

        Preprocessor preprocessor = new Preprocessor(sb.toString());
        String funcExpr = preprocessor.getString();
        Lexer lexer = new Lexer(funcExpr);
        Parser parser = new Parser(lexer);
        return parser.parseExpr();
    }

    private static Pattern getParaPattern(int paraNum) {
        StringBuilder paraList = new StringBuilder("[");
        int i = 0;
        for (i = 0; i < paraNum; i++) {
            paraList.append(formalPara.get(i));
        }
        paraList.append("]");
        return Pattern.compile(paraList.toString());
    }

    private static StringBuilder getFuncStr(int depth, Pattern paraPattern,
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
