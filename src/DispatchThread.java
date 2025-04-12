import com.oocourse.elevator3.TimableOutput;
import java.util.HashMap;
import java.util.Random;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class DispatchThread extends Thread {
    private final ReqList reqList;
    private final HashMap<Integer, InfoTable> infoTables;
    private final HashMap<Integer, Well> wells = new HashMap<>();
    private int count = 0;
    private final HashMap<Integer, Integer> signal = new HashMap<>();

    public DispatchThread(ReqList reqList, HashMap<Integer, InfoTable> infoTables) {
        this.reqList = reqList;
        this.infoTables = infoTables;
        for (Integer id : infoTables.keySet()) {
            wells.put(id, new Well(infoTables.get(id), id));
        }
    }

    @Override
    public void run() {
        while (true) {
            if (Counter.isEnd()) {
                for (InfoTable infoTable : infoTables.values()) {
                    infoTable.notifyElevator();
                }
                break;
            }
            else if (!reqList.isRemiseEmpty()) {
                dispatchRemise();
            }
            else if (!reqList.isUpdateEmpty()) {
                dispatchUpdate();
            }
            else if (!reqList.isScheEmpty()) {
                dispatchSche();
            }
            else if (!reqList.isPersonEmpty()) {
                dispatchPerson();
            }
            else {
                reqList.waitRequest();
            }
        }
    }

    private void dispatchPerson() {
        PersonReqEntry personReqEntry = reqList.popPerson();

        aveStrategy(personReqEntry);
    }

    private void dispatchSche() {
        ScheReqEntry scheReqEntry = reqList.popSche();

        wells.get(scheReqEntry.getElevatorId()).dispatchSche(scheReqEntry);
    }

    public void dispatchUpdate() {
        UpdateReqEntry updateReqEntry = reqList.popUpdate();
        CyclicBarrier barrier = new CyclicBarrier(2, new Runnable() {
            @Override
            public void run() {
                TimableOutput.println(String.format("UPDATE-BEGIN-%d-%d",
                    updateReqEntry.getA(), updateReqEntry.getB()));
                long lastTime = System.nanoTime();
                infoTables.get(updateReqEntry.getA()).receiveCancel();
                infoTables.get(updateReqEntry.getB()).receiveCancel();
                long sleepTime = 1000 - TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - lastTime);
                try {
                    sleep(sleepTime);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                Counter.solvedUpdate();
                TimableOutput.println(String.format("UPDATE-END-%d-%d",
                    updateReqEntry.getA(), updateReqEntry.getB()));
            }
        });
        InfoTable infoTableA = infoTables.get(updateReqEntry.getA());
        InfoTable infoTableB = infoTables.get(updateReqEntry.getB());
        Semaphore semaphore = new Semaphore(1);
        Object lockShared = new Object();

        // AB电梯获取update请求
        wells.get(updateReqEntry.getA()).dispatchUpdate(updateReqEntry,
            barrier, semaphore, infoTableA, infoTableB, lockShared);
        wells.get(updateReqEntry.getB()).dispatchUpdate(updateReqEntry,
            barrier, semaphore, infoTableA, infoTableB, lockShared);

        // 移除A电梯井
        wells.remove(updateReqEntry.getA());
    }

    public void dispatchRemise() {
        RemiseReqEntry remiseReqEntry = reqList.popRemise();
        for (Well well : wells.values()) {
            if (well.isElevatorExist(remiseReqEntry.getId())) {
                well.dispatchRemise(remiseReqEntry);
                return;
            }
        }
    }

    private void randomStrategy(PersonReqEntry personReqEntry) {
        Random random = new Random();
        int pointedElevator;
    }

    private void aveStrategy(PersonReqEntry personReqEntry) {
        int pointedWell;

        for (Well well : wells.values()) {
            if (well.isUpdated() && ((personReqEntry.getFromFloor() - well.getTransferFloor())
                * (personReqEntry.getToFloor() - well.getTransferFloor())) >= 0) {
                well.dispatchPerson(personReqEntry);
                return;
            }
        }

        while (true) {
            pointedWell = (count % 6) + 1;
            count++;
            if (!wells.containsKey(pointedWell)) {
                continue;
            }
            if (wells.get(pointedWell).isSche()) {
                if (!signal.containsKey(pointedWell)) {
                    signal.put(pointedWell, 1);
                }
                else if (signal.get(pointedWell) == 0) {
                    signal.put(pointedWell, 1);
                }
                else {
                    wells.get(pointedWell).dispatchPerson(personReqEntry);
                    signal.put(pointedWell, 0);
                    return;
                }
            }
            else {
                wells.get(pointedWell).dispatchPerson(personReqEntry);
                break;
            }
        }
    }
}
