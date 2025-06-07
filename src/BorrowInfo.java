import java.time.LocalDate;

public class BorrowInfo {
    private final String studentId;
    private final LocalDate borrowDate;
    private LocalDate dueDate;

    public BorrowInfo(String studentId, LocalDate borrowDate, LocalDate dueDate) {
        this.studentId = studentId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
    }

    public String getStudentId() {
        return studentId;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
}
