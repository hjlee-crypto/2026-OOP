#!/bin/bash
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java') && java -Dfile.encoding=UTF-8 -cp out cinema.ui.gui.GuiApp
