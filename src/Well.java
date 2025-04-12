import java.util.HashMap;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;

public class Well {
    private final HashMap<String, InfoTable> infoTables = new HashMap<>();
    private int transferFloor;
    private boolean updated;
    private final int id;

    public Well(InfoTable infoTable, int id) {
        this.infoTables.put("B", infoTable);
        this.id = id;
        this.transferFloor = Integer.MAX_VALUE;
        this.updated = false;
    }

    public void dispatchPerson(PersonReqEntry personReqEntry) {
        if (transferFloor == Integer.MAX_VALUE) {
            personReqEntry.setNextFloor(personReqEntry.getToFloor());
            infoTables.get("B").tryDispatchPerson(personReqEntry);
        }
        else if (personReqEntry.getFromFloor() <= transferFloor
            && personReqEntry.getToFloor() <= transferFloor) {
            personReqEntry.setNextFloor(personReqEntry.getToFloor());
            infoTables.get("B").tryDispatchPerson(personReqEntry);
        }
        else if (personReqEntry.getFromFloor() >= transferFloor
            && personReqEntry.getToFloor() >= transferFloor) {
            personReqEntry.setNextFloor(personReqEntry.getToFloor());
            infoTables.get("A").tryDispatchPerson(personReqEntry);
        }
        else if (personReqEntry.getFromFloor() < transferFloor) {
            personReqEntry.setNextFloor(transferFloor);
            infoTables.get("B").tryDispatchPerson(personReqEntry);
        }
        else {
            personReqEntry.setNextFloor(transferFloor);
            infoTables.get("A").tryDispatchPerson(personReqEntry);
        }
    }

    public void dispatchSche(ScheReqEntry scheReqEntry) {
        if (this.id == scheReqEntry.getElevatorId()) {
            infoTables.get("B").addSche(scheReqEntry);
        }
        else {
            infoTables.get("A").addSche(scheReqEntry);
        }
    }

    public void dispatchUpdate(UpdateReqEntry updateReqEntry, CyclicBarrier barrier,
        Semaphore semaphore, InfoTable infoTableA, InfoTable infoTableB, Object lockShared) {
        if (id == updateReqEntry.getA()) {
            infoTables.get("B").addUpdate(updateReqEntry, barrier,
                semaphore, infoTableB.getId(), lockShared);
        }
        else if (id == updateReqEntry.getB()) {
            this.updated = true;
            this.transferFloor = updateReqEntry.getTransferFloor();
            this.infoTables.put("A", infoTableA);
            infoTables.get("B").addUpdate(updateReqEntry, barrier,
                semaphore, infoTableA.getId(), lockShared);
        }
        else {
            System.out.println("well in neither A nor B");
        }
    }

    public void dispatchRemise(RemiseReqEntry remiseReqEntry) {
        for (InfoTable infoTable : infoTables.values()) {
            if (remiseReqEntry.getId() == infoTable.getId()) {
                infoTable.addRemise(remiseReqEntry);
                return;
            }
        }
    }

    public boolean isUpdated() {
        return updated;
    }

    public int getTransferFloor() {
        return transferFloor;
    }

    public boolean isSche() {
        return infoTables.get("B").isSche();
    }

    public boolean isElevatorExist(int elevatorId) {
        for (InfoTable infoTable : infoTables.values()) {
            if (elevatorId == infoTable.getId()) {
                return true;
            }
        }
        return false;
    }
}