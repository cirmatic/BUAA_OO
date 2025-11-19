import re

from sympy.printing.aesaracode import global_cache

import things

# 全局变量 在一轮交互中不清空
open_close_time = 0

order = {} # {studentId : isbn}
borrowed = {}  # studentId: bookIds
ordered = {}  # studentId： bookId

library_state = 0
reading = {} # {student : id}
hotBooks = [] # isbns

date_pattern = re.compile(r'(\d{4})-(\d{2})-(\d{2})')
move_pattern = re.compile(
    r'^\[(\d{4}-\d{2}-\d{2})\]'  # 日期
    r' move (\w+-\w+-\w+)'  # 书籍标识
    r' from (.+?)'  # 起点
    r' to (.+?)'  # 终点
    r'(?: for (\d+))?$'  # 可选学号
)
trace_header_pattern = r'^\[(\d{4}-\d{2}-\d{2})\] (\w+-\w+-\w+) moving trace: (\d+)$'

def is_natural_number(s):
    return re.fullmatch(r'^(0|[1-9]\d*)$', s) is not None

def parse_move_log(log: str) -> dict:
    """解析图书移动日志"""
    match = move_pattern.match(log.strip('"'))
    if not match:
        return None

    date, book_id, from_loc, to_loc, student_id = match.groups()

    return {
        "date": date,
        "book_id": book_id,
        "from": from_loc,
        "to": to_loc,
        "student_id": student_id  # 终点为预约处时才有值
    }

def parse_date(date_str: str) -> dict:
    """解析日期字符串并返回结构化数据"""
    match = date_pattern.fullmatch(date_str)
    if not match:
        return None

    year, month, day = match.groups()
    return {
        "year": year,
        "month": month,
        "day": day,
        "original": date_str  # 保留原始字符串
    }

def is_valid_trace(line: str) -> bool:
    """验证是否符合带行数声明的头部格式"""
    return re.fullmatch(trace_header_pattern, line) is not None

def parse_trace_header(line: str) -> dict:
    match = re.fullmatch(trace_header_pattern, line)
    if not match:
        return None

    date, id, line_number = match.groups()
    return {
        "date": date,
        "id": id,
        "line_number": line_number
    }

def parse_trace_line(line: str) -> dict:
    """解析单条转移记录"""
    trace_pattern = r'^(\d+) \[(\d{4}-\d{2}-\d{2})\] from (.+) to (.+)$'
    match = re.fullmatch(trace_pattern, line)
    if not match:
        return None

    return {
        "sequence": match.group(1),
        "date": match.group(2),
        "from": match.group(3),
        "to": match.group(4)
    }

def parse_common_line(line: str) -> dict:
    """解析单条转移记录"""
    pattern = r'^\[(\d{4}-\d{2}-\d{2})\] \[(accept|reject)\] (\d+) (borrowed|ordered|returned|picked|read|restored) (\w+-\w+)(?:-(\w+))?$'
    match = re.fullmatch(pattern, line)
    if not match:
        return None

    return {
        "date": match.group(1),
        "result": match.group(2),
        "student_id": match.group(3),
        "operation": match.group(4),
        "isbn": match.group(5),
        "copyId": match.group(6)
    }

def clear_global_parm() -> None:
    order.clear()
    ordered.clear()
    borrowed.clear()

    hotBooks.clear()
    global library_state
    global open_close_time
    library_state = 0
    open_close_time = 0
    reading.clear()

