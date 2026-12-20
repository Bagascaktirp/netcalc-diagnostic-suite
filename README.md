# NetCalc & Diagnostic Suite

Java Swing desktop utility for IPv4 CIDR subnet calculation, host diagnostics, and multi-threaded TCP port scanning.

## Structure
- `src/core`: `SubnetResult`, `SubnetCalculator`
- `src/network`: `NetworkDiagnostic`, `PortScanner`
- `src/util`: `NetworkFormatter`
- `src/ui`: `MainFrame`
- `src/Main.java`: Entry point

## Running the App

### Windows (Script / Double-Click)
Run `run.bat` from the project root (or double-click it in File Explorer).

### Manual (PowerShell / Terminal)
javac -d out src\Main.java src\ui\MainFrame.java src\core\*.java src\network\*.java src\util\*.java
java -cp out Main