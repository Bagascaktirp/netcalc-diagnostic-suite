@echo off
javac -d out src\Main.java src\ui\MainFrame.java src\core\*.java src\network\*.java src\util\*.java
java -cp out Main