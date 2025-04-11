import java.util.ArrayList;
import java.util.TreeSet;

public class ReqList {
    private final TreeSet<PersonReqEntry> personList = new TreeSet<>();
    private final ArrayList<ScheReqEntry> scheList = new ArrayList<>();
    private final ArrayList<UpdateReqEntry> updateList = new ArrayList<>();
    private final ArrayList<RemiseReqEntry> remiseList = new ArrayList<>();

    public ReqList() {}

    /*添加请求*/
    public synchronized void pushPerson(PersonReqEntry personReqEntry) {
        this.personList.add(personReqEntry);
        this.notifyAll();
    }

    /*返回并删除最后一个（优先级最高）*/
    public synchronized PersonReqEntry popPerson() {
        return this.personList.pollLast();
    }

    public synchronized boolean isPersonEmpty() {
        return this.personList.isEmpty();
    }

    public synchronized void pushSche(ScheReqEntry scheReqEntry) {
        this.scheList.add(scheReqEntry);
        this.notifyAll();
    }

    public synchronized ScheReqEntry popSche() {
        return this.scheList.remove(0);
    }

    public synchronized boolean isScheEmpty() {
        return this.scheList.isEmpty();
    }

    public synchronized void pushUpdate(UpdateReqEntry updateReqEntry) {
        this.updateList.add(updateReqEntry);
        this.notifyAll();
    }

    public synchronized UpdateReqEntry popUpdate() {
        return this.updateList.remove(0);
    }

    public synchronized boolean isUpdateEmpty() {
        return this.updateList.isEmpty();
    }

    public synchronized void pushRemise(RemiseReqEntry remiseReqEntry) {
        this.remiseList.add(remiseReqEntry);
        this.notifyAll();
    }

    public synchronized RemiseReqEntry popRemise() {
        return this.remiseList.remove(0);
    }

    public synchronized boolean isRemiseEmpty() {
        return this.remiseList.isEmpty();
    }

    public synchronized void waitRequest() {
        if (this.isEmpty()) {
            try {
                this.wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private synchronized boolean isEmpty() {
        return this.personList.isEmpty() && this.scheList.isEmpty()
            && this.updateList.isEmpty() && this.remiseList.isEmpty();
    }

    public synchronized void notifyDispatch() {
        this.notifyAll();
    }
}
