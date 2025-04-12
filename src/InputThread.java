import com.oocourse.elevator3.ElevatorInput;
import com.oocourse.elevator3.Request;
import com.oocourse.elevator3.PersonRequest;
import com.oocourse.elevator3.UpdateRequest;
import com.oocourse.elevator3.ScheRequest;
import java.io.IOException;

public class InputThread extends Thread {
    private final ReqList reqList;

    public InputThread(ReqList reqList) {
        this.reqList = reqList;
    }

    @Override
    public void run() {
        ElevatorInput elevatorInput = new ElevatorInput(System.in);

        while (true) {
            Request request = elevatorInput.nextRequest();

            if (request == null) {
                Counter.setEnd();
                break;
            }
            else {
                if (request instanceof PersonRequest) {
                    // 请求总数加1
                    Counter.requestUpdate();

                    PersonRequest personRequest = (PersonRequest) request;
                    int toFloor = floorToNumber(personRequest.getToFloor());
                    int fromFloor = floorToNumber(personRequest.getFromFloor());
                    PersonReqEntry personReqEntry = new PersonReqEntry(personRequest.getPersonId(),
                        personRequest.getPriority(), fromFloor, toFloor);

                    addReqEntry(personReqEntry);
                }
                else if (request instanceof ScheRequest) {
                    Counter.requestUpdate();

                    ScheRequest scheRequest = (ScheRequest) request;
                    int toFloor = floorToNumber(scheRequest.getToFloor());
                    ScheReqEntry scheReqEntry = new ScheReqEntry(
                        scheRequest.getElevatorId(), scheRequest.getSpeed(), toFloor);

                    addReqEntry(scheReqEntry);
                }
                else if (request instanceof UpdateRequest) {
                    // 请求总数加1
                    Counter.requestUpdate();

                    UpdateRequest updateRequest = (UpdateRequest) request;
                    int transferFloor = floorToNumber(updateRequest.getTransferFloor());
                    UpdateReqEntry updateReqEntry = new UpdateReqEntry(
                        updateRequest.getElevatorAId(),
                        updateRequest.getElevatorBId(), transferFloor);

                    addReqEntry(updateReqEntry);
                }
            }
        }
        try {
            elevatorInput.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void addReqEntry(ReqEntry reqEntry) {
        if (reqEntry == null) {
            return;
        } else if (reqEntry instanceof PersonReqEntry) {
            reqList.pushPerson((PersonReqEntry) reqEntry);
        } else if (reqEntry instanceof ScheReqEntry) {
            reqList.pushSche((ScheReqEntry) reqEntry);
        } else if (reqEntry instanceof UpdateReqEntry) {
            reqList.pushUpdate((UpdateReqEntry) reqEntry);
        } else {
            return;
        }
    }

    private int floorToNumber(String floor) {
        if (floor.charAt(0) == 'F') {
            return floor.charAt(1) - '1';
        }
        else if (floor.charAt(0) == 'B') {
            return -(floor.charAt(1) - '0');
        }
        else {
            System.out.println("Invalid floor: " + floor);
            return 0;
        }
    }
}
