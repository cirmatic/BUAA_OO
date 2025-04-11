public class ScheReqEntry extends ReqEntry {
    private final int elevatorId;
    private final double speed;
    private final int toFloor;

    public ScheReqEntry(int elevatorId, double speed, int toFloor) {
        this.elevatorId = elevatorId;
        this.speed = speed;
        this.toFloor = toFloor;
    }

    public int getElevatorId() {
        return elevatorId;
    }

    public double getSpeed() {
        return speed;
    }

    public int getToFloor() {
        return toFloor;
    }
}
