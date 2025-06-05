import com.oocourse.library3.LibraryBookId;
import java.util.ArrayList;

public class BorrowReturnOffice {
    private ArrayList<LibraryBookId> books = new ArrayList<>();

    public BorrowReturnOffice() {}

    public boolean containsBook() {
        return !books.isEmpty();
    }

    public void addBook(LibraryBookId bookId) {
        books.add(bookId);
    }

    public ArrayList<LibraryBookId> clearBooks() {
        ArrayList<LibraryBookId> clearedBooks = books;
        books = new ArrayList<>();
        return clearedBooks;
    }
}