def compare(output, map):
    global library_state
    global open_close_time
    errors = []
    line_num = len(output)
    i = 0
    date = None

    while i < line_num:
        line = output[i]
        if is_natural_number(line.strip()):
            open_close_time += 1
            library_state = 1 - library_state
            move_times = int(line.strip())
            for _ in range(move_times):
                i += 1
                line = output[i]
                groups = parse_move_log(line.strip())
                date = groups["date"]

                if groups["student_id"] is not None and groups["to"] == "ao" and groups["student_id"] not in order:
                    errors.append(f"{groups["date"]}: book {groups["book_id"]} move to ao without order")

                # 更新book trace
                map["library"].add_trace(groups["book_id"], things.Trace(groups["date"], groups["from"], groups["to"]))

                # 移书
                if groups["from"] == "ao":
                    # move book
                    errors.extend(map[groups["from"]].remove(date, groups["student_id"], groups["book_id"]))
                    # 清除order
                    stdId = None
                    for student in order.keys():
                        if order[student] == groups["book_id"]:
                            stdId = student
                    if stdId is not None:
                        order.pop(stdId)
                        ordered.pop(stdId)
                else:
                    # move book
                    errors.extend(map[groups["from"]].remove(date, groups["book_id"][:6], groups["book_id"]))

                if groups["to"] == "ao":
                    if open_close_time % 2 == 1:
                        lib = "OPEN"
                    else:
                        lib = "CLOSE"
                    # add book
                    map[groups["to"]].add(date, groups["student_id"], lib, groups["book_id"])

                    # 更新 order
                    ordered.update({groups["student_id"]: groups["book_id"]})
                    order.update({groups["student_id"]: groups["book_id"]})
                elif groups["to"] == "rr":
                    errors.append(map[groups['to']].add(groups['student_id'], groups['book_id'], date))
                else:
                    # add book
                    map[groups["to"]].add(groups["book_id"][:6], groups["book_id"])

            # 判断逾期书本和借还处书本和阅览室书本和热门书籍
            if open_close_time > 2 and open_close_time % 2 == 1:
                if map["bro"].hasBook():
                    errors.append(f"line{i+1}: bro has book after open")
                elif map["ao"].hasDueBook(date):
                    errors.append(f"line{i+1}: ao has due book after open")
                elif map['rr'].hasRemainBook():
                    errors.append(f"line{i + 1}: rr has book after open")
                elif map['bs'].bs_checkHotBook(hotBooks):
                    errors.append(f"line{i + 1}: bs has hot_book after open")
                elif map['hbs'].hbs_checkHotBook(hotBooks):
                    errors.append(f"line{i + 1}: hbs has normal_book after open")

                # 清空hotBooks
                hotBooks.clear()
            elif open_close_time >= 2 and open_close_time % 2 == 0:
                reading.clear()

        elif is_valid_trace(line.strip()):
            groups = parse_trace_header(line.strip())
            date = groups["date"]
            line_number = int(groups["line_number"])
            bookId = groups["id"]

            for _ in range(line_number):
                i += 1
                line = output[i]
                groups = parse_trace_line(line.strip())

                if not map["library"].compare_trace(bookId=bookId, sequence=int(groups["sequence"]), date=groups["date"], From=groups["from"], To=groups["to"]):
                    errors.append(f"{date}: book {bookId} does not match trace")

        else:
            groups = parse_common_line(line.strip())
            if groups == None:
                print(f"error: {line}")
            date = groups["date"]

            if groups["operation"] == "borrowed":
                if groups["result"] == "accept":
                    book_id = f"{groups["isbn"]}-{groups["copyId"]}"
                    # 检查是否为A类书
                    category = groups["isbn"].split('-')[0]
                    if category == 'A':
                        errors.append(f"{date}: {groups['student_id']} borrowed A book {groups['isbn']}")
                    # 检查BC类书限制
                    return_value = map['users'][groups["student_id"]].containsBookBC(groups["isbn"])
                    if return_value == 1:
                        errors.append(f"{date}: {groups['student_id']} already has a B book")
                    elif return_value == 2:
                        errors.append(f"{date}: {groups['student_id']} already has a {groups['book_id']} book")

                    # user 拥有该书籍
                    map["users"][groups["student_id"]].add(f"{groups['isbn']}-{groups['copyId']}")

                    # bs 不再拥有该书籍
                    if map['bs'].hasBook(groups["isbn"]):
                        errors.extend(map["bs"].remove(date, groups["isbn"], groups["isbn"]+"-"+groups["copyId"]))
                        # 更新book trace
                        map["library"].add_trace(book_id, things.Trace(groups["date"], "bs", "user"))
                    elif map['hbs'].hasBook(groups['isbn']):
                        errors.extend(map["hbs"].remove(date, groups["isbn"], groups["isbn"] + "-" + groups["copyId"]))
                        # 更新book trace
                        map["library"].add_trace(book_id, things.Trace(groups["date"], "hbs", "user"))
                    else:
                        errors.append(f"{date}: bs and hbs has not book {book_id}")

                    # hotBooks 添加书籍
                    hotBooks.append(groups['isbn'])

                    # borrowed 添加信息
                    if groups["student_id"] in borrowed:
                        borrowed[groups["student_id"]].append(groups["isbn"]+"-"+groups["copyId"])
                    else:
                        borrowed.update({groups["student_id"]: [groups["isbn"]+"-"+groups["copyId"]]})
                # TODO: reject
                elif groups["result"] == "reject":
                    category = groups["isbn"].split('-')[0]
                    if category != 'A' and (map['users'][groups["student_id"]].containsBookBC(groups["isbn"]) == 0):
                        if map["bs"].hasBook(groups["isbn"]):
                            errors.append(f"{date}: bs has book {groups['isbn']} but reject borrowed")
                        elif map["hbs"].hasBook(groups["isbn"]):
                            errors.append(f"{date}: hbs has book {groups['isbn']} but reject borrowed")

            elif groups["operation"] == "ordered":
                category = groups["isbn"].split('-')[0]
                if groups["result"] == "accept":
                    # 检查是否为A类书
                    if category == 'A':
                        errors.append(f"{date}: {groups['student_id']} cannot order A book")
                    # 检查BC类书限制
                    return_value = map['users'][groups["student_id"]].containsBookBC(groups["isbn"])
                    if return_value == 1:
                        errors.append(f"{date}: {groups['student_id']} already has a B book")
                    elif return_value == 2:
                        errors.append(f"{date}: {groups['student_id']} already has a {groups['book_id']} book")

                    # 更新 order. 如果student已经有order则报错
                    if groups["student_id"] in order:
                        errors.append(f"{date}: {groups['student_id']} has existing order")
                    else:
                        order.update({groups["student_id"]: groups["isbn"]})
                ## TODO: rejected
                elif groups["result"] == "reject":
                    if category != 'A' and map["users"][groups["student_id"]].containsBookBC(groups["isbn"]) == 0 \
                        and groups["student_id"] not in order:
                        errors.append(f"{date}: student {groups['student_id']} valid "
                              f"to order book {groups['isbn']} but reject")

            elif groups["operation"] == "returned":
                book_id = f"{groups['isbn']}-{groups['copyId']}"

                if groups["result"] == "accept":
                    # 精确检查用户是否持有该书
                    if not map["users"][groups["student_id"]].hasBook(book_id):
                        errors.append(f"{date}: {groups['student_id']} returned unowned {book_id}")
                    else:
                        # 用户不再持有书
                        errors.extend(map["users"][groups["student_id"]].remove(date, book_id))
                        # 书架存放书
                        map["bro"].add(groups["isbn"], book_id)

                        # 更新book trace
                        map["library"].add_trace(book_id, things.Trace(groups["date"], "user", "bro"))

                        # borrowed不再有该书信息
                        if groups["student_id"] in borrowed and book_id in borrowed[groups["student_id"]]:
                            borrowed[groups["student_id"]].remove(book_id)
                            if len(borrowed[groups["student_id"]]) == 0:
                                borrowed.pop(groups["student_id"])

                elif groups["result"] == "reject":
                    errors.append(f"{date}: reject student {groups["student_id"]} return book {book_id}")

            elif groups["operation"] == "picked":
                if groups["result"] == "accept":
                    # 清除预约记录
                    student_id = groups["student_id"]
                    if student_id in order:
                        order.pop(student_id)
                    if student_id in ordered:
                        ordered.pop(student_id)

                    # 验证副本是否存在
                    book_id = f"{groups['isbn']}-{groups['copyId']}"
                    if not map['ao'].containsBook(groups['student_id'], book_id):
                        # print(f"student_id: {student_id} book_id: {book_id}")
                        errors.append(f"{date}: picked book {book_id} not reserved for {student_id}")

                    # 验证取书后是否满足书籍持有要求
                    category = groups["isbn"].split('-')[0]
                    if category == 'A':
                        errors.append(f"{date}: A book cannot be picked")
                    return_value = map["users"][groups["student_id"]].containsBookBC(groups["isbn"])
                    if return_value == 1:
                        errors.append(f"{date}: student {groups["student_id"]} already has B book, cannot picked")
                    elif return_value == 2:
                        errors.append(f"{date}: student {groups["student_id"]} already has book {groups['isbn']}, cannot picked")

                    # ao 不再拥有该书籍
                    errors.extend(map["ao"].remove(date, student_id, book_id))
                    # user 拥有该书籍
                    map["users"][groups["student_id"]].add(book_id)

                    # 更新book trace
                    map["library"].add_trace(book_id, things.Trace(groups["date"], "ao", "user"))
                ## TODO: rejected
                elif groups["result"] == "reject":
                    # 验证副本是否存在
                    book_id = f"{groups['isbn']}-{groups['copyId']}"
                    category = groups["isbn"].split('-')[0]

                    if map['ao'].containsBook(groups['student_id'], book_id) and category != 'A' \
                            and map["users"][groups["student_id"]].containsBookBC(groups["isbn"]) == 0:
                        errors.append(f"{date}: student {groups['student_id']} "
                              f"picked book {book_id} was wrongly rejected")

            elif groups["operation"] == "read":
                if groups["result"] == "accept":
                    book_id = f"{groups['isbn']}-{groups['copyId']}"

                    # rr添加书籍
                    errors.extend(map['rr'].add(groups['student_id'], book_id, date))

                    if map['bs'].hasBook(groups['isbn']):
                        # bs移除书籍
                        errors.extend(map['bs'].remove(date, groups['isbn'], book_id))
                        # 更新trace
                        map['library'].add_trace(book_id, things.Trace(groups["date"], "bs", "rr"))
                    elif map['hbs'].hasBook(groups['isbn']):
                        # hbs移除书籍
                        errors.extend(map['hbs'].remove(date, groups['isbn'], book_id))
                        # 更新trace
                        map['library'].add_trace(book_id, things.Trace(groups["date"], "hbs", "rr"))

                    # 记录hotBooks
                    hotBooks.append(groups["isbn"])

                    # reading 增加
                    reading.update({groups['student_id']: book_id})

                elif groups["result"] == "reject":
                    book_id = f"{groups['isbn']}-{groups['copyId']}"

                    if (not map['rr'].containsStudent(groups['student_id'])) and \
                        (map['bs'].hasBook(groups['isbn']) or map['hbs'].hasBook(groups['isbn'])):
                        errors.append(f"{date}: read request of student {groups['student_id']} "
                                      f"book {book_id} should not be rejected")

            elif groups["operation"] == "restored":
                if groups["result"] == "accept":
                    book_id = f"{groups['isbn']}-{groups['copyId']}"

                    # 检查rr是否有书
                    if not map['rr'].containsBook(groups['student_id'], book_id):
                        errors.append(f"{date}: book {book_id} not in readRoom")

                    # rr移除书籍
                    errors.extend(map['rr'].remove(date, groups['isbn'], book_id))

                    # 归还bro
                    map['bro'].add(groups["isbn"], book_id)

                    # 添加trace
                    map['library'].add_trace(book_id, things.Trace(date, 'rr', 'bro'))

                    # reading减少
                    if groups["student_id"] in reading:
                        reading.pop(groups['student_id'])

                elif groups["result"] == "reject":
                    errors.append(f"{date}: restored of student {groups['student_id']} was rejected")

        i += 1

    WA = False
    if len(errors) > 0:
        WA = True
        for error in errors:
            print(error)
    # print(f"compare date: {date}")
    # print(f"compare: {reading}")
    return map, WA, borrowed, ordered, reading, date, library_state
