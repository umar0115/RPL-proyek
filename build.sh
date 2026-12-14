#!/bin/bash
# Kompilasi dan jalankan aplikasi (butuh JDK 8+ dan lib/mysql-connector-j-*.jar).
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
echo "Kompilasi selesai. Menjalankan aplikasi..."
java -cp "out:lib/*" tokosembako.App
