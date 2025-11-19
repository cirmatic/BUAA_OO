import random

def space():
    spaceStr = ""
    times = random.randint(0, 2)
    while (times):
        if (random.randint(0, 1)):
            spaceStr += " "
        else :
            spaceStr += "\t"
        times -= 1
    return spaceStr

def genExpr(exprNum, paras, isDefine, depth):
    termNum = random.randint(1, 2)
    expr = ""
    if (random.randint(0, 1)):
        expr += "+"
    else :
        expr += "-"

    expr += space()

    while (exprNum):
        expr += genTerm(termNum, paras, isDefine, depth)
        expr += space()
        exprNum -= 1

    return expr

def genTerm(termNum, paras, isDefine, depth):
    term = ""
    if (random.randint(0, 1)):
        term += "+"
    else :
        term += "-"
    
    term += space()

    while (termNum):
        term += genFactor(paras, isDefine, depth)
        term += space()
        term += "*"
        termNum -= 1

    return term + genFactor(paras, isDefine, depth)

def genFactor(paras, isDefine, depth):
    '''number power subExpr tri func'''

    factor = ""

    kind = random.randint(0, 6)

    if (kind == 0):
        factor += genNumber()
    elif (kind == 1):
        factor += genPower(isDefine)
    elif ((kind == 2 or kind == 5) and depth > 0):
        factor += genTri(paras, isDefine, depth-1)
    elif (kind == 3 and depth> 0):
        factor += genSubExpr(paras, isDefine, depth-1)
    elif ((kind == 4) and depth > 0 and isDefine == 0 and len(paras) > 0):
        factor += genFunc(paras, isDefine, depth-1)
    elif (kind == 6 and depth > 0 and isDefine == 0) :
        factor += genDerive(paras, isDefine, depth-1)
    elif (random.randint(0, 1)):
        factor += genNumber()
    else: 
        factor += genPower(isDefine)
    return factor

def genSubExpr(paras, isDefine, depth):
    exprNum = random.randint(1, 2)
    factor = ""
    factor += "("
    factor += genExpr(exprNum=exprNum, paras=paras, isDefine=isDefine, depth=depth)
    factor += ")"
    if (random.randint(0, 2) > 0):
        factor += "^"
        factor += space()
        factor += str(random.randint(0, 3))
    return factor

# 内部无空白符
def genNumber():
    number = ""
    signal = random.randint(0, 2)
    if (signal > 0):
        if (signal == 1):
            number += ""
        else :
            number += "+"
    else :
        number += "-"

    introZero = random.randint(0, 2)
    while (introZero):
        number += "0"
        introZero -= 1

    if (random.randint(0, 5) > 0):
        number += str(random.randint(1, 100)) 
    else:
        number += "0"
    return number

def genPower(isDefine):
    if (isDefine< 2):
        power = "x"
    elif (random.randint(0, 1)):
        power = "x"
    else :
        power = "y"

    power += space()

    if (random.randint(0, 3) > 0):
        power += "^"
        power += space()
        zero = random.randint(0, 3)
        while (zero):
            power += "0"
            zero -= 1
        power += str(random.randint(0, 3))
    return power

def genTri(paras, isDefine, depth):
    tri = ""
    if (random.randint(0, 1)):
        tri += "sin"
    else :
        tri += "cos"  
    tri += space()
    tri += "("
    tri += space()
    tri += genFactor(paras, isDefine, depth)
    tri += space()
    tri += ")"
    if (random.randint(0, 5) > 0):
        tri += "^"
        tri += space()
        if (random.randint(0, 1)):
            tri += "+"
        zero = random.randint(0, 2)
        while (zero):
            tri += "0"
            zero -= 1
        tri += str(random.randint(0, 3))
    return tri

def defNormalFunc(funcNum):
    funcDefine = ""
    paras = {}

    if (random.randint(0, 1)) :
        funcName1 = "g"
    else :
        funcName1 = "h"
    if (random.randint(0, 1)) :
        paraNum1 = 1
    else :
        paraNum1 = 2

    funcDefine += normalFuncLine(funcName=funcName1, paraNum=paraNum1, paras=paras)
    paras.setdefault(funcName1, paraNum1)

    if (funcNum == 2) :
        if (funcName1 == "g"):
            funcName2 = "h"
        else:
            funcName2 = "g"
        if (random.randint(0, 1)):
            paraNum2 = 1
        else:
            paraNum2 = 2
        funcDefine += "\n" + normalFuncLine(funcName=funcName2, paraNum=paraNum2, paras=paras)
        paras.setdefault(funcName2, paraNum2)

    return funcDefine, paras

