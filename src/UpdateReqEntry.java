public class UpdateReqEntry extends ReqEntry{
    private final int A;
    private final int B;
    private final int transferFloor;

    public UpdateReqEntry(int A, int B, int transferFloor) {
        this.A = A;
        this.B = B;
        this.transferFloor = transferFloor;
    }

    public int getA() {
        return A;
    }

    public int getB() {
        return B;
    }

    public int getTransferFloor() {
        return transferFloor;
    }
}
