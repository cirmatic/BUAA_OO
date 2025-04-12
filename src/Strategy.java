public class Strategy {
    public Strategy() {}

    public Advice getAdvice(InfoTable infoTable) {
        if (infoTable.hasUpdate()) {
            return Advice.UPDATE;
        }
        else if (infoTable.hasSche()) {
            return Advice.SCHE;
        }
        else if (!infoTable.isBufferEmpty()) {
            return Advice.RECEIVE;
        }
        else if (canOpen(infoTable)) {
            return Advice.OPEN;
        }
        else if (infoTable.hasRemise()) {
            return Advice.REMISE;
        }
        else if (infoTable.getCurNumber() > 0) {
            return Advice.MOVE;
        }
        else {
            if (Counter.isEnd()) {
                return Advice.END;
            } else if (infoTable.isEmpty() && !Counter.isEnd()) {
                return Advice.WAIT;
            } else if (infoTable.hasUpdate()) {
                return Advice.UPDATE;
            } else if (infoTable.hasSche()) {
                return Advice.SCHE;
            } else if (!infoTable.isBufferEmpty()) {
                return Advice.RECEIVE;
            } else if (infoTable.hasRemise()) {
                return Advice.REMISE;
            } else if (infoTable.nextDirection() == infoTable.getDirection()) {
                return Advice.MOVE;
            } else {
                return Advice.REVERSE;
            }
        }
    }

    private boolean canOpen(InfoTable infoTable) {
        return infoTable.canGetOff() || infoTable.canGetOn();
    }
}
