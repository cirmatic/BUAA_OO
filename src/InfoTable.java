import com.oocourse.elevator3.TimableOutput;
import java.util.HashMap;
import java.util.Iterator;
import java.util.TreeSet;
import java.util.ArrayList;
import java.util.concurrent.BrokenBarrierException;

import java.util.concurrent.CyclicBarrier;

import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

import static java.lang.Math.abs;
import static java.lang.Math.floor;

public class InfoTable {
    private final HashMap<Integer, TreeSet<PersonReqEntry>> reqMap = new HashMap<>(); // from层 : 请求
    private final ArrayList<ScheReqEntry> scheList = new ArrayList<>();
    private final ArrayList<UpdateReqEntry> updateList = new ArrayList<>();
    private final ArrayList<RemiseReqEntry> remiseList = new ArrayList<>();
    private final TreeSet<PersonReqEntry> passengers = new TreeSet<>(); // to层 : 请求
    private final ReqList reqList;
    private final int id;
    private int curFloor = 0;
    private int curNumber = 0;
    private boolean direction = true;
    private boolean isSche = false;
    private boolean isUpdate = false;
    private final ArrayList<PersonReqEntry> buffer = new ArrayList<>();
    private CyclicBarrier barrier;
    private int otherId;
    private int sharedFloor = Integer.MAX_VALUE - 2;
    private Semaphore semaphore;
    private final Object lock = new Object();
    private final Object lockQuantum = new Object();
    private final Object lockBarrier = new Object();

    public InfoTable(int id, ReqList reqList) {
        this.id = id;
        this.reqList = reqList;
    }

    public void addPerson(PersonReqEntry personReqEntry) {
        synchronized (lock) {
            synchronized (lockQuantum) {
                if (reqMap.containsKey(personReqEntry.getFromFloor())) {
                    reqMap.get(personReqEntry.getFromFloor()).add(personReqEntry); } else {
                    TreeSet<PersonReqEntry> reqSet = new TreeSet<>();
                    reqSet.add(personReqEntry);
                    reqMap.put(personReqEntry.getFromFloor(), reqSet);
                }
                if (canGetOn()) { lockQuantum.notifyAll(); }
                lock.notifyAll();
            }
        }
    }

    public void addSche(ScheReqEntry scheReqEntry) {
        synchronized (lock) {
            scheList.add(scheReqEntry);
            lock.notifyAll();
        }
    }

    public void addUpdate(UpdateReqEntry updateReqEntry, CyclicBarrier barrier,
        Semaphore semaphore, int otherId) {
        synchronized (lock) {
            updateList.add(updateReqEntry);
            this.otherId = otherId;
            this.semaphore = semaphore;
            synchronized (lockBarrier) {
                this.barrier = barrier;
            }
            lock.notifyAll();
        }
    }

    public void addRemise(RemiseReqEntry remiseReqEntry) {
        synchronized (lock) {
            remiseList.add(remiseReqEntry);
            lock.notifyAll();
        }
    }

    private void fillElevator() {
        synchronized (lock) {
            Iterator<PersonReqEntry> iterator = reqMap.get(curFloor).descendingIterator();
            while (iterator.hasNext()) {
                PersonReqEntry outsider = iterator.next();
                if (outsider.getDirection() == direction) {
                    iterator.remove();
                    passengers.add(outsider);
                    curNumber++;
                    TimableOutput.println(String.format("IN-%d-%s-%d", outsider.getPersonId(),
                        floorToString(curFloor), id));
                }
                if (curNumber == 6) { break; }
            }
            if (reqMap.get(curFloor).isEmpty()) { reqMap.remove(curFloor); }
        }
    }

