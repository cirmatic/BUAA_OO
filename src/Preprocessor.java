public class Preprocessor {
    private final String string;

    public Preprocessor(String input) {
        StringBuilder sb = new StringBuilder();
        int pos = 0; // 当前遍历位置
        int signal = 1; // 合并正负号标记
        int hasSignal = 0; // 读取到正负号标记
        while (pos < input.length()) {
            if (input.charAt(pos) == 32 || input.charAt(pos) == 9) { // 空白符
                pos++;
            } else if (input.charAt(pos) == '+' || input.charAt(pos) == '-') {
                hasSignal = 1;
                if (input.charAt(pos) == '-') {
                    signal *= -1;
                }
                pos++;
            }
            else {
                if (hasSignal == 1) { // 添加正负号
                    if (signal == 1) {
                        sb.append("+");
                    }
                    else {
                        sb.append("-");
                    }
                    signal = 1;
                    hasSignal = 0;
                }
                sb.append(input.charAt(pos));
                pos++;
            }
        }
        this.string = sb.toString();
    }

    public String getString() {
        return this.string;
    }
}
