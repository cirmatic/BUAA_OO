import com.oocourse.library3.LibraryBookId;
import com.oocourse.library3.LibraryBookIsbn;

import java.util.HashSet;

import static java.lang.Math.min;
import static sun.swing.MenuItemLayoutHelper.max;

public class User {
    private final String studentId;
    private final HashSet<LibraryBookId> ids = new HashSet<>();
    private final HashSet<LibraryBookIsbn> isbns = new HashSet<>();
    private int btypes = 0;
    private int credit;

    public User(String studentId) {
        this.studentId = studentId;
        this.credit = 100;
    }

    public String getStudentId() {
        return studentId;
    }

    public int getCredit() {
        return credit;
    }

    public void addCredit(int credit) {
        this.credit = min(this.credit + credit, 180);
    }

    public void subCredit(int credit) {
        this.credit = max(this.credit - credit, 0);
    }

    public boolean containsBook(LibraryBookIsbn isbn) {
        if (isbn.getType() == LibraryBookIsbn.Type.B && btypes > 0) {
            return true;
        }
        else if (isbn.getType() == LibraryBookIsbn.Type.C && isbns.contains(isbn)) {
            return true;
        }
        else {
            return false;
        }
    }

    public void addBook(LibraryBookId id) {
        if (id.getType() == LibraryBookIsbn.Type.B) {
            btypes++;
        }
        ids.add(id);
        isbns.add(new LibraryBookIsbn(id.getType(), id.getUid()));
    }

    public void removeBook(LibraryBookId id) {
        if (id.getType() == LibraryBookIsbn.Type.B) {
            btypes--;
        }
        ids.remove(id);
        isbns.remove(new LibraryBookIsbn(id.getType(), id.getUid()));
    }
}