    private void exchange() {
        synchronized (lock) {
            Iterator<PersonReqEntry> iterator = reqMap.get(curFloor).descendingIterator();
            while (iterator.hasNext()) {
                PersonReqEntry outsider = iterator.next();
                PersonReqEntry insider = passengers.first();
                if (outsider.getDirection() == direction &&
                    outsider.getPriority() > insider.getPriority()) {
                    iterator.remove();
                    passengers.remove(insider);
                    TimableOutput.println(String.format("OUT-F-%d-%s-%d", insider.getPersonId(),
                        floorToString(curFloor), id));
                    TimableOutput.println(String.format("IN-%d-%s-%d", outsider.getPersonId(),
                        floorToString(curFloor), id));
                    insider.setFromFloor(curFloor);
                    reqList.pushPerson(insider);
                    passengers.add(outsider);
                } else if (outsider.getPriority() <= passengers.first().getPriority()) { break; }
            }
            if (reqMap.get(curFloor).isEmpty()) { reqMap.remove(curFloor); }
        }
    }

    public void geton() {
        synchronized (lock) {
            if (curNumber < 6 && reqMap.containsKey(curFloor)) { fillElevator(); }
            if (reqMap.containsKey(curFloor) && !passengers.isEmpty()) { exchange(); }
        }
    }

    public void getoff() {
        synchronized (lock) {
            String floor = floorToString(curFloor);
            Iterator<PersonReqEntry> iterator = passengers.iterator();
            while (iterator.hasNext()) {
                PersonReqEntry personReqEntry = iterator.next();
                if (personReqEntry.getNextFloor() == curFloor) {
                    curNumber -= 1;
                    iterator.remove();
                    if (personReqEntry.getToFloor() == curFloor) {
                        Counter.solvedUpdate();
                        TimableOutput.println(String.format("OUT-S-%d-%s-%d",
                            personReqEntry.getPersonId(), floor, id));
                    } else {
                        TimableOutput.println(String.format("OUT-F-%d-%s-%d",
                            personReqEntry.getPersonId(), floor, id));
                        personReqEntry.setFromFloor(curFloor); /////////////////////
                        reqList.pushPerson(personReqEntry); /////////////////////
                    }
                }
            }
        }
    }

