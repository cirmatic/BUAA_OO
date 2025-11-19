import copy
import random
from datetime import datetime, timedelta

def generate_sorted_random(n, min_val=1, max_val=1000):
    """生成 n 个不重复的随机正整数并排序"""
    if max_val - min_val < n:
        raise ValueError("范围太小，无法生成足够的唯一随机数")
    numbers = random.sample(range(min_val, max_val + 1), n)
    numbers.sort()
    return numbers

class LibraryDataGenerator:
    def __init__(self):
        self.books = {}  # 存储ISBN到副本数的映射
        self.operations = []
        self.current_date = None
        self.students = [] # studentId

    def generate_date_sequence(self, days=7, date=None):
        """生成日期序列"""
        if date is None:
            start_date = datetime(2025, 1, 1)
        else:
            start_date = datetime(int(date[:4]), int(date[5:7]), int(date[8:]))
        day_interval = generate_sorted_random(days, 1, 20)
        return [start_date + timedelta(days=i) for i in day_interval]

    def new_day(self, date):
        """初始化新的一天"""
        self.operations.append(f'[{self.current_date}] OPEN')

    def end_day(self, date):
        """结束当前天"""
        self.operations.append(f'[{self.current_date}] CLOSE')

    def get_next_date(self, date):
        if date is None:
            next_date = datetime(2025, random.randint(1, 3), random.randint(1, 28))
        else:
            next_date = datetime(int(date[:4]), int(date[5:7]), int(date[8:])) + timedelta(days=random.randint(1, 10))
        return next_date

    def generate_operations(self, borrowed=None, ordered=None, reading=None, date=None, library_state=0):
        """生成操作记录"""
        local_borrowed = copy.deepcopy(borrowed)
        local_ordered = copy.deepcopy(ordered)
        local_reading = copy.deepcopy(reading)

        if local_ordered and local_borrowed and local_reading:
            op_types = [
                ("borrowed", 2),
                ("returned", 2),
                ("ordered", 2),
                ("picked", 2),
                ("queried", 1),

                ("read", 3),
            ]
        else:
            op_types = [
                ("borrowed", 3),
                ("ordered", 2),
                ("queried", 1),

                ("read", 3)
            ]

        if library_state == 1: # 图书馆目前开馆，可以restored
            op_types.append(("restored", 3))

        if library_state == 0: # 当前闭馆，日期为当前日期+random
            next_date = self.get_next_date(date=date)
            self.current_date = next_date.strftime("%Y-%m-%d")
            self.new_day(next_date)
        else:
            # print(f"stat = 1: {date}")
            self.current_date = datetime(int(date[:4]), int(date[5:7]), int(date[8:])).strftime("%Y-%m-%d")

        # 生成当日操作（3-8个）
        for _ in range(random.randint(3, 6)):
            # 随机选择操作类型
            op = random.choices(
                [t[0] for t in op_types],
                weights=[t[1] for t in op_types]
            )[0]
            # 生成随机学号
            student_id = f"{random.randint(2000000, 2023999)}"
            # 选择随机图书
            isbn = random.choice(list(self.books.keys()))

            while (op == "picked" and len(local_ordered) == 0) or (op == "returned" and len(local_borrowed) == 0) \
                    or (op == "restored" and len(local_reading) == 0):
                op = random.choices(
                    [t[0] for t in op_types],
                    weights=[t[1] for t in op_types]
                )[0]

            # 构建操作字符串
            if op in ["borrowed", "ordered", "picked", "read"]:
                # 不带副本号
                if op == "picked":
                    student_id = random.sample(list(local_ordered.keys()), 1)[0]
                    formatted_isbn = local_ordered[student_id]
                    local_ordered.pop(student_id)
                else:
                    formatted_isbn = isbn  # 使用不带副本号的格式
            else:
                # 生成带副本号的格式
                if op == "returned":
                    student_id = random.sample(list(local_borrowed.keys()), 1)[0]
                    formatted_isbn = random.sample(local_borrowed[student_id], 1)[0]
                    local_borrowed[student_id].remove(formatted_isbn)
                    if len(local_borrowed[student_id]) == 0:
                        local_borrowed.pop(student_id)
                elif op == "restored":
                    student_id = random.sample(list(local_reading.keys()), 1)[0]
                    formatted_isbn = reading[student_id]
                    local_reading.pop(student_id)
                else:
                    formatted_isbn = f"{isbn}-{random.randint(1, len(self.books[isbn])):02d}"

            self.operations.append(
                f'[{self.current_date}] {student_id} {op} {formatted_isbn}'
            )
            if student_id not in self.students:
                self.students.append(student_id)

        if library_state == 1:  # 当前开馆，日期不变
            self.end_day(date)

    def output(self):
        """输出完整数据"""
        # 输出图书信息
        data = []
        for op in self.operations:
            data.append(op)
        return data

    def get_students(self):
        return self.students

    def set_books(self, books):
        self.books = books

def gen(books, borrowed=None, ordered=None, reading = None, date=None, library_state=0):
    generator = LibraryDataGenerator()
    generator.set_books(books)
    generator.generate_operations(borrowed, ordered, reading, date, library_state)
    # print(f"reading: {reading}")
    return generator.output(), generator.get_students()


# if __name__ == "__main__":
#     # 生成3种图书
#     generator = LibraryDataGenerator()
#     generator.generate_books(3)
#     generator.generate_operations()
#     generator.output()