import com.oocourse.elevator3.TimableOutput;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

public class ElevatorThread extends Thread {
    private final InfoTable infoTable;
    private final Strategy strategy;
    private final CopyOnWriteArrayList<Long> comQueue;
    private final int id;
    private long lastTime = 0;
    private long speed = 400;

    public ElevatorThread(InfoTable infoTable, Strategy strategy, int id,
        CopyOnWriteArrayList<Long> comQueue) {
        this.infoTable = infoTable;
        this.strategy = strategy;
        this.id = id;
        this.comQueue = comQueue;
    }

    @Override
    public void run() {
        while (true) {
            Advice advice = strategy.getAdvice(infoTable);
            if (advice == Advice.REMISE) {
                remise();
            } else if (advice == Advice.UPDATE) {
                update();
            } else if (advice == Advice.SCHE) {
                sche();
            } else if (advice == Advice.RECEIVE) {
                receive();
            } else if (advice == Advice.MOVE) {
                move();
            } else if (advice == Advice.REVERSE) {
                reverse();
            } else if (advice == Advice.OPEN) {
                open();
            } else if (advice == Advice.WAIT) {
                infoTable.waitRequest();
            }  else if (advice == Advice.END) {
                break;
            }
        }
    }

    private void move() {
        if ((infoTable.getDirection() && infoTable.getNumFloor() == infoTable.getSharedFloor() - 1)
            || (!infoTable.getDirection() && infoTable.getNumFloor() == infoTable.getSharedFloor() + 1)) {
            System.out.println(this.id + ": Moving " + " to " + "sharedFloor" + infoTable.getSharedFloor());
            infoTable.reqSharedFloor();
        }
        long currentTime = System.nanoTime();
        long waitTime = speed - TimeUnit.NANOSECONDS.toMillis(currentTime - lastTime);
        if (waitTime > 0) {
            infoTable.waitQuantum(waitTime);
        }

        Advice advice = strategy.getAdvice(infoTable);
        if (advice == Advice.MOVE) {
            lastTime = infoTable.move();
        } else if (advice == Advice.OPEN) {
            open();
        }
    }

    private void reverse() {
        infoTable.reverse();
    }

    private void open() {
        String floor = infoTable.getCurFloor();
        TimableOutput.println(String.format("OPEN-%s-%d", floor, id));
        lastTime = System.nanoTime();
        infoTable.getoff();
        infoTable.geton();
        long waitTime = 400 - TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - lastTime);
        lastTime = System.nanoTime();
        while (waitTime > 0) {
            infoTable.waitQuantum(waitTime);

            if (strategy.getAdvice(infoTable) == Advice.OPEN) {
                infoTable.geton();
            }
            waitTime = waitTime - TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - lastTime);
            lastTime = System.nanoTime();
        }

        TimableOutput.println(String.format("CLOSE-%s-%d", floor, id));
        lastTime = System.nanoTime();
    }

    private void sche() {
        final ScheReqEntry scheReqEntry = infoTable.scheInit();
        TimableOutput.println(String.format("SCHE-BEGIN-%d", id));
        lastTime = System.nanoTime();
        infoTable.receiveCancel();
        long speed = (long) (scheReqEntry.getSpeed() * 1000);
        long sleepTime;
        while (infoTable.getNumFloor() != scheReqEntry.getToFloor()) {
            infoTable.move();
            sleepTime = speed - TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - lastTime);
            if (sleepTime > 0) {
                try {
                    sleep(sleepTime);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            TimableOutput.println(String.format("ARRIVE-%s-%d", infoTable.getCurFloor(), id));
            lastTime = System.nanoTime();
        }

        // 到达目标楼层，下人，停1s
        TimableOutput.println(String.format("OPEN-%s-%d", infoTable.getCurFloor(), id));
        lastTime = System.nanoTime();
        infoTable.alloff();

        long stopTime = 1000;
        sleepTime = stopTime - TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - lastTime);
        if (sleepTime > 0) {
            try {
                sleep(sleepTime);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        TimableOutput.println(String.format("CLOSE-%s-%d", infoTable.getCurFloor(), id));
        TimableOutput.println(String.format("SCHE-END-%d", id));
        lastTime = System.nanoTime();
        infoTable.scheEnd();
    }

    private void receive() {
        long time = infoTable.receive();
        if (time > 0) {
            lastTime = time;
        }
    }

    private void update() {
        lastTime = infoTable.update();
        speed = 200;
    }

    private void remise() {
        long waitTime = speed - TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - lastTime);
        if (waitTime > 0) {
            try {
                sleep(waitTime);
            }
            catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
       lastTime = infoTable.remise();
    }
}