    public boolean nextDirection() {
        int maxriority = 0;
        int maxFloor = 0;
        synchronized (lock) {
            if (isEmpty() && !Counter.isEnd()) {
                try {
                    lock.wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            for (Integer floor : reqMap.keySet()) {
                if (reqMap.get(floor).last().getPriority() > maxriority) {
                    maxriority = reqMap.get(floor).last().getPriority();
                    maxFloor = floor;
                }
            }
            if (maxFloor == curFloor) {
                PersonReqEntry priest = reqMap.get(maxFloor).last();
                return priest.getDirection();
            } else { return maxFloor > curFloor; }
        }
    }

    public boolean canGetOn() {
        synchronized (lock) {
            if (reqMap.containsKey(curFloor)) {
                Iterator<PersonReqEntry> iterator = reqMap.get(curFloor).descendingIterator();
                while (iterator.hasNext()) {
                    PersonReqEntry outsider = iterator.next();
                    if (outsider.getDirection() == direction && (curNumber < 6 ||
                        outsider.getPriority() > passengers.first().getPriority())) { return true; }
                }
            }
            return false;
        }
    }

    public boolean canGetOff() {
        synchronized (lock) {
            for (PersonReqEntry it : passengers) {
                if (it.getNextFloor() == curFloor) { return true; }
            }
            return false;
        }
    }

    public long move() {
        synchronized (lock) {
            final boolean release = (curFloor == sharedFloor);
            if (direction) { curFloor++; }
            else { curFloor--; }
            if (curFloor == sharedFloor) { this.reverse(); }
            TimableOutput.println(String.format("ARRIVE-%s-%d", floorToString(curFloor), id));
            if (release) {
//                    System.out.println("elevator" + this.id + ": release semaphore on floor " + floorToString(this.curFloor));
                semaphore.release();
                remiseList.clear();
            }
            return System.nanoTime();
        }
    }

    public long remise() {
        synchronized (lock) {
//                System.out.println("elevator" + this.id + " remise from floor " + floorToString(this.curFloor));
            remiseList.remove(0);
            return this.move();
        }
    }
    
    public void reverse() {
        synchronized (lock) {
            direction = !direction;
        }
    }

    public void waitRequest() {
        synchronized (lock) {
            if (this.isEmpty()) {
                try {
                    lock.wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    public void waitQuantum(long waitTime) {
        synchronized (lockQuantum) {
            try {
                lockQuantum.wait(waitTime);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public boolean isEmpty() {
        synchronized (lock) {
            return reqMap.isEmpty() && scheList.isEmpty()
                && buffer.isEmpty() && updateList.isEmpty() && remiseList.isEmpty();
        }
    }

    public int getId() {
        return id;
    }

    public String getCurFloor() {
        synchronized (lock) { return floorToString(curFloor); }
    }

    public int getNumFloor() {
        synchronized (lock) { return curFloor; }
    }

    public int getCurNumber() {
        synchronized (lock) { return curNumber; }
    }

    public boolean getDirection() {
        synchronized (lock) { return direction; }
    }

    public int getSharedFloor() {
        synchronized (lock) { return this.sharedFloor; }
    }

    public void notifyElevator() {
        synchronized (lock) {
            synchronized (lockQuantum) {
                lock.notifyAll();
                lockQuantum.notifyAll();
            }
        }
    }

    public boolean hasSche() {
        synchronized (lock) {
            return !scheList.isEmpty();
        }
    }

    public void scheEnd() {
        synchronized (lock) {
            isSche = false;
        }
        Counter.solvedUpdate();
    }

    public ScheReqEntry scheInit() {
        ScheReqEntry scheReqEntry;
        long lastTime = 0;

        synchronized (lock) {
            isSche = true;
            scheReqEntry = scheList.remove(0);
            this.relieveBuffer();
            if (scheReqEntry.getToFloor() == curFloor) { return scheReqEntry; }
            else if ((scheReqEntry.getToFloor() > curFloor) != direction) {
                if (!passengers.isEmpty()) {
                    TimableOutput.println(String.format("OPEN-%s-%d", floorToString(curFloor), id));
                    lastTime = System.nanoTime();
                    alloff();
                }
                reverse();
            } else { lastTime = partoff(scheReqEntry); }
        }
        if (lastTime != 0) { sleepAndClose(lastTime); }
        return scheReqEntry;
    }

    public void receiveCancel() {
        synchronized (lock) {
            for (TreeSet<PersonReqEntry> set : reqMap.values()) {
                for (PersonReqEntry person : set) {
                    reqList.pushPerson(person);
                }
            }
            reqMap.clear();
        }
    }

    public void relieveBuffer() {
        synchronized (lock) {
            for (PersonReqEntry it : buffer) {
                reqList.pushPerson(it);
            }
            buffer.clear();
        }
    }

    public void alloff() {
        synchronized (lock) {
            for (PersonReqEntry it : passengers) {
                if (it.getToFloor() == curFloor) {
                    TimableOutput.println(String.format("OUT-S-%d-%s-%d", it.getPersonId(),
                        floorToString(curFloor), id));
                    Counter.solvedUpdate();
                } else {
                    it.setFromFloor(curFloor);
                    TimableOutput.println(String.format("OUT-F-%d-%s-%d", it.getPersonId(),
                        floorToString(curFloor), id));
                    reqList.pushPerson(it);
                }
            }
            passengers.clear();
            curNumber = 0;
        }
    }

    private long partoff(ScheReqEntry scheReqEntry) {
        long lastTime = 0;
        boolean close = true;
        synchronized (lock) {
            Iterator<PersonReqEntry> iterator = passengers.iterator();
            PersonReqEntry it;
            while (iterator.hasNext()) {
                it = iterator.next();
                if (abs(it.getNextFloor() - curFloor) <
                    abs(it.getNextFloor() - scheReqEntry.getToFloor())) {
                    if (close) {
                        TimableOutput.println(String.format("OPEN-%s-%d",
                            floorToString(curFloor), id));
                        lastTime = System.nanoTime();
                        close = false;
                    }
                    iterator.remove();
                    curNumber--;
                    if (it.getToFloor() == curFloor) {
                        TimableOutput.println(String.format("OUT-S-%d-%s-%d",
                            it.getPersonId(), floorToString(curFloor), id));
                        Counter.solvedUpdate();
                    } else {
                        TimableOutput.println(String.format("OUT-F-%d-%s-%d",
                            it.getPersonId(), floorToString(curFloor), id));
                        it.setFromFloor(curFloor);
                        reqList.pushPerson(it);
                    }
                }
            }
        }
        return lastTime;
    }

    public void tryDispatchPerson(PersonReqEntry personReqEntry) {
        synchronized (lock) {
            this.buffer.add(personReqEntry);
            lock.notifyAll();
        }
    }

    public long receive() {
        synchronized (lock) {
            long lastTime = 0;
            PersonReqEntry personReqEntry = buffer.remove(0);
            TimableOutput.println(String.format("RECEIVE-%d-%d", personReqEntry.getPersonId(), id));
            if (reqMap.isEmpty() && passengers.isEmpty()) {
                lastTime = System.nanoTime();
            }
            this.addPerson(personReqEntry);
            for (PersonReqEntry it : buffer) {
                TimableOutput.println(String.format("RECEIVE-%d-%d", it.getPersonId(), id));
                this.addPerson(it);
            }
            buffer.clear();
            return lastTime;
        }
    }

    public boolean isBufferEmpty() {
        synchronized (lock) {
            return buffer.isEmpty();
        }
    }

    public boolean isSche() {
        synchronized (lock) {
            return this.isSche;
        }
    }

    public boolean hasUpdate() {
        return !updateList.isEmpty();
    }

//    public boolean isUpdate() {
//        synchronized (lock) {
//            return isUpdate;
//        }
//    }

    public long update() {
        long lastTime = 0;
        UpdateReqEntry updateReqEntry;
        synchronized (lock) {
            isUpdate = true;
            updateReqEntry = updateList.remove(0);
            this.relieveBuffer();
            if (!passengers.isEmpty()) {
                TimableOutput.println(String.format("OPEN-%s-%d", floorToString(curFloor), id));
                lastTime = System.nanoTime();
                this.alloff();
            }
        }
        if (lastTime != 0) { sleepAndClose(lastTime); }
        synchronized (lockBarrier) {
            try {
                barrier.await();
            } catch (InterruptedException | BrokenBarrierException e) {
                throw new RuntimeException(e);
            }
        }
        lastTime = System.nanoTime();
        synchronized (lock) {
            isUpdate = false;
            this.sharedFloor = updateReqEntry.getTransferFloor();
            if (this.id == updateReqEntry.getA()) {
                this.curFloor = updateReqEntry.getTransferFloor() + 1;
//                System.out.println("elevator" + this.id + ": update to floor" + floorToString(this.curFloor));
            } else {
                this.curFloor = updateReqEntry.getTransferFloor() - 1;
//                System.out.println("elevator" + this.id + ": update to floor" + floorToString(this.curFloor));
            }
        }
        return lastTime;
    }

    private void sleepAndClose(long lastTime) {
        long sleepTime = 400 - TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - lastTime);
        try {
            Thread.sleep(sleepTime);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        synchronized (lock) {
            TimableOutput.println(String.format("CLOSE-%s-%d", floorToString(curFloor), id));
        }
    }

    public void reqSharedFloor() {
        if (semaphore.tryAcquire()) {
            return;
//                System.out.println("elevator" + this.id + ": get semaphore directly on floor " + floorToString(curFloor));
        }
        else {
                reqList.pushRemise(new RemiseReqEntry(otherId));
//                System.out.println("elevator" + this.id + ": notify another elevator on floor " + floorToString(curFloor));
                try {
                    semaphore.acquire();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
//                    System.out.println("elevator" + this.id + ": get semaphore by notify on floor " + floorToString(curFloor));
        }
    }

    public boolean hasRemise() {
        synchronized (lock) {
            return !remiseList.isEmpty();
        }
    }

    private String floorToString(int floor) {
        if (floor >= 0) { return "F" + (char)(floor + '1'); }
        else { return "B" + (char)(-floor + '0'); }
    }
}
