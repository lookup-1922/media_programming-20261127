#!/bin/sh
set -eu

# shのあるcurrent directryに移動
cd "$(dirname "$0")"

# jarを実行
java -jar Sugoroku.jar
