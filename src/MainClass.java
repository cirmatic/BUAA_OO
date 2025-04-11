import com.oocourse.elevator3.TimableOutput;
import java.util.HashMap;

public class MainClass {
    public static void main(String[] args) {
        // 初始化时间戳
        TimableOutput.initStartTimestamp();

        // 声明等待队列和电梯信息表
        int i = 1;
        ReqList reqList = new ReqList();
        Counter.setReqtList(reqList);
        HashMap<Integer, InfoTable> infoTables = new HashMap<>();

        for (i  = 1; i <= 6; i++) {
            InfoTable infoTable = new InfoTable(i, reqList);
            infoTables.put(i, infoTable);
            ElevatorThread elevatorThread =
                new ElevatorThread(infoTable, new Strategy(), i);
            elevatorThread.start();
        }

        //创建分配线程和输入线程
        DispatchThread dispatchThread = new DispatchThread(reqList, infoTables);
        dispatchThread.start();
        InputThread inputThread = new InputThread(reqList);
        inputThread.start();
    }
}
