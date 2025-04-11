public class Counter {
    private static ReqList reqList;
    private static int solvedCount = 0;
    private static int requestCount = 0;
    private static boolean end = false;
    private static final Object lockEnd = new Object();
    private static final Object lockSolved = new Object();
    private static final Object lockReq = new Object();

    public static void setReqtList(ReqList reqList) {
        Counter.reqList = reqList;
    }

    /*读取到C-D*/
    public static void setEnd() {
        synchronized (lockEnd) {
            end = true;
        }
    }

    /*增加解决请求计数*/
    public static void solvedUpdate() {
        synchronized (lockSolved) {
            solvedCount++;
            if (Counter.isEnd()) {
                Counter.notifyDispatch();
            }
        }
    }

    /*增加总请求计数*/
    public static void requestUpdate() {
        synchronized (lockReq) {
            requestCount++;
        }
    }

    /*判断程序结束*/
    public static boolean isEnd() {
        synchronized (lockSolved) {
            synchronized (lockEnd) {
                synchronized (lockReq) {
                    return  (end && (solvedCount == requestCount));
                }
            }
        }
    }

    private static void notifyDispatch() {
        reqList.notifyDispatch();
    }
}
