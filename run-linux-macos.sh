#!/bin/sh
mkdir -p out
javac -encoding UTF-8 -d out src/Main.java || exit 1
java -cp out Main
