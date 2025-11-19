import re
def removeZeros(expr):
    # 处理前导零后跟非零数字的独立整数
    expr = re.sub(r'\b0+([1-9]\d*)\b', r'\1', expr)
    # 处理全零的独立整数
    expr = re.sub(r'\b0+\b', '0', expr)

    expr = re.sub(r'[\t" "]', "", expr)
    return expr
    
with open("single.txt", "r") as f:
    expr = f.readlines()
with open("single.txt", "w") as f:
    for i in range(len(expr)):
        print(removeZeros(expr[i]), end="", file=f)