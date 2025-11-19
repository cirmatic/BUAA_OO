'''版本: 3.13'''
print("版本: 3.13")

import multiprocessing as mp
import compare as cp
import generate as gen
from tqdm import tqdm
import subprocess
import os
import re

pattern = re.compile(
    r'\[\s*(?P<time>\d+\.\d+)\]\s*'             # 时间戳，格式为小数，位于中括号内
    r'(?P<action>ARRIVE|OPEN|CLOSE|IN|OUT|RECEIVE|SCHE)-'          # 动作，后跟连字符
    r'(?P<param1>[^-]+)-'                            # 第一个参数
    r'(?P<param2>[^-]+)'                             # 第二个参数
    r'(?:-(?P<param3>[^-\n]+))?'                      # 第三个参数（可选，用于 IN/OUT 情况）
)

# 定义多进程目标函数
def worker(thread_id, q):
    subdir = "Info"
    subsubdir = f"thread{thread_id}"
    dir = os.path.join(subdir, subsubdir)
    os.makedirs(dir, exist_ok=True)

    data, passengers = gen.genData(type)

    inputLine = ""
    with open(os.path.join(dir, "stdin"), "w") as f:
        for i in range(len(data)):
            inputLine += data[i] + "\n"
            print(data[i], file=f)

    timeout = 70
    pro = subprocess.Popen(["java", "-jar", "code.jar"], stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                            stderr=subprocess.PIPE, text=True)
    try:
        stdout, stderr = pro.communicate(input=inputLine, timeout=timeout)

        with open(os.path.join(dir, "stdout"), "w") as f:
            print(stdout, file=f)
        outputList = [line for line in stdout.split('\n') if line]

        stop = cp.compare(passengers=passengers, output=outputList, thread_id=thread_id)
        if stop:
            print(f"errors occured in thread{thread_id}")
    except subprocess.TimeoutExpired:
        pro.kill()
        print(f"thread{thread_id} timeout")
        stop = True
        # stop = False
    q.put(stop)


def work_custom(stdtime, thread_id, q):
    base = "/home/cirmatic/BUAA/OO/Unit2/hack"
    stdout = ""
    # timeout = max(stdtime + 10, 1.15 * stdtime)
    timeout = 120
    # 读入输入数据
    with open("stdin", "r") as f:
        stdin = f.read()
    # pro = subprocess.Popen(["java", "-jar", f"{base}/{target}/judge/code.jar"], stdin=subprocess.PIPE, stdout=subprocess.PIPE,
    #                     stderr=subprocess.PIPE, text=True)
    pro = subprocess.Popen(["java", "-jar", "code.jar"], stdin=subprocess.PIPE,
                           stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
    try:
        stdout, stderr = pro.communicate(input=stdin)

        # os.makedirs(f"{target}", exist_ok=True)
        # with open(os.path.join(f"{target}", "stdout"), "w") as f:
        #     print(stdout, file=f)
        base = f"Single/thread{thread_id}"
        os.makedirs(base, exist_ok=True)
        with open(os.path.join(base, "stdout"), "w") as f:
            print(stdout, file=f)
        outLines = [line for line in stdout.split('\n') if line]
        m = pattern.match(outLines[-1])

        with open("stderr", "w") as f:
            pass
        with open("stderr", "a") as f:
            print(outLines[-1], file=f)
        if m:
            outdict = m.groupdict()
            if outdict['param1'] == 'ACCEPT':
                print(f"error occured in thread{thread_id}")
        else:
            print(f"no match: {outLines[-1]}")

    except subprocess.TimeoutExpired:
        pro.kill()
#        print(f"{target} timeout")
        print(f"thread{thread_id} timeout")

# 开始运行
print("start running...")

# 获取测试类型
type = input("测试类型(test or hack):")

while type != "test" and type != "hack" and type != "custom":
    print("非法类型")
    type = input("测试类型(test or hack):")

# 开始测试
if type == "custom":
    targets = ["开阳星", "天玑星", "天权星", "天枢星", "天璇星", "摇光星"]
    q = mp.Queue()
    stdtime = 0

    # 运行标准程序获取时间
    with open("stdin", "r") as f:
        stdin = f.read()
    pro = subprocess.Popen(["java", "-jar", "code.jar"], stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                        stderr=subprocess.PIPE, text=True)
    stdout, stderr = pro.communicate(input=stdin)
    with open("stdout", "w") as f:
        print(stdout, file=f)
    outLines = [line for line in stdout.split('\n') if line]

    # m = pattern.match(outLines[-1])
    # if m:
    #     outdict = m.groupdict()
    #     # 将时间戳转换为 float 类型
    #     outdict['time'] = float(outdict['time'])
    #     stdtime = outdict['time']
    # else:
    #     print(f"no match: {outLines[-1]}")

    # 多进程运行
    processs = [mp.Process(target=work_custom, args=(stdtime, j, q)) for j in range(50)]
    for p in processs:
        p.start()
    for p in processs:
        p.join()

else:
    # 获取测试次数
    times = int(input("输入测试次数:"))

    # 开始测试
    WA = False
    for i in tqdm(range(times)) :
        q = mp.Queue()
        processs = [mp.Process(target=worker, args=(j, q)) for j in range(50)]
        for p in processs:
            p.start()
        for p in processs:
            p.join()

        while not q.empty() :
            if q.get():
                WA = True
        q.close()
        if WA == True:
            break

    # 输出结果
    if WA == True:
        print("Wrong Answer")
    else:
        print("Accept All")

input("end running...")
