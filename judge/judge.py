'''版本: 3.9'''
import select

print("版本: 3.9")

import threading
import compare as cp
import generate as gen
from tqdm import tqdm
import subprocess
import time
import things
import random

lock = threading.Lock()
map_judge = {}
borrowed_judge = {}
ordered_judge = {}
date_judge = ""

reading_judge = {}
library_state_judge = 0

output = []
flag_lock = False
def reader_thread(process):
    """子线程不断读取子进程的 stdout 并打印/存储"""
    global output
    global flag_lock
    flag_lock = False
    while True:
        # 检测是否有数据可读（非阻塞）
        rlist, _, _ = select.select([process.stdout], [], [], 3)  # 超时1秒
        if not rlist:
            flag_lock = True
            print("out_wait")
            break  # 无数据可读时退出循环

        line = process.stdout.readline().rstrip('\n')
        # print(line)
        if not line:
            flag_lock = True
            print("out_line")
            break  # 输出流关闭时退出
        with lock:
            output.append(line.strip())

def send_input(process, s):
    """往子进程 stdin 写入一行并 flush"""
    process.stdin.write(s)
    process.stdin.flush()
    # with open("stdinjar", "a") as f:
    #     print(f"{s}", end="", file=f)

def generate_books(n):
    """自动生成n种不同的图书信息"""
    categories = ['A', 'B', 'C']
    used_sequences = {}  # 记录每个类别已使用的序列号
    books = {}

    for _ in range(n):
        # 选择随机类别
        category = random.choice(categories)
        categories.remove(category)

        # 生成唯一序列号
        while True:
            seq = f"{random.randint(0, 9999):04d}"
            if category not in used_sequences or seq not in used_sequences[category]:
                break

        # 记录已使用序列号
        if category not in used_sequences:
            used_sequences[category] = set()
        used_sequences[category].add(seq)

        # 生成副本数
        copies = random.randint(1, 10)
        isbn = f"{category}-{seq}"
        books.update({isbn: copies})
    bookId = {}
    for isbn, copies in books.items():
        bookId.update({isbn: []})
        for i in range(copies):
            bookId[isbn].append(f"{i+1:02d}")
    return bookId

# 开始运行
print("start running...")

if True:
    # 获取测试次数
    times = int(input("输入测试次数:"))
    # 开始测试
    WA = False
    stdin = []

    for i in tqdm(range(times)) :
        cp.clear_global_parm()

        # 生成初始数据
        users = {}
        books = generate_books(3)
        cmd, studentId = gen.gen(books, None, None, None, None, 0)

        data  = []
        data.append(str(len(books)))
        for key in books.keys():
            data.append(f"{key} {len(books[key])}")
        data.extend(cmd)

        # 更新 users
        for id in studentId:
            if id not in users:
                users.update({id : things.user(id)})

        # 初始化map
        map_judge = {"library": things.library(books), "bs": things.bs(books, "bs"), "hbs": things.bs({}, "hbs"), "ao": things.ao(), "users": users,
               "bro": things.bro(), "rr": things.rr()}

        # 启动子进程
        proc = subprocess.Popen(
            ["java", "-jar", "hw14.jar", ">", "file_out"],
            stdin=subprocess.PIPE,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True,  # Python3.7+，等同于 universal_newlines=True
            bufsize=1,  # 行缓冲
        )

        with open("stdin", "w") as f:
            pass
        with open("stdout", "w") as f:
            pass

        # --- 下面根据需要跟 Jar 交互 ---
        for i in range(4):
            # 启动读取线程
            stdin.extend(data)
            with open("stdin", "a") as f:
                for j in range(len(data)):
                    print(data[j], file=f)

            s = ""
            for line in data:
                s += line + '\n'

            t = threading.Thread(target=reader_thread, args=(proc,), daemon=True)
            t.start()

            # 给子进程传入输入
            send_input(proc, s)
            # 假设我们简单等待几秒，再发送下一轮
            time.sleep(1)
            while not flag_lock:
                time.sleep(0.1)

            # with lock:
            with lock:
                with open("stdout", "a") as f:
                    for line in output:
                        print(line, file=f)

                # print(date_judge)
                map_judge, WA, borrowed_judge, ordered_judge, reading_judge, date_judge, library_state_judge = cp.compare(output, map_judge)
                output.clear()

            data, studentId = gen.gen(books, borrowed_judge, ordered_judge, reading_judge, date_judge, library_state_judge)

            # 更新 users
            for id in studentId:
                if id not in map_judge["users"]:
                    map_judge["users"].update({id: things.user(id)})

        # 结束评测：关闭 stdin，等待进程退出
        proc.stdin.close()
        proc.wait()
        # with open("stdin", "w") as f:
        #     for j in range(len(stdin)):
        #         print(stdin[j], file=f)

    # with open("stdout_my", "w") as f:
    #     print(stdout_my, file=f)
    #
    # with open("stdout_other", "w") as f:
    #     print(stdout_other, file=f)
    #
    # # 输出结果
    # if WA == True:
    #     with open("error lines", "w") as f:
    #         for k in range(len(errorLine)) :
    #             print(f"line {errorLine[k]} differs     command: {errorCommand[k]}")
    #             print(f"line {errorLine[k]} differs     command: {errorCommand[k]}", file=f)
    #     print("Wrong Answer")
    # else:
    #     print("Accept All")

input("end running...")
