import com.oocourse.library3.LibraryBookId;

import java.util.HashMap;

public class ReadRoom {
    private HashMap<String, LibraryBookId> books = new HashMap<>();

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

    public HashMap<String, LibraryBookId> clearBooks() {
        HashMap<String, LibraryBookId> remainBooks = books;
        books = new HashMap<>();
        return remainBooks;
    }
}
