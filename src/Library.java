import com.oocourse.library3.LibraryBookId;
import com.oocourse.library3.LibraryBookIsbn;
import com.oocourse.library3.LibraryBookState;
import com.oocourse.library3.LibraryCloseCmd;
import com.oocourse.library3.LibraryCommand;
import com.oocourse.library3.LibraryMoveInfo;
import com.oocourse.library3.LibraryOpenCmd;
import com.oocourse.library3.LibraryQcsCmd;
import com.oocourse.library3.LibraryReqCmd;
import com.oocourse.library3.LibraryTrace;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;

import static com.oocourse.library3.LibraryIO.PRINTER;
import static com.oocourse.library3.LibraryIO.SCANNER;

public class Library {
    private final AppointmentOffice appointmentOffice = new AppointmentOffice();
    private final BookShelf bookShelf = new BookShelf();
    private final BookShelf hotBookShelf = new BookShelf();
    private final BorrowReturnOffice borrowReturnOffice = new BorrowReturnOffice();
    private final HashMap<String, User> users = new HashMap<>();
    private final HashMap<LibraryBookId, Book> books = new HashMap<>();
    private final HashMap<String, LibraryBookIsbn> orderTable = new HashMap<>();
    private final ReadRoom readRoom = new ReadRoom();
    private final HashSet<LibraryBookIsbn> hotBooks = new HashSet<>();
    private final HashMap<LibraryBookId, BorrowInfo> borrowInfos = new HashMap<>();

    public Library() {}

    public void serve() {
        Map<LibraryBookIsbn, Integer> bookList = SCANNER.getInventory(); // 获取图书馆内所有书籍ISBN号及相应副本数
        storeBooks(bookList);

        while (true) {
            LibraryCommand command = SCANNER.nextCommand();
            if (command == null) { break; }
            if (command instanceof LibraryOpenCmd) {
                openLibrary((LibraryOpenCmd) command);
            } else if (command instanceof LibraryCloseCmd) {
                closeLibrary((LibraryCloseCmd) command);
            } else if (command instanceof LibraryQcsCmd) {
                qcs((LibraryQcsCmd) command);
            } else {
                handleCmd(command);
            }
        }
    }

    private void storeBooks(Map<LibraryBookIsbn, Integer> bookList) {
        for (LibraryBookIsbn isbn : bookList.keySet()) {
            for (int i = 1; i <= bookList.get(isbn); i++) {
                LibraryBookId id = new LibraryBookId(isbn.getType(), isbn.getUid(),
                    String.format("%02d", i));
                Book book = new Book(isbn, id);
                books.put(id, book);
                bookShelf.addBook(book);
            }
        }
    }

    private void dueBorrow(LocalDate nowDate) {
        for (LibraryBookId id : borrowInfos.keySet()) {
            BorrowInfo borrowInfo = borrowInfos.get(id);
            long diff = ChronoUnit.DAYS.between(borrowInfo.getDueDate(), nowDate);
            if (diff > 0) {
                users.get(borrowInfo.getStudentId()).subCredit(5 * (int) diff);
                borrowInfos.get(id).setDueDate(nowDate);
            }
        }
    }

    private void qcs(LibraryQcsCmd cmd) {
        String studentId = cmd.getStudentId();
        if (!users.containsKey(studentId)) {
            users.put(studentId, new User(studentId));
        }

        PRINTER.info(cmd.getDate(), cmd.getStudentId(), users.get(cmd.getStudentId()).getCredit());
    }

