'''版本: 3.3'''
print("版本: 3.3")

import generate as gen
import compare as cmp
import random
from tqdm import tqdm
import subprocess

print("start running...")

isSelf = input("是否自定义测试数据(0为自定义, 1为随机): ")

if (isSelf == "0"):
    isJudge = input("选择对拍目标(0为sympy库, 1为B.jar): ")
    with open("single.txt", "r") as f:
        testPoint = f.readlines()

    forSympy = testPoint[-1].strip().replace("^", "**")
    forJava = ""
    for i in range(len(testPoint)):
        forJava += testPoint[i] 

    procA = subprocess.Popen("java -jar A.jar", stdin=subprocess.PIPE, stdout=subprocess.PIPE, text=True)
    javaAOut, _ = procA.communicate(input=forJava)
    javaAOut = javaAOut.replace("^", "**")

    if isJudge == "1":
        procB = subprocess.Popen("java -jar B.jar", stdin=subprocess.PIPE, stdout=subprocess.PIPE, text=True)
        javaBOut, _ = procB.communicate(input=forJava)
        javaBOut = javaBOut.replace("^", "**")

    if (isJudge == "0"):
        res, expr1, expr2 = cmp.compareExpr(forSympy, javaAOut)
        print(f"\n{res} \nsympy: {expr1} \njava: {expr2}")
    else :
        res, expr1, expr2 = cmp.compareExpr(javaAOut, javaBOut)
        print(f"\n{res} \nA: {expr1} \nB: {expr2}")
    exit()

with open("input.txt", "w", encoding="utf-8") as f:
    pass
with open("outputA.txt", "w", encoding="utf-8") as f:
    pass
with open("result.txt", "w", encoding="utf-8") as f:
    pass
with open("outputB.txt", "w", encoding="utf-8") as f:
    pass
with open("errorTestPoint.txt", "w", encoding="utf-8") as f:
    pass

runTimes = int(input("输入测评次数:"))
mode = input("输入模式(1与sympy对拍,不生成自定义函数; 2与B.jar对拍,生成自定义函数):")


length = random.randint(2, 3)

inputList = []
inputExpr = []
inputLine = []
print("generating data...")
for i in tqdm(range(runTimes)):
    data, line = gen.genData(length, mode)
    inputList.append(data)
    inputLine.append(line)
    inputExpr.append(data[-1])

with open("input.txt", "w") as f:
    for i in range(runTimes):
        print(inputLine[i], end="", file=f)

runJava = runTimes
timeout = 1
outputA = []
outputB = []
stderrA = ""
stderrB = ""

print("running jar...")
for i in tqdm(range(runJava)):
    inStr = inputLine[i]
    procA = subprocess.Popen("java -jar A.jar", stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
    try:
        outStrA, stderrA = procA.communicate(input=inStr, timeout=timeout)

        #if (stderrA != ""):
         #   print(f'{stderrA}')
          #  exit()

        outputA.append(outStrA)
    except subprocess.TimeoutExpired:
        procA.kill()
        outStrA = "114514\n"
        outputA.append(outStrA)
        outputB.append(outStrA)
        print(f"\njump input: {i}")
        continue 

    if (mode == "2"):
        procB = subprocess.Popen("java -jar B.jar", stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
        try:
            outStrB, stderrB = procB.communicate(input=inStr, timeout=timeout)

          #  if (stderrB != ""):
           #     print(f'{stderrB}')
            #    exit()

            outputB.append(outStrB)
        except subprocess.TimeoutExpired:
            procB.kill()
            outStrB = outputA[-1]
            outputB.append(outStrB)
            print(f"\njump input: {i}")

with open("outputA.txt", "w") as f:
    for i in range(runTimes):
        print(outputA[i], end="", file=f)

if (mode == "2"):
    with open("outputB.txt", "w") as f:
        for i in range(runTimes):
            print(outputB[i], end="", file=f)

cmp.compareStr(input=inputExpr, inputLine=inputLine, outputA=outputA, outputB=outputB, mode=mode)

end = input("运行结束")