#!/bin/sh
set -eu

# shのあるcurrent directryに移動
cd "$(dirname "$0")"

echo "Compiling..."

# 出力ディレクトリの作成
mkdir -p out

# Javaファイル一覧の作成
find src -name "*.java" > out/sources.txt

# コンパイル
javac -encoding UTF-8 -d out @out/sources.txt

# JARの作成
jar --create \
    --file Sugoroku.jar \
    --main-class Sugoroku \
    -C out .

echo "Build completed."