    private void openLibrary(LibraryOpenCmd cmd) {
        ArrayList<LibraryMoveInfo> moveInfos = new ArrayList<>();
        HashMap<String, LibraryBookId> overTimeBookInfos =
            appointmentOffice.clearOvertimeBooks(cmd.getDate());

        // 处理逾期还书
        dueBorrow(cmd.getDate());
        // 处理appointment逾期的书
        for (String studentId : overTimeBookInfos.keySet()) {
            LibraryBookId bookId = overTimeBookInfos.get(studentId);
            users.get(studentId).subCredit(15);
            books.get(bookId).setLibraryBookState(LibraryBookState.BOOKSHELF);
            books.get(bookId).addLibraryTrace(new LibraryTrace(cmd.getDate(),
                LibraryBookState.APPOINTMENT_OFFICE, LibraryBookState.BOOKSHELF));
            moveInfos.add(new LibraryMoveInfo(bookId,
                LibraryBookState.APPOINTMENT_OFFICE, LibraryBookState.BOOKSHELF));
            bookShelf.addBook(books.get(bookId));
        }

        // 处理预约清单的书
        Iterator<String> iterator = orderTable.keySet().iterator();
        while (iterator.hasNext()) {
            String studentId = iterator.next();
            LibraryBookId bookId = bookShelf.removeBook(orderTable.get(studentId));
            if (bookId != null) {
                iterator.remove();
                books.get(bookId).setLibraryBookState(LibraryBookState.APPOINTMENT_OFFICE);
                books.get(bookId).addLibraryTrace(new LibraryTrace(cmd.getDate(),
                    LibraryBookState.BOOKSHELF, LibraryBookState.APPOINTMENT_OFFICE));
                moveInfos.add(new LibraryMoveInfo(bookId,
                    LibraryBookState.BOOKSHELF, LibraryBookState.APPOINTMENT_OFFICE, studentId));
                appointmentOffice.addAppointmentBook(cmd.getDate(), studentId, bookId);
            }
        }

        // 分类热门书籍和非热门书籍
        ArrayList<LibraryBookId> newHotBooks = bookShelf.removeHotBooks(hotBooks);
        for (LibraryBookId bookId : newHotBooks) {
            books.get(bookId).setLibraryBookState(LibraryBookState.HOT_BOOKSHELF);
            books.get(bookId).addLibraryTrace(new LibraryTrace(cmd.getDate(),
                LibraryBookState.BOOKSHELF, LibraryBookState.HOT_BOOKSHELF));
            moveInfos.add(new LibraryMoveInfo(bookId,
                LibraryBookState.BOOKSHELF, LibraryBookState.HOT_BOOKSHELF));
            hotBookShelf.addBook(books.get(bookId));
        }
        hotBooks.clear();

        PRINTER.move(cmd.getDate(), moveInfos);
    }

    private void closeLibrary(LibraryCloseCmd cmd) {
        ArrayList<LibraryMoveInfo> moveInfos = new ArrayList<>();
        ArrayList<LibraryBookId> borrowedBooks = borrowReturnOffice.clearBooks();
        HashMap<String, LibraryBookId> readBookInfos = readRoom.clearBooks();
        ArrayList<LibraryBookId> removedHotBooks = hotBookShelf.clearBooks();

        // 处理borrow的书
        for (LibraryBookId bookId : borrowedBooks) {
            books.get(bookId).setLibraryBookState(LibraryBookState.BOOKSHELF);
            books.get(bookId).addLibraryTrace(new LibraryTrace(cmd.getDate(),
                LibraryBookState.BORROW_RETURN_OFFICE, LibraryBookState.BOOKSHELF));
            moveInfos.add(new LibraryMoveInfo(bookId,
                LibraryBookState.BORROW_RETURN_OFFICE, LibraryBookState.BOOKSHELF));
            bookShelf.addBook(books.get(bookId));
        }

        // 处理readRoom的书
        for (String studentId : readBookInfos.keySet()) {
            LibraryBookId bookId = readBookInfos.get(studentId);
            users.get(studentId).subCredit(10);
            books.get(bookId).setLibraryBookState(LibraryBookState.BOOKSHELF);
            books.get(bookId).addLibraryTrace(new LibraryTrace(cmd.getDate(),
                LibraryBookState.READING_ROOM, LibraryBookState.BOOKSHELF));
            moveInfos.add(new LibraryMoveInfo(bookId,
                LibraryBookState.READING_ROOM, LibraryBookState.BOOKSHELF));
            bookShelf.addBook(books.get(bookId));
        }

        // 处理热门书架的书籍
        for (LibraryBookId bookId : removedHotBooks) {
            books.get(bookId).setLibraryBookState(LibraryBookState.BOOKSHELF);
            books.get(bookId).addLibraryTrace(new LibraryTrace(cmd.getDate(),
                LibraryBookState.HOT_BOOKSHELF, LibraryBookState.BOOKSHELF));
            moveInfos.add(new LibraryMoveInfo(bookId,
                LibraryBookState.HOT_BOOKSHELF, LibraryBookState.BOOKSHELF));
            bookShelf.addBook(books.get(bookId));
        }

        PRINTER.move(cmd.getDate(), moveInfos);
    }

