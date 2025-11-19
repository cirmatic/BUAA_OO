import copy
from datetime import datetime, timedelta

import compare

def add_one_day(date_dict):
    # 将年、月、日转换为整数
    year = int(date_dict['year'])
    month = int(date_dict['month'])
    day = int(date_dict['day'])

    # 辅助函数：获取某年某月的天数
    def get_month_days(y, m):
        if m in {1, 3, 5, 7, 8, 10, 12}:
            return 31
        elif m in {4, 6, 9, 11}:
            return 30
        elif m == 2:
            if (y % 4 == 0 and y % 100 != 0) or y % 400 == 0:
                return 29  # 闰年二月
            else:
                return 28  # 平年二月
        else:
            raise ValueError("Invalid month")

    # 获取当前月份的总天数
    max_days = get_month_days(year, month)

    # 判断是否需要跨月/跨年
    if day == max_days:
        new_day = 1
        if month == 12:
            new_month = 1
            new_year = year + 1
        else:
            new_month = month + 1
            new_year = year
    else:
        new_day = day + 1
        new_month = month
        new_year = year

    # 格式化日期字符串（补零）
    new_date_str = f"{new_year}-{new_month:02d}-{new_day:02d}"

    # 返回新日期字典
    return {
        "year": str(new_year),
        "month": f"{new_month:02d}",
        "day": f"{new_day:02d}",
        "original": new_date_str
    }

class Trace:
    def __init__(self, date, From, To):
        self.date = date
        self.From = From
        self.To = To

    def get_date(self):
        return self.date

    def get_from(self):
        return self.From

    def get_to(self):
        return self.To

class library:
    def __init__(self, books):
        self.books = copy.deepcopy(books) # {isbn : [copyIds]}
        self.traces = {} # {bookId : [traces]}

    def add_trace(self, bookId, trace):
        if bookId in self.traces:
            self.traces[bookId].append(trace)
        else:
            self.traces.update({bookId: [trace]})

    def compare_trace(self, bookId, sequence, date, From, To):
        if bookId in self.traces and len(self.traces[bookId]) >= sequence:
            trace = self.traces[bookId][sequence - 1]

            if not (trace.get_date() == date and trace.get_from() == From and trace.get_to() == To):
                print(f"library: {trace.get_date()} {trace.get_from()} {trace.get_to()}")
                print(f"book: {date} {From} {To}")
            return trace.get_date() == date and trace.get_from() == From and trace.get_to() == To
        print("no trace found")
        return False

class bs:
    def __init__(self, books, bs_type):
        self.books = copy.deepcopy(books) # {isbn : [copyIds]}
        self.type = bs_type

    def remove(self, date, isbn, id):
        error = []
        if isbn not in self.books or id[7:] not in self.books[isbn]:
            error.append(f"{date}: {self.type} remove book {id} when no book in {self.type}")
            print(f"isbn in books: {isbn in self.books} id in books: {id in self.books[isbn]}")
            print(id)
            print(self.books)
        else:
            self.books[isbn].remove(id[7:])
            if len(self.books[isbn]) == 0:
                self.books.pop(isbn)
        return error

    def add(self, isbn, id):
        if isbn not in self.books:
            self.books.update({isbn: [id[7:]]})
        else:
            self.books[isbn].append(id[7:])

    def hasBook(self, isbn):
        return isbn in self.books

    def get_books(self):
        return self.books

    def bs_checkHotBook(self, hotBooks):
        for isbn in self.books:
            if isbn in hotBooks:
                return True
        return False

    def hbs_checkHotBook(self, hotBooks):
        for isbn in self.books:
            if isbn not in hotBooks:
                return True
        return False

class bro:
    def __init__(self):
        self.books = {} # {isbn : [ids]}

    def add(self, isbn, id):
        if isbn in self.books:
            self.books[isbn].append(id)
        else:
            self.books.update({isbn: [id]})

    def remove(self, date, isbn, id):
        error = []
        if isbn not in self.books or id not in self.books[isbn]:
            error.append(f"{date}: move book{id} when no book in bro")
        else:
            self.books[isbn].remove(id)
            if len(self.books[isbn]) == 0:
                self.books.pop(isbn)
        return error

    def hasBook(self):
        return len(self.books) > 0

