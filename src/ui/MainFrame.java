package ui;

import core.SubnetCalculator;
import core.SubnetResult;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import network.NetworkDiagnostic;
import network.PortScanner;
import util.NetworkFormatter;

/**
 * Main Swing window for NetCalc and Diagnostic Suite.
 */
public class MainFrame extends JFrame {

    private final SubnetCalculator subnetCalculator = new SubnetCalculator();
    private final NetworkDiagnostic networkDiagnostic = new NetworkDiagnostic();
    private final PortScanner portScanner = new PortScanner();
    private final AtomicBoolean scanCancelFlag = new AtomicBoolean(false);

    public MainFrame() {
        super("NetCalc & Diagnostic Suite");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 560);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Subnet Calculator", buildSubnetTab());
        tabs.addTab("Host Diagnostic", buildDiagnosticTab());
        tabs.addTab("Port Scanner", buildPortScanTab());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildSubnetTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField cidrField = new JTextField("192.168.10.14/26", 20);
        JButton calcBtn = new JButton("Calculate");
        top.add(new JLabel("IPv4 CIDR:"));
        top.add(cidrField);
        top.add(calcBtn);

        JTextArea output = createOutputArea();
        calcBtn.addActionListener(e -> {
            try {
                SubnetResult result = subnetCalculator.calculate(cidrField.getText());
                output.setText(NetworkFormatter.formatSubnetSummary(result));
            } catch (IllegalArgumentException ex) {
                output.setText("Error: " + ex.getMessage());
            }
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildDiagnosticTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField hostField = new JTextField("example.com", 20);
        JTextField timeoutField = new JTextField("1500", 7);
        JButton runBtn = new JButton("Check Host");
        top.add(new JLabel("Host:"));
        top.add(hostField);
        top.add(new JLabel("Timeout (ms):"));
        top.add(timeoutField);
        top.add(runBtn);

        JTextArea output = createOutputArea();
        runBtn.addActionListener(e -> {
            runBtn.setEnabled(false);
            output.setText("Running diagnostic...");
            String host = hostField.getText();

            new SwingWorker<NetworkDiagnostic.DiagnosticReport, Void>() {
                @Override
                protected NetworkDiagnostic.DiagnosticReport doInBackground() {
                    int timeout = Integer.parseInt(timeoutField.getText().trim());
                    return networkDiagnostic.checkHost(host, timeout);
                }

                @Override
                protected void done() {
                    try {
                        NetworkDiagnostic.DiagnosticReport report = get();
                        output.setText(String.join(System.lineSeparator(),
                                "Host:        " + report.host(),
                                "Resolved:    " + report.resolved(),
                                "Reachable:   " + report.reachable(),
                                "Elapsed:     " + NetworkFormatter.formatDurationMs(report.elapsedMs()),
                                "Addresses:   " + report.resolvedAddresses(),
                                "Status:      " + report.statusMessage()
                        ));
                    } catch (Exception ex) {
                        output.setText("Error: " + ex.getMessage());
                    } finally {
                        runBtn.setEnabled(true);
                    }
                }
            }.execute();
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildPortScanTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField hostField = new JTextField("127.0.0.1", 14);
        JTextField startField = new JTextField("1", 6);
        JTextField endField = new JTextField("1024", 6);
        JButton scanBtn = new JButton("Scan TCP");
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setEnabled(false);

        top.add(new JLabel("Host:"));
        top.add(hostField);
        top.add(new JLabel("Start:"));
        top.add(startField);
        top.add(new JLabel("End:"));
        top.add(endField);
        top.add(scanBtn);
        top.add(cancelBtn);

        JTextArea output = createOutputArea();
        scanBtn.addActionListener(e -> {
            scanBtn.setEnabled(false);
            cancelBtn.setEnabled(true);
            scanCancelFlag.set(false);
            output.setText("Scanning TCP ports..." + System.lineSeparator());

            String host = hostField.getText();
            int startPort = Integer.parseInt(startField.getText().trim());
            int endPort = Integer.parseInt(endField.getText().trim());

            new SwingWorker<List<PortScanner.ScanResult>, String>() {
                @Override
                protected List<PortScanner.ScanResult> doInBackground() {
                    return portScanner.scanRange(
                            host,
                            startPort,
                            endPort,
                            300,
                            32,
                            scanCancelFlag,
                            result -> {
                                if (result.open()) {
                                    publish("OPEN " + result.port() + " (" + NetworkFormatter.formatDurationMs(result.elapsedMs()) + ")");
                                }
                            }
                    );
                }

                @Override
                protected void process(List<String> chunks) {
                    for (String line : chunks) {
                        output.append(line + System.lineSeparator());
                    }
                }

                @Override
                protected void done() {
                    try {
                        List<PortScanner.ScanResult> openPorts = get();
                        output.append(System.lineSeparator() + "Scan finished. Open ports: " + openPorts.size());
                    } catch (Exception ex) {
                        output.append(System.lineSeparator() + "Error: " + ex.getMessage());
                    } finally {
                        scanBtn.setEnabled(true);
                        cancelBtn.setEnabled(false);
                    }
                }
            }.execute();
        });

        cancelBtn.addActionListener(e -> scanCancelFlag.set(true));

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        return panel;
    }

    private JTextArea createOutputArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        return area;
    }
}