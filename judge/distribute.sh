#!/bin/bash
# 读取版本号
sed -n '1p' judge.py

base_dir="/home/cirmatic/BUAA/OO/Unit2/hack"

files=("judge.py" "compare.py" "generate.py")
target=("天玑星" "天权星" "天枢星")
jars=()
for j in "${!target[@]}"; do
    full_path="${base_dir}/${target[$j]}/judge"
    jar_path="${base_dir}/${target[$j]}/out/artifacts/_jar/${target[$j]}.jar"
    mkdir -p "$full_path"
    cp -v "${jar_path}" "$full_path/code.jar"
    for i in "${!files[@]}"; do
        cp -v "${files[$i]}" "$full_path/"
    done
done

for i in "${!files[@]}"; do
	cp -v "${files[$i]}" "/home/cirmatic/BUAA/OO/Unit2/judge2/"
done