def normalFuncLine(funcName, paraNum, paras):
    # 第一个变量
    if (random.randint(0, 1)) :
        para1 = "x"
    else:
        para1 = "y"
    
    funcLine = funcName + "(" + para1

    if (paraNum == 2) :
        if (para1 == "x"):
            para2 = "y"
        else:
            para2 = "x"
        funcLine += "," + para2
    
    # isDefine in normal can be 0
    funcLine += ")" + space() + "=" + space() + genExpr(exprNum=2, paras=paras, isDefine=paraNum, depth=1)
    return funcLine

def defRecurFunc():
    paraNum = random.randint(1, 2)
    paras = {"f" : paraNum}

    funcDefine = recurFuncLine(1, paraNum) + "\n" + recurFuncLine(2, paraNum) + "\n" + recurFuncLine(0, paraNum)

    return funcDefine, paras

def recurFuncLine(lineNum, paraNum):
    if (lineNum == 1):
        func = "f{1}"
    elif (lineNum == 0):
        func = "f{0}"
    else:
        func = "f{n}"

    func += space()
    func += "("
    func += space()
    if (paraNum == 1):
        func += "x"
    else:
        func += "y"
        func += space()
        func += ","
        func += space()
        func += "x"
    func += space()
    func += ")"
    func += space() + "=" + space() 
    if (lineNum > 1):
        func += genNumber() + space() + "*" + space() + "f{n-1}(" + genFactor(paras={}, isDefine=paraNum, depth=2)
        if (paraNum == 2):
            func += "," + genFactor(paras={}, isDefine=paraNum, depth=1)
        func += ")" + space()
        if (random.randint(0, 1)):
            func += "+"
        else:
            func += "-"
        func += genNumber() + "*" + space() + "f{n-2}(" + genFactor(paras={}, isDefine=paraNum, depth=2)
        if (paraNum == 2):
            func += "," + genFactor(paras={}, isDefine=paraNum, depth=1)
        func += ")" + space()
        if (random.randint(0, 1)):
            func += "+" + space() + genExpr(exprNum=2, paras={}, isDefine=paraNum, depth=2)
    else:
        func += genExpr(exprNum=2, paras={}, isDefine=paraNum, depth=2)
    return func

def genFunc(paras, isDefine, depth):
    funcName, paraNum = random.choice(list(paras.items()))

    if (funcName == "f"):
        func = genRecurFunc(paras, paraNum, isDefine, depth)
    else:
        func = genNormalFunc(paras, funcName, paraNum, isDefine, depth)

    return func
    
def genNormalFunc(paras, funcName, paraNum, isDefine, depth):
    func = funcName + space() + "(" + space() + genFactor(paras, isDefine, depth)
    if (paraNum == 2) :
        func += "," + space() + genFactor(paras, isDefine, depth)
    func += ")"
    return func

def genRecurFunc(paras, paraNum, isDefine, depth):
    func = "f{" + str(random.randint(0, 3)) + "}"
    func += space()
    func += "("
    func += space()
    func += genFactor(paras=paras, isDefine=isDefine, depth=depth)
    if (paraNum == 2):
        func += ","
        func += space()
        func += genFactor(paras=paras, isDefine=isDefine, depth=depth)
    func += space()
    func += ")"
    return func

def genDerive(paras, isDefine, depth):
    dx = "dx(" + genExpr(exprNum=2, paras=paras, isDefine=isDefine, depth=depth) + ")"
    return dx

def genData(length, mode):
    data = []
    line = ""
    paras = {}
    exprNum = length
    isDefine = 0
    depth = 3

    if (mode == "1") :
        genType = 1
    else :
        genType = 2

    if (genType == 1):
        data.append("0")
        data.append("0")
        data.append(genExpr(exprNum=random.randint(3, 5), paras=paras, isDefine=0, depth=3))
        line += data[0] + "\n" + data[1] + "\n" + data[2] + "\n"
    else:
        # 产生自定义函数
        normalFuncNum = random.randint(0 ,2)

        data.append(str(normalFuncNum))
        if (normalFuncNum > 0) :
            normalFunStr, paras1 = defNormalFunc(normalFuncNum)
            data.append(normalFunStr)
            paras.update(paras1)
        
        # 产生递归函数
        recurFuncNum = random.randint(0, 1)
        data.append(str(recurFuncNum))
        
        if (recurFuncNum > 0):
            recurFuncStr, para2 = defRecurFunc()
            data.append(recurFuncStr)
            paras.update(para2)

        data.append(genExpr(exprNum, paras, isDefine, depth))
        for i in range(len(data)):
            line += data[i] + "\n"
    return data, line