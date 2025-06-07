import com.oocourse.library3.LibraryBookId;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Iterator;

public class AppointmentOffice {
    private final HashMap<String, LibraryBookId> appointmentTable = new HashMap<>();
    private final HashMap<String, LocalDate> arriveTime = new HashMap<>();

    public AppointmentOffice() {}

    public boolean containsAppointment(String studentId) {
        return appointmentTable.containsKey(studentId);
    }

    public LibraryBookId queryAppointment(String studentId) {
        if (containsAppointment(studentId)) {
            return appointmentTable.get(studentId);
        }
        else {
            return null;
        }
    }

    public void addAppointmentBook(LocalDate date, String studentId, LibraryBookId bookId) {
        appointmentTable.put(studentId, bookId);
        arriveTime.put(studentId, date);
    }

    public LibraryBookId removeAppointmentBook(String studentId) {
        arriveTime.remove(studentId);
        return appointmentTable.remove(studentId);
    }

    public HashMap<String, LibraryBookId> clearOvertimeBooks(LocalDate date) {
        HashMap<String, LibraryBookId> clearBooks = new HashMap<>();
        Iterator<String> iterator = arriveTime.keySet().iterator();
        long diff = 0;
        while (iterator.hasNext()) {
            String studentId = iterator.next();
            LocalDate arriveDate = arriveTime.get(studentId);
            diff = ChronoUnit.DAYS.between(arriveDate, date);
            if (diff >= 5) {
                iterator.remove();
                clearBooks.put(studentId, appointmentTable.remove(studentId));
            }
        }
        return clearBooks;
    }
}