# 新增函数计算到期日期
def calculate_due_date(start_date_str, days):
    parsed = compare.parse_date(start_date_str)
    date = datetime(int(parsed['year']), int(parsed['month']), int(parsed['day']))
    due_date = date + timedelta(days=days)
    return due_date.strftime("%Y-%m-%d")

class ao:
    def __init__(self):
        self.books = {} # {studentId : id}
        self.times = {} # {id : date}

    def add(self, date, studentId, lib, id):
        error = []
        # 检查预约是否存在
        if studentId not in compare.order or compare.order[studentId] != id[:6]:
            error.append(f"{date}: book {id} not ordered by {studentId}")
            return error
        # 处理保留期限
        if lib == "OPEN":
            start_date = date
        elif lib == "CLOSE":
            parsed_date = compare.parse_date(date)
            new_date = add_one_day(parsed_date)
            start_date = new_date["original"]
        # 保存到达日期和到期日期（5天后）
        self.times[id] = {
            "arrive_date": date,
            "due_date": calculate_due_date(start_date, days=5)
        }
        self.books[studentId] = id


    def remove(self, date, studentId, id):
        error = []
        if studentId != None and (studentId not in self.books or self.books[studentId] != id):
            error.append(f"{date}: book{id} not be sent")
        else:
            due_date = None
            if id in self.times:
                due_date = datetime.strptime(self.times[id]["due_date"], "%Y-%m-%d")
            else:
                error.append(f"{date}: book{id} does not exist in ao")
            if studentId != None and due_date != None and (datetime.strptime(date, "%Y-%m-%d") > due_date):
                error.append(f"{date}: ordered book{id} is due")
            else:
                self.times.pop(id)
                std = None
                for student in self.books.keys():
                    if self.books[student] == id:
                        std = student
                self.books.pop(std)
        return error

    # 修改 ao 的 hasDueBook 方法
    def hasDueBook(self, current_date_str):
        current_date = datetime.strptime(current_date_str, "%Y-%m-%d")
        for id, dates in self.times.items():
            due_date = datetime.strptime(dates["due_date"], "%Y-%m-%d")
            if current_date > due_date:
                return True
        return False

    def containsBook(self, studentId, id):
        return studentId in self.books and id == self.books[studentId]

class user:
    def __init__(self, studentId):
        self.books = [] # ids
        self.studentId = studentId

    def add(self, id):
        self.books.append(id)

    def remove(self, date, id):
        error = []
        if id not in self.books:
            error.append(f"{date}: book{id} not exists")
        else:
            self.books.remove(id)
        return error

    def hasBook(self, id):
        return id in self.books

    def getBooks(self):
        return self.books

    def containsBookBC(self, isbn):
        if isbn.split('-')[0] == 'B':
            for book_id in self.books:
                if book_id.startswith('B-'):
                    return 1
        elif isbn.split('-')[0] == 'C':
            for book_id in self.books:
                if book_id.startswith(isbn):
                    return 2
        return 0

class rr:
    def __init__(self):
        self.readingBooks = {}

    def add(self, studentId, id, date):
        error = []
        if studentId in self.readingBooks:
            error.append(f"{date}: student {studentId} already read a book")
        self.readingBooks.update({studentId: id})
        return error

    def remove(self, date, isbn, id):
        error = []
        flag = False
        for studentId, bookId in self.readingBooks.items():
            if bookId == id:
                self.readingBooks.pop(studentId)
                flag = True
                break
        if not flag:
            error.append(f"{date}: book {id} not in readRoom")

        return error

    def containsStudent(self, studentId):
        return studentId in self.readingBooks

    def containsBook(self, studentId, id):
        return studentId in self.readingBooks and self.readingBooks[studentId] == id

    def hasRemainBook(self):
        return len(self.readingBooks) > 0

