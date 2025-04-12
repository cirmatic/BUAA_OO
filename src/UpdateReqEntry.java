public class UpdateReqEntry extends ReqEntry {
    private final int idA;
    private final int idB;
    private final int transferFloor;

    public UpdateReqEntry(int idA, int idB, int transferFloor) {
        this.idA = idA;
        this.idB = idB;
        this.transferFloor = transferFloor;
    }

    public int getA() {
        return idA;
    }

    public int getB() {
        return idB;
    }

    public int getTransferFloor() {
        return transferFloor;
    }
}