    private void handleCmd(LibraryCommand command) {
        LibraryReqCmd req = (LibraryReqCmd) command;
        LibraryReqCmd.Type type = req.getType(); // 指令对应的类型（查询/阅读/借阅/预约/还书/取书/归还）
        String studentId = req.getStudentId();
        if (!users.containsKey(studentId)) {
            users.put(studentId, new User(studentId));
        }

        switch (type) {
            case QUERIED:
                queried(req);
                break;
            case BORROWED:
                borrowed(req);
                break;
            case ORDERED:
                ordered(req);
                break;
            case RETURNED:
                returned(req);
                break;
            case PICKED:
                picked(req);
                break;
            case READ:
                read(req);
                break;
            case RESTORED:
                restored(req);
                break;
            default:
                break;
        }
    }

    private void queried(LibraryReqCmd req) {
        LibraryBookId bookId = req.getBookId();
        PRINTER.info(req.getDate(), bookId, books.get(bookId).getLibraryTraces());
    }

    private void borrowed(LibraryReqCmd req) {
        // borrowed输入只有isbn
        LibraryBookIsbn bookIsbn = req.getBookIsbn(); // 指令对应的书籍ISBN号（type-uid）
        String studentId = req.getStudentId(); // 指令对应的用户Id
        User user = users.get(studentId);

        if (bookIsbn.getType() == LibraryBookIsbn.Type.A
            || user.containsBook(bookIsbn) || user.getCredit() < 60) {
            PRINTER.reject(req);
        }
        else {
            LibraryBookId id = bookShelf.removeBook(bookIsbn);
            if (id == null) {
                id = hotBookShelf.removeBook(bookIsbn);
                if (id != null) {
                    books.get(id).addLibraryTrace(new LibraryTrace(req.getDate(),
                        LibraryBookState.HOT_BOOKSHELF, LibraryBookState.USER));
                }
            }
            else {
                books.get(id).addLibraryTrace(new LibraryTrace(req.getDate(),
                    LibraryBookState.BOOKSHELF, LibraryBookState.USER));
            }

            if (id != null) {
                books.get(id).setLibraryBookState(LibraryBookState.USER);
                user.addBook(id);
                hotBooks.add(bookIsbn);
                if (id.getType() == LibraryBookIsbn.Type.B) {
                    borrowInfos.put(id, new BorrowInfo(studentId, req.getDate(),
                        req.getDate().plusDays(30)));
                }
                else if (id.getType() == LibraryBookIsbn.Type.C) {
                    borrowInfos.put(id, new BorrowInfo(studentId, req.getDate(),
                        req.getDate().plusDays(60)));
                }
                PRINTER.accept(req, id);
                return;
            }
            PRINTER.reject(req);
        }
    }

    private void ordered(LibraryReqCmd req) {
        LibraryBookIsbn bookIsbn = req.getBookIsbn();
        String studentId = req.getStudentId();
        User user = users.get(studentId);
        if (orderTable.containsKey(studentId) || appointmentOffice.containsAppointment(studentId)) {
            PRINTER.reject(req);
        }
        else if (bookIsbn.getType() == LibraryBookIsbn.Type.A
            || user.containsBook(bookIsbn) || user.getCredit() < 100) {
            PRINTER.reject(req);
        }
        else {
            orderTable.put(studentId, bookIsbn);
            PRINTER.accept(req);
        }
    }

    private void returned(LibraryReqCmd req) {
        // returned输入id
        LibraryBookId bookId = req.getBookId();
        String studentId = req.getStudentId();
        users.get(studentId).removeBook(bookId);
        books.get(bookId).setLibraryBookState(LibraryBookState.BORROW_RETURN_OFFICE);
        books.get(bookId).addLibraryTrace(new LibraryTrace(req.getDate(),
            LibraryBookState.USER, LibraryBookState.BORROW_RETURN_OFFICE));
        borrowReturnOffice.addBook(bookId);

        long diff = 0;
        diff = ChronoUnit.DAYS.between(borrowInfos.get(bookId).getBorrowDate(), req.getDate());
        borrowInfos.remove(bookId);
        if ((bookId.getType() == LibraryBookIsbn.Type.B && diff <= 30) ||
            (bookId.getType() == LibraryBookIsbn.Type.C && diff <= 60)) {
            users.get(studentId).addCredit(10);
            PRINTER.accept(req, "not overdue");
        }
        else {
            PRINTER.accept(req, "overdue");
        }
    }

    private void picked(LibraryReqCmd req) {
        LibraryBookIsbn bookIsbn = req.getBookIsbn();
        String studentId = req.getStudentId();
        LibraryBookId bookId = appointmentOffice.queryAppointment(studentId);

        if (bookId == null || users.get(studentId).containsBook(bookIsbn)) {
            PRINTER.reject(req);
        }
        else {
            bookId = appointmentOffice.removeAppointmentBook(studentId);
            books.get(bookId).setLibraryBookState(LibraryBookState.USER);
            books.get(bookId).addLibraryTrace(new LibraryTrace(req.getDate(),
                LibraryBookState.APPOINTMENT_OFFICE, LibraryBookState.USER));
            users.get(studentId).addBook(bookId);
            if (bookId.getType() == LibraryBookIsbn.Type.B) {
                borrowInfos.put(bookId, new BorrowInfo(studentId, req.getDate(),
                    req.getDate().plusDays(30)));
            }
            else if (bookId.getType() == LibraryBookIsbn.Type.C) {
                borrowInfos.put(bookId, new BorrowInfo(studentId, req.getDate(),
                    req.getDate().plusDays(60)));
            }
            PRINTER.accept(req, bookId);
        }
    }

    private void read(LibraryReqCmd req) {
        LibraryBookIsbn bookIsbn = req.getBookIsbn();
        String studentId = req.getStudentId();
        User user = users.get(studentId);

        if (readRoom.containsUser(studentId)) {
            PRINTER.reject(req);
        }
        else if ((bookIsbn.getType() == LibraryBookIsbn.Type.A && user.getCredit() < 40) ||
            user.getCredit() == 0) {
            PRINTER.reject(req);
        }
        else {
            LibraryBookId id = bookShelf.removeBook(bookIsbn);
            if (id != null) {
                books.get(id).setLibraryBookState(LibraryBookState.READING_ROOM);
                books.get(id).addLibraryTrace(new LibraryTrace(req.getDate(),
                    LibraryBookState.BOOKSHELF, LibraryBookState.READING_ROOM));
                readRoom.addBook(studentId, id);
                hotBooks.add(bookIsbn);
                PRINTER.accept(req, id);
                return;
            }
            LibraryBookId hotId = hotBookShelf.removeBook(bookIsbn);
            if (hotId != null) {
                books.get(hotId).setLibraryBookState(LibraryBookState.READING_ROOM);
                books.get(hotId).addLibraryTrace(new LibraryTrace(req.getDate(),
                    LibraryBookState.HOT_BOOKSHELF, LibraryBookState.READING_ROOM));
                readRoom.addBook(studentId, hotId);
                hotBooks.add(bookIsbn);
                PRINTER.accept(req, hotId);
                return;
            }
            PRINTER.reject(req);
        }
    }

    private void restored(LibraryReqCmd req) {
        LibraryBookId id = req.getBookId();
        String studentId = req.getStudentId();

        books.get(id).setLibraryBookState(LibraryBookState.BORROW_RETURN_OFFICE);
        books.get(id).addLibraryTrace(new LibraryTrace(req.getDate(), LibraryBookState.READING_ROOM,
            LibraryBookState.BORROW_RETURN_OFFICE));
        readRoom.removeBook(studentId);
        borrowReturnOffice.addBook(id);
        users.get(studentId).addCredit(10);
        PRINTER.accept(req);
    }
}
