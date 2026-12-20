# NetCalc & Diagnostic Suite

Java Swing desktop utility for IPv4 CIDR subnet calculation, host diagnostics, and multi-threaded TCP port scanning.

## Structure
- `src/core`: `SubnetResult`, `SubnetCalculator`
- `src/network`: `NetworkDiagnostic`, `PortScanner`
- `src/util`: `NetworkFormatter`
- `src/ui`: `MainFrame`
- `src/Main.java`: Entry point

## Build and Run
```powershell
javac -d out src/Main.java src/ui/MainFrame.java src/core/*.java src/network/*.java src/util/*.java
java -cp out Main