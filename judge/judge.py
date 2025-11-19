'''版本: 3.9'''
print("版本: 3.9")

import generate as gen
from tqdm import tqdm
import subprocess
import time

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

else:
    # 获取测试次数
    times = int(input("输入测试次数:"))
    timeout = 30
    node_number = 100
    if type == "test":
        node_number = 300
    elif type == "hack":
        node_number = 100

    # 开始测试
    WA = False
    errorLine = []
    errorCommand = []

    time_my = 0
    time_other = 0
    start_time = 0
    end_time = 0
    my_ave_time = 0
    other_ave_time = 0

    inputLine = ""
    myOutputList = []
    otherOutputList = []
    stdout_my = []
    stdout_other = []
    data = []
    for i in tqdm(range(times)) :
        inputLine = ""

        data, ln = gen.genData(type, node_number)

        # 将data连接为输入数据
        for j in range(len(data)):
            inputLine += data[j] + "\n"

        # with open("stdin", "w") as f:
        #     for j in range(len(data)):
        #         print(data[j], file=f)

        pro = subprocess.Popen(["java", "-jar", "my.jar"], stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                               stderr=subprocess.PIPE, text=True)
        try:
            start_time = time.time()
            stdout_my, stderr_my = pro.communicate(input=inputLine, timeout=timeout)
            end_time = time.time()
            time_my += end_time - start_time

            # with open("stdout_my", "w") as f:
            #     print(stdout_my, file=f)
            myOutputList = [line for line in stdout_my.split('\n') if line]
        except subprocess.TimeoutExpired:
            pro.kill()
            print(f"my programme timeout")
            WA = True

        pro = subprocess.Popen(["java", "-jar", "other.jar"], stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                               stderr=subprocess.PIPE, text=True)
        try:
            start_time = time.time()
            stdout_other, stderr_my = pro.communicate(input=inputLine, timeout=timeout)
            end_time = time.time()
            time_other += end_time - start_time

            # with open("stdout_other", "w") as f:
            #     print(stdout_other, file=f)
            otherOutputList = [line for line in stdout_other.split('\n') if line]
        except subprocess.TimeoutExpired:
            pro.kill()
            print(f"other programme timeout")
            WA = True

        my_ave_time = time_my / (i + 1)
        other_ave_time = time_other / (i + 1)

        if WA:
            break

        if len(myOutputList) != len(otherOutputList):
            print("number of lines differs")
            WA = True
        else:
            for k in range(len(myOutputList)) :
                if myOutputList[k] != otherOutputList[k]:
                    if ln and k != 0:
                        errorCommand.append((data[k + node_number + 2]))
                    else:
                        errorCommand.append(data[k])
                    errorLine.append(k + 1)
                    WA = True
        if WA:
            break

    print(f"my_ave_time: {my_ave_time}      other_ave_time: {other_ave_time}")

    with open("stdin", "w") as f:
        for j in range(len(data)):
            print(data[j], file=f)

    with open("stdout_my", "w") as f:
        print(stdout_my, file=f)

    with open("stdout_other", "w") as f:
        print(stdout_other, file=f)

    # 输出结果
    if WA == True:
        with open("error lines", "w") as f:
            for k in range(len(errorLine)) :
                print(f"line {errorLine[k]} differs     command: {errorCommand[k]}")
                print(f"line {errorLine[k]} differs     command: {errorCommand[k]}", file=f)
        print("Wrong Answer")
    else:
        print("Accept All")

input("end running...")
