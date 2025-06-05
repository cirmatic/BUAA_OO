import com.oocourse.library3.LibraryBookId;

import java.util.ArrayList;
import java.util.HashMap;

public class ReadRoom {
    private final HashMap<String, LibraryBookId> books = new HashMap<>();

    public ReadRoom() {}

    public void addBook(String studentId, LibraryBookId id) {
        books.put(studentId, id);
    }

    public LibraryBookId removeBook(String studentId) {
        return books.remove(studentId);
    }

    public boolean containsUser(String studentId) {
        return books.containsKey(studentId);
    }

    public ArrayList<LibraryBookId> clearBooks() {
        ArrayList<LibraryBookId> remainBooks = new ArrayList<>(books.values());
        books.clear();
        return remainBooks;
    }
}
