#!/bin/bash
# 读取版本号
sed -n '1p' judge.py

base_dir="/home/cirmatic/BUAA/OO/Unit3/hack"

files=("judge.py" "compare.py" "generate.py" "Message.py")
target=("开阳星" "洞明星" "天枢星" "天璇星" "玉衡星" "天玑星" "天权星")
jars=()
for j in "${!target[@]}"; do
    full_path="${base_dir}/${target[$j]}/judge"
    jar_path="${base_dir}/${target[$j]}/out/artifacts/_jar/${target[$j]}.jar"
    mkdir -p "$full_path"
    cp -v "${jar_path}" "$full_path/other.jar"
    cp -v "/home/cirmatic/BUAA/OO/Unit3/hw11/out/artifacts/hw11_jar/hw11.jar" "$full_path/my.jar"
    for i in "${!files[@]}"; do
        cp -v "${files[$i]}" "$full_path/"
    done
done

cp -v "/home/cirmatic/BUAA/OO/Unit3/hw11/out/artifacts/hw11_jar/hw11.jar" "/home/cirmatic/BUAA/OO/Unit3/judge/my.jar"

cp -v "/home/cirmatic/BUAA/OO/Unit3/hw11/out/artifacts/hw11_jar/hw11.jar" "/home/cirmatic/BUAA/OO/Unit3/judge2/my.jar"

for i in "${!files[@]}"; do
	cp -v "${files[$i]}" "/home/cirmatic/BUAA/OO/Unit3/judge2/"
done

cp -v "/home/cirmatic/BUAA/OO/Unit3/hw11/out/artifacts/hw11_jar/hw11.jar" "/home/cirmatic/BUAA/OO/Unit3/judge_wrong/my.jar"

for i in "${!files[@]}"; do
	cp -v "${files[$i]}" "/home/cirmatic/BUAA/OO/Unit3/judge_wrong/"
done

cp -v "/home/cirmatic/BUAA/OO/Unit3/hw11/out/artifacts/hw11_jar/hw11.jar" "/home/cirmatic/BUAA/OO/Unit3/judge3/my.jar"

for i in "${!files[@]}"; do
	cp -v "${files[$i]}" "/home/cirmatic/BUAA/OO/Unit3/judge3/"
done


