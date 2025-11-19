import re
import sympy as sp
from sympy import trigsimp, symbols, parse_expr, expand_trig
from tqdm import tqdm
from sympy.abc import x, y  # 预定义常用符号
from sympy import lambdify
import numpy as np
from func_timeout  import func_timeout, FunctionTimedOut

# 若需要自定义符号（如多个变量）
my_symbols = {'x': x}  # 手动定义符号映射

def DX2diff(str, i):
    count = 1
    result = "diff("
    length = len(str)
    while (i < length and count > 0):
        if (str[i] == ')'):
            count = count - 1
            if (count == 0):
                break
            result += str[i]
        elif (str[i] == '('):
            count = count + 1
            result += str[i]
        elif (str[i] == 'd'):
            derivation, j = DX2diff(str, i+3)
            result += derivation
            i = j
        else:
            result += str[i]
        i = i + 1
    result += ",x)"
    return result, i

def replaceDX(str):
    i = 0
    result = ""
    length = len(str)
    while (i < length):
        if (str[i] == "d"):
            derivation, j = DX2diff(str, i+3)
            result += derivation
            i = j + 1
        else:
            result += str[i]
            i = i + 1
    return result
        
def compareExpr(expr_str1, expr_str2):
    """将字符串安全转换为 SymPy 表达式"""
    # 替换求导符号dx
    expr_str1 = replaceDX(expr_str1)
    expr_str2 = replaceDX(expr_str2)

    expr1 = trigsimp(parse_expr(expr_str1))
    expr2 = trigsimp(parse_expr(expr_str2))
    if (expr1.equals(expr2)):
        res = True
        return res, expr1, expr2
    else:
        res = False
        return res, expr1, expr2

def removeZeros(expr):
    # 处理前导零后跟非零数字的独立整数
    expr = re.sub(r'\b0+([1-9]\d*)\b', r'\1', expr)
    # 处理全零的独立整数
    expr = re.sub(r'\b0+\b', '0', expr)

    return expr

def numeric_check(diff_exprA, diff_exprB, variables, line, num_samples=10):
    # 生成数值计算函数
    fA = lambdify(variables, diff_exprA, modules='numpy')
    fB = lambdify(variables, diff_exprB, modules='numpy')
    for _ in range(num_samples):
        subs = {var: np.random.uniform(-10, 10) for var in variables}
        try:
            valA = fA(**subs)
            valB = fB(**subs)
            if np.abs(valA - valB) > 1e-9:
                return False
        except:
            print(f'\nattributeError: line:{line}')
            return True
    return True

def compareStr(input, inputLine, outputA, outputB, mode): 
    runTimes = len(input)
    i = 0
    hasError = False
    x = symbols('x')
    variables = ["x"]

    print("start comparing...")
    if (mode == "1"): 
        inputStr = [removeZeros(line.strip()).replace("^", "**") for line in input]
        outputAStr = [removeZeros(line.strip()).replace("^", "**") for line in outputA]
        for i in tqdm(range(runTimes)):
            inStr = inputStr[i]
            outAStr = outputAStr[i]

            with open("result.txt", "a") as f:
                try:
                    res, expr1, expr2 = func_timeout(7, compareExpr, args=(inStr, outAStr))
                    # res = numeric_check(outputAExpr, inputExpr, variables=variables, num_samples=100, line=i)
                    print(res, file=f)
                except FunctionTimedOut:
                    res = True
                    print("TLE", file=f)

            if (res == False):
                hasError = True
                print(f"\nline: {i+1} \ninput: {expr1}\n    A: {expr2}")
                with open("errorTestPoint.txt", "a") as f:
                    print(f'line: {i+1} \n{inputLine[i]}', file=f)
            i = i + 1

    else:
        outputAStr = [removeZeros(line.strip()).replace("^", "**") for line in outputA]
        outputBStr = [removeZeros(line.strip()).replace("^", "**") for line in outputB]
        for i in tqdm(range(runTimes)):
            outAStr = outputAStr[i]
            outBStr = outputBStr[i]

            with open("result.txt", "a") as f:
                try:
                    res, expr1, expr2 = func_timeout(3, compareExpr, args=(outAStr, outBStr))
                    # res = numeric_check(outputAExpr, outputBExpr, variables=variables, num_samples=100, line=i)
                    print(res, file=f)
                except FunctionTimedOut:
                    res = True
                    print("TLE", file=f)

            if (res == False):
                hasError = True
                print(f"\nline: {i+1} \nA: {expr1}\nB: {expr2}")
                with open("errorTestPoint.txt", "a") as f:
                    print(f'line: {i+1} \n{inputLine[i]}', file=f)
            i = i + 1

    if (hasError):
        print("WA!")
    else:
        print("AC!")



