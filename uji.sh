#!/bin/bash
# Menjalankan 30 kasus uji otomatis (tanpa MySQL; memakai DAO berbasis memori dan test/data/*.csv).
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out $(find src test -name '*.java')
java -cp out tokosembako.uji.UjiSistem
