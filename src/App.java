import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;

public class App extends JFrame {
    private static final Color NAVY = new Color(19, 31, 51);
    private static final Color INK = new Color(31, 43, 61);
    private static final Color MUTED = new Color(112, 126, 145);
    private static final Color BLUE = new Color(49, 105, 235);
    private static final Color CANVAS = new Color(245, 247, 250);
    private static final Color LINE = new Color(226, 231, 238);

    private final List<File> screenshots = new ArrayList<File>();
    private final JPanel previewPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
    private final JTextArea listingText = new JTextArea(9, 36);
    private final JTextField askingPrice = new JTextField();
    private final JTextField typicalPrice = new JTextField();
    private final JTextField feedbackPercent = new JTextField();
    private final JTextField feedbackCount = new JTextField();
    private final JLabel imageCount = new JLabel("No screenshots added");
    private final JLabel ocrStatus = new JLabel("Images are processed on this computer.");
    private final JLabel verdictLabel = new JLabel("Waiting for listing details");
    private final JLabel scoreLabel = new JLabel("--");
    private final JPanel verdictCard = card();
    private final JPanel signalList = new JPanel();
    private final JButton analyzeButton = primaryButton("Check listing");
    private final JButton addImagesButton = primaryButton("+  Add screenshots");

    public App() {
        super("Listing Lens");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 720));
        setSize(1280, 850);
        setLocationRelativeTo(null);
        getContentPane().setBackground(CANVAS);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(buildSidebar(), BorderLayout.WEST);
        getContentPane().add(buildWorkspace(), BorderLayout.CENTER);
        analyzeButton.addActionListener(this::analyzeListing);
        addImagesButton.addActionListener(event -> chooseScreenshots());
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(28, 19, 20, 19));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("LISTING LENS");
        brand.setFont(new Font("SansSerif", Font.BOLD, 19));
        brand.setForeground(Color.WHITE);
        sidebar.add(brand);
        JLabel tagline = new JLabel("A smarter second look");
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tagline.setForeground(new Color(164, 180, 203));
        tagline.setBorder(BorderFactory.createEmptyBorder(6, 0, 34, 0));
        sidebar.add(tagline);

        sidebar.add(sidebarItem("01", "Review a listing", true));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(sidebarItem("02", "How it works", false));

        JPanel note = new JPanel();
        note.setBackground(new Color(31, 47, 71));
        note.setBorder(BorderFactory.createEmptyBorder(14, 13, 14, 13));
        note.setLayout(new BoxLayout(note, BoxLayout.Y_AXIS));
        JLabel noteTitle = new JLabel("PRIVATE BY DESIGN");
        noteTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
        noteTitle.setForeground(new Color(153, 183, 255));
        JLabel noteBody = new JLabel("<html>Screenshots stay on your<br>device. Nothing is uploaded.</html>");
        noteBody.setFont(new Font("SansSerif", Font.PLAIN, 12));
        noteBody.setForeground(new Color(214, 223, 236));
        noteBody.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        note.add(noteTitle);
        note.add(noteBody);
        note.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(note);
        return sidebar;
    }

    private JLabel sidebarItem(String number, String text, boolean selected) {
        JLabel item = new JLabel(number + "    " + text);
        item.setFont(new Font("SansSerif", selected ? Font.BOLD : Font.PLAIN, 13));
        item.setForeground(selected ? Color.WHITE : new Color(164, 180, 203));
        item.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 8));
        item.setOpaque(selected);
        if (selected) {
            item.setBackground(new Color(43, 62, 91));
        }
        return item;
    }

    private JScrollPane buildWorkspace() {
        JPanel workspace = new JPanel();
        workspace.setBackground(CANVAS);
        workspace.setBorder(BorderFactory.createEmptyBorder(30, 34, 28, 34));
        workspace.setLayout(new BoxLayout(workspace, BoxLayout.Y_AXIS));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        JLabel eyebrow = label("EBAY LISTING REVIEW", 10, new Color(71, 103, 158), Font.BOLD);
        JLabel title = label("Is this listing legit?", 28, INK, Font.BOLD);
        JLabel subtitle = label("Add listing screenshots and check for common warning signs.", 13, MUTED, Font.PLAIN);
        titleBlock.add(eyebrow);
        titleBlock.add(Box.createVerticalStrut(6));
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(6));
        titleBlock.add(subtitle);
        heading.add(titleBlock, BorderLayout.WEST);
        workspace.add(heading);

        JPanel uploadCard = card();
        uploadCard.setLayout(new BorderLayout(12, 10));
        uploadCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(17, 18, 15, 18)));
        JPanel uploadTop = new JPanel(new BorderLayout());
        uploadTop.setOpaque(false);
        JPanel uploadLabels = new JPanel();
        uploadLabels.setOpaque(false);
        uploadLabels.setLayout(new BoxLayout(uploadLabels, BoxLayout.Y_AXIS));
        uploadLabels.add(label("Listing screenshots", 15, INK, Font.BOLD));
        uploadLabels.add(Box.createVerticalStrut(4));
        uploadLabels.add(label("Upload one or more images. Add the listing text below if OCR is unavailable.", 12, MUTED, Font.PLAIN));
        uploadTop.add(uploadLabels, BorderLayout.WEST);
        uploadTop.add(addImagesButton, BorderLayout.EAST);
        uploadCard.add(uploadTop, BorderLayout.NORTH);

        previewPanel.setOpaque(false);
        previewPanel.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
        JScrollPane previews = new JScrollPane(previewPanel);
        previews.setBorder(BorderFactory.createEmptyBorder());
        previews.setOpaque(false);
        previews.getViewport().setOpaque(false);
        previews.setPreferredSize(new Dimension(100, 105));
        uploadCard.add(previews, BorderLayout.CENTER);

        JPanel uploadFoot = new JPanel(new BorderLayout());
        uploadFoot.setOpaque(false);
        imageCount.setFont(new Font("SansSerif", Font.BOLD, 11));
        imageCount.setForeground(INK);
        ocrStatus.setFont(new Font("SansSerif", Font.PLAIN, 11));
        ocrStatus.setForeground(MUTED);
        uploadFoot.add(imageCount, BorderLayout.WEST);
        uploadFoot.add(ocrStatus, BorderLayout.EAST);
        uploadCard.add(uploadFoot, BorderLayout.SOUTH);
        uploadCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
        workspace.add(uploadCard);
        workspace.add(Box.createVerticalStrut(16));

        JPanel columns = new JPanel(new java.awt.GridLayout(1, 2, 16, 0));
        columns.setOpaque(false);
        columns.setPreferredSize(new Dimension(900, 400));
        columns.setMinimumSize(new Dimension(700, 360));
        columns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 490));
        columns.add(buildTextCard());
        columns.add(buildEvidenceCard());
        workspace.add(columns);
        workspace.add(Box.createVerticalStrut(14));

        JLabel disclaimer = label("This is a screening aid, not a guarantee. Confirm details on eBay and pay only through eBay checkout.", 11, MUTED, Font.PLAIN);
        disclaimer.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 0));
        workspace.add(disclaimer);

        JScrollPane scroll = new JScrollPane(workspace);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(CANVAS);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel buildTextCard() {
        JPanel panel = card();
        panel.setLayout(new BorderLayout(0, 12));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(18, 18, 16, 18)));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(label("Listing text", 15, INK, Font.BOLD));
        heading.add(Box.createVerticalStrut(5));
        heading.add(label("Review or edit the text extracted from your screenshots.", 11, MUTED, Font.PLAIN));
        panel.add(heading, BorderLayout.NORTH);

        listingText.setFont(new Font("SansSerif", Font.PLAIN, 13));
        listingText.setForeground(INK);
        listingText.setLineWrap(true);
        listingText.setWrapStyleWord(true);
        listingText.setBorder(BorderFactory.createEmptyBorder(11, 12, 11, 12));
        JScrollPane textScroll = new JScrollPane(listingText);
        textScroll.setBorder(BorderFactory.createLineBorder(LINE));
        panel.add(textScroll, BorderLayout.CENTER);
        panel.add(label("Tip: include the title, description, seller details and payment instructions.", 10, MUTED, Font.PLAIN), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildEvidenceCard() {
        JPanel panel = card();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(18, 18, 16, 18)));

        panel.add(label("Extra details (optional)", 15, INK, Font.BOLD));
        panel.add(Box.createVerticalStrut(4));
        panel.add(label("These details help put the listing in context.", 11, MUTED, Font.PLAIN));
        panel.add(Box.createVerticalStrut(15));
        panel.add(fieldRow("Listing price", askingPrice, "e.g. 120"));
        panel.add(Box.createVerticalStrut(10));
        panel.add(fieldRow("Typical price", typicalPrice, "e.g. 300"));
        panel.add(Box.createVerticalStrut(10));
        panel.add(fieldRow("Seller positive feedback", feedbackPercent, "e.g. 98.5%"));
        panel.add(Box.createVerticalStrut(10));
        panel.add(fieldRow("Seller feedback count", feedbackCount, "e.g. 240"));
        panel.add(Box.createVerticalStrut(15));
        analyzeButton.setAlignmentX(LEFT_ALIGNMENT);
        analyzeButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        panel.add(analyzeButton);
        panel.add(Box.createVerticalStrut(14));

        verdictCard.setLayout(new BorderLayout(10, 4));
        verdictCard.setBackground(new Color(243, 246, 250));
        verdictCard.setBorder(BorderFactory.createEmptyBorder(12, 13, 12, 13));
        JPanel verdictText = new JPanel();
        verdictText.setOpaque(false);
        verdictText.setLayout(new BoxLayout(verdictText, BoxLayout.Y_AXIS));
        JLabel riskTitle = label("ASSESSMENT", 9, MUTED, Font.BOLD);
        verdictLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        verdictLabel.setForeground(INK);
        verdictText.add(riskTitle);
        verdictText.add(Box.createVerticalStrut(5));
        verdictText.add(verdictLabel);
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 19));
        scoreLabel.setForeground(INK);
        verdictCard.add(verdictText, BorderLayout.CENTER);
        verdictCard.add(scoreLabel, BorderLayout.EAST);
        verdictCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        panel.add(verdictCard);
        panel.add(Box.createVerticalStrut(11));

        signalList.setOpaque(false);
        signalList.setLayout(new BoxLayout(signalList, BoxLayout.Y_AXIS));
        signalList.add(label("Signals will appear here after the check.", 11, MUTED, Font.PLAIN));
        panel.add(signalList);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel fieldRow(String title, JTextField input, String hint) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        JLabel label = label(title, 11, INK, Font.BOLD);
        input.setFont(new Font("SansSerif", Font.PLAIN, 12));
        input.setForeground(INK);
        input.setToolTipText(hint);
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        input.setPreferredSize(new Dimension(132, 32));
        row.add(label, BorderLayout.CENTER);
        row.add(input, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        return row;
    }

    private void chooseScreenshots() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose listing screenshots");
        chooser.setMultiSelectionEnabled(true);
        chooser.setFileFilter(new FileNameExtensionFilter("Image files (PNG, JPG, GIF, BMP)", "png", "jpg", "jpeg", "gif", "bmp"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File[] selected = chooser.getSelectedFiles();
        screenshots.clear();
        for (File file : selected) {
            screenshots.add(file);
        }
        refreshPreviews();
        if (screenshots.isEmpty()) {
            return;
        }
        listingText.setText("");
        verdictLabel.setText("Waiting for listing details");
        scoreLabel.setText("--");
        scoreLabel.setForeground(INK);
        setVerdictStyle(new Color(243, 246, 250));
        List<Signal> waiting = new ArrayList<Signal>();
        waiting.add(new Signal("Run a new check after reviewing the listing text.", false));
        showSignals(waiting);
        ocrStatus.setText("Reading screenshots locally...");
        addImagesButton.setEnabled(false);
        analyzeButton.setEnabled(false);

        final List<File> filesToRead = new ArrayList<File>(screenshots);
        new SwingWorker<OcrResult, Void>() {
            @Override
            protected OcrResult doInBackground() {
                return extractText(filesToRead);
            }

            @Override
            protected void done() {
                try {
                    OcrResult result = get();
                    listingText.setText(result.text);
                    listingText.setCaretPosition(0);
                    ocrStatus.setText(result.status);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    ocrStatus.setText("OCR was interrupted. Paste listing text below to continue.");
                } catch (java.util.concurrent.ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    String message = cause == null ? exception.getMessage() : cause.getMessage();
                    ocrStatus.setText("OCR failed: " + (message == null ? "unknown error" : message));
                } finally {
                    addImagesButton.setEnabled(true);
                    analyzeButton.setEnabled(true);
                }
            }
        }.execute();
    }

    private void refreshPreviews() {
        previewPanel.removeAll();
        for (File file : screenshots) {
            try {
                BufferedImage image = ImageIO.read(file);
                if (image == null) {
                    continue;
                }
                Image thumb = image.getScaledInstance(92, 68, Image.SCALE_SMOOTH);
                JLabel preview = new JLabel(new javax.swing.ImageIcon(thumb));
                preview.setToolTipText(file.getName());
                preview.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(LINE),
                        BorderFactory.createEmptyBorder(3, 3, 3, 3)));
                previewPanel.add(preview);
            } catch (IOException exception) {
                JLabel failed = label("Could not preview " + file.getName(), 10, new Color(180, 60, 60), Font.PLAIN);
                previewPanel.add(failed);
            }
        }
        imageCount.setText(screenshots.size() + (screenshots.size() == 1 ? " screenshot added" : " screenshots added"));
        previewPanel.revalidate();
        previewPanel.repaint();
    }

    private OcrResult extractText(List<File> files) {
        StringBuilder text = new StringBuilder();
        StringBuilder failures = new StringBuilder();
        for (File file : files) {
            Process process = null;
            try {
                process = new ProcessBuilder("tesseract", file.getAbsolutePath(), "stdout")
                        .redirectErrorStream(true)
                        .start();
                StringBuilder output = new StringBuilder();
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append('\n');
                }
                int exitCode = process.waitFor();
                if (exitCode == 0) {
                    text.append(output);
                    text.append('\n');
                } else {
                    failures.append(file.getName()).append(": ").append(output.toString().trim()).append("; ");
                }
            } catch (IOException exception) {
                String message = exception.getMessage();
                failures.append(file.getName()).append(": ")
                        .append(message == null ? "Tesseract OCR is not installed or available on PATH" : message)
                        .append("; ");
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                failures.append("OCR was interrupted.");
                break;
            } finally {
                if (process != null && process.isAlive()) {
                    process.destroyForcibly();
                }
            }
        }
        String status;
        if (failures.length() == 0) {
            status = "Text extracted on this computer. Review it before checking.";
        } else if (text.length() == 0) {
            status = "OCR unavailable. Install Tesseract or paste the listing text below.";
        } else {
            status = "Some images could not be read; review the text and add missing details.";
        }
        if (failures.length() > 0) {
            status += " Details: " + failures.toString();
        }
        return new OcrResult(text.toString().trim(), status);
    }

    private void analyzeListing(ActionEvent event) {
        String text = listingText.getText().trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        List<Signal> signals = new ArrayList<Signal>();
        int risk = 0;
        boolean hasEvidence = !text.isEmpty()
                || !askingPrice.getText().trim().isEmpty()
                || !feedbackPercent.getText().trim().isEmpty()
                || !feedbackCount.getText().trim().isEmpty();
        if (!hasEvidence) {
            verdictLabel.setText("More details needed");
            scoreLabel.setText("--");
            scoreLabel.setForeground(MUTED);
            setVerdictStyle(new Color(243, 246, 250));
            List<Signal> missing = new ArrayList<Signal>();
            missing.add(new Signal("Add readable listing text or seller/price details before running a check.", false));
            showSignals(missing);
            return;
        }

        Double ask = parseAmount(askingPrice.getText());
        Double typical = parseAmount(typicalPrice.getText());
        Double percent = parseAmount(feedbackPercent.getText());
        Double count = parseAmount(feedbackCount.getText());
        if (hasInvalidNumber(askingPrice.getText(), ask)
                || hasInvalidNumber(typicalPrice.getText(), typical)
                || hasInvalidNumber(feedbackPercent.getText(), percent)
                || hasInvalidNumber(feedbackCount.getText(), count)
                || (ask != null && ask < 0)
                || (typical != null && typical < 0)
                || (percent != null && (percent < 0 || percent > 100))
                || (count != null && count < 0)) {
            JOptionPane.showMessageDialog(this,
                    "Enter prices and feedback as non-negative numbers. Positive feedback must be between 0 and 100%.",
                    "Check the entered details", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (containsAny(text, "pay outside ebay", "outside of ebay", "off ebay", "outside ebay",
                "contact me directly", "message me directly", "text me to buy", "email me to buy")) {
            risk += addSignal(signals, "Payment or contact is being moved off eBay.", 30, true);
        }
        if (containsAny(text, "gift card", "wire transfer", "western union", "moneygram",
                "friends and family", "cash app", "zelle", "venmo", "crypto payment")) {
            risk += addSignal(signals, "The listing mentions a payment method with limited buyer protection.", 30, true);
        }
        if (containsAny(text, "act now", "today only", "urgent sale", "must sell today",
                "pay deposit", "send a deposit", "guaranteed authentic")) {
            risk += addSignal(signals, "Urgency, a deposit request, or an unusually strong guarantee appears in the text.", 15, false);
        }
        if (containsExternalLink(text)) {
            risk += addSignal(signals, "A non-eBay link appears in the listing text. Avoid signing in or paying through it.", 25, true);
        }

        if (ask != null && typical != null && typical > 0) {
            double ratio = ask / typical;
            if (ratio < 0.4) {
                risk += addSignal(signals, "The entered price is less than 40% of your typical-price estimate.", 30, true);
            } else if (ratio < 0.65) {
                risk += addSignal(signals, "The entered price is notably below your typical-price estimate.", 15, false);
            }
        }

        if (percent != null && count != null) {
            if (count < 10) {
                risk += addSignal(signals, "The seller has fewer than 10 feedback ratings.", 10, false);
            }
            if (count >= 20 && percent < 95) {
                risk += addSignal(signals, "The entered positive-feedback percentage is below 95%.", 20, true);
            }
        }

        risk = Math.min(risk, 100);
        if (signals.isEmpty()) {
            signals.add(new Signal("No common warning phrases found in the supplied details. This does not verify the seller or item.", false));
        }
        if (risk >= 45) {
            verdictLabel.setText("High risk signals");
            scoreLabel.setText(risk + " / 100");
            scoreLabel.setForeground(new Color(183, 52, 52));
            setVerdictStyle(new Color(255, 241, 240));
        } else if (risk >= 20) {
            verdictLabel.setText("Use extra caution");
            scoreLabel.setText(risk + " / 100");
            scoreLabel.setForeground(new Color(173, 105, 14));
            setVerdictStyle(new Color(255, 248, 231));
        } else {
            verdictLabel.setText("Fewer warning signs");
            scoreLabel.setText(risk + " / 100");
            scoreLabel.setForeground(new Color(34, 126, 92));
            setVerdictStyle(new Color(235, 248, 242));
        }
        showSignals(signals);
    }

    private int addSignal(List<Signal> signals, String description, int points, boolean strong) {
        signals.add(new Signal(description, strong));
        return points;
    }

    private boolean containsAny(String text, String... phrases) {
        for (String phrase : phrases) {
            if (text.contains(phrase)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsExternalLink(String text) {
        Matcher matcher = Pattern.compile("(?i)\\b(?:https?://)?([a-z0-9.-]+\\.[a-z]{2,})").matcher(text);
        while (matcher.find()) {
            String host = matcher.group(1).toLowerCase(Locale.ROOT);
            if (!host.matches("(?:[a-z0-9-]+\\.)*ebay\\.(?:com|ca|de|fr|it|es|ie|nl|at|ch|pl|in|ph|co\\.uk|com\\.au|com\\.hk|com\\.sg|com\\.my)")) {
                return true;
            }
        }
        return false;
    }

    private Double parseAmount(String value) {
        Matcher matcher = Pattern.compile("-?\\d+(?:\\.\\d+)?").matcher(value.replace(",", ""));
        if (!matcher.find()) {
            return null;
        }
        try {
            return Double.valueOf(matcher.group());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private boolean hasInvalidNumber(String value, Double parsed) {
        return !value.trim().isEmpty() && parsed == null;
    }

    private void showSignals(List<Signal> signals) {
        signalList.removeAll();
        for (Signal signal : signals) {
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);
            JLabel dot = label(signal.strong ? "!" : "-", 13,
                    signal.strong ? new Color(190, 65, 55) : new Color(177, 123, 32), Font.BOLD);
            dot.setVerticalAlignment(SwingConstants.TOP);
            JLabel description = label("<html>" + escapeHtml(signal.description) + "</html>", 11, INK, Font.PLAIN);
            row.add(dot, BorderLayout.WEST);
            row.add(description, BorderLayout.CENTER);
            row.setBorder(BorderFactory.createEmptyBorder(3, 0, 5, 0));
            row.setAlignmentX(LEFT_ALIGNMENT);
            signalList.add(row);
        }
        signalList.revalidate();
        signalList.repaint();
    }

    private void setVerdictStyle(Color color) {
        verdictCard.setBackground(color);
        verdictCard.repaint();
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setOpaque(true);
        return panel;
    }

    private static JLabel label(String text, int size, Color color, int style) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", style, size));
        label.setForeground(color);
        return label;
    }

    private static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(BLUE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(11, 15, 11, 15));
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return button;
    }

    private static final class OcrResult {
        private final String text;
        private final String status;

        private OcrResult(String text, String status) {
            this.text = text;
            this.status = status;
        }
    }

    private static final class Signal {
        private final String description;
        private final boolean strong;

        private Signal(String description, boolean strong) {
            this.description = description;
            this.strong = strong;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception exception) {
                System.err.println("Could not apply the system look and feel: " + exception.getMessage());
            }
            new App().setVisible(true);
        });
    }
}
