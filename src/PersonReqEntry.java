public class PersonReqEntry extends ReqEntry implements Comparable<PersonReqEntry> {
    private final int personId;
    private final int priority;
    private int fromFloor;
    private final int toFloor;
    private int nextFloor;

    public PersonReqEntry(int personId, int priority, int fromFloor, int toFloor) {
        this.personId = personId;
        this.priority = priority;
        this.fromFloor = fromFloor;
        this.toFloor = toFloor;
        this.nextFloor = toFloor;
    }

    public int getPersonId() {
        return personId;
    }

    public int getPriority() {
        return priority;
    }

    public synchronized int getFromFloor() {
        return fromFloor;
    }

    public int getToFloor() {
        return toFloor;
    }

    /*返回该乘客当前的期望方向*/
    public synchronized boolean getDirection() {
        return toFloor > fromFloor;
    }

    public synchronized int getNextFloor() {
        return nextFloor;
    }

    public synchronized void setFromFloor(int fromFloor) {
        this.fromFloor = fromFloor;
    }

    public synchronized void setNextFloor(int nextFloor) {
        this.nextFloor = nextFloor;
    }

    // 升序排列
    @Override
    public int compareTo(PersonReqEntry personReqEntry) {
        int result = Integer.compare(this.priority, personReqEntry.priority);
        if (result == 0) {
            result = Integer.compare(this.personId, personReqEntry.personId);
        }
        return result;
    }
}
