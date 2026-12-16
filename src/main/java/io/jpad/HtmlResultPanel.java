package io.jpad;

import com.timestored.swingxx.SwingUtils;
import com.timestored.theme.Theme;
import io.jpad.model.JPadCode;
import io.jpad.model.PanelResultRenderer;
import io.jpad.model.RunResult;
import org.jetbrains.annotations.Nullable;
import org.xhtmlrenderer.simple.FSScrollPane;
import org.xhtmlrenderer.simple.XHTMLPanel;
import org.xhtmlrenderer.simple.XHTMLPrintable;
import org.xhtmlrenderer.simple.extend.XhtmlNamespaceHandler;

import javax.swing.*;
import java.awt.*;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

public class HtmlResultPanel extends PanelResultRenderer {
    public static final String NAME = "htmlOut";
    private static final Logger log = Logger.getLogger(HtmlResultPanel.class.getName());
    private static final long serialVersionUID = 1L;
    private final String css;
    private XHTMLPanel resultPanel;
    private String html;
    private RunResult runResult;
    private File htmlLastSaveFile;
    private File csvLastSaveFile;

    public HtmlResultPanel() {
        super("htmlOut", Theme.CIcon.TEXT_HTML.get16());
        String c;
        this.html = "";
        this.htmlLastSaveFile = null;
        this.csvLastSaveFile = null;
        this.setLayout(new BorderLayout());

        String name = "s.css";
        InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(name);
        if (in == null)
            in = this.getClass().getClassLoader().getResourceAsStream(name);
        if (in == null)
            throw new IllegalArgumentException("resource " + name + " not found.");
        try (InputStream inputStream = in; BufferedInputStream bis = new BufferedInputStream(inputStream);
             ByteArrayOutputStream baos = new ByteArrayOutputStream();
             BufferedOutputStream bos = new BufferedOutputStream(baos)) {
            for (int read; (read = bis.read()) != -1;)
                bos.write(read);
            bos.flush();
            c = baos.toString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            c = "";
        }
        this.css = c;
    }

    @Nullable
    private static File askUserToSaveAs(@Nullable File file, String content, String filetypeExtension) {
        File f = SwingUtils.askUserAndSave(filetypeExtension, file, content);
        if (f != null) {
            try {
                Desktop.getDesktop().open(f);
            } catch (IOException e) {
                log.log(Level.WARNING, "problem opening file", e);
            }
        }
        return f;
    }

    public void compiling(JPadCode code) {
        this.display("Compiling...");
    }

    public void resultReturned(RunResult runResult) {
        this.runResult = runResult;
        this.display(runResult.toHtml());
    }

    private synchronized void display(String body) {
        this.html = "<html><head><style>" + this.css + "</style></head><body>" + body + "</body></html>";

        if (this.resultPanel == null) {
            this.resultPanel = new XHTMLPanel();
            this.add(new FSScrollPane(this.resultPanel), "Center");
        }

        this.createContextMenu(this.resultPanel);
        this.resultPanel.setDocumentFromString(this.html, null, new XhtmlNamespaceHandler());
    }

    private void createContextMenu(XHTMLPanel panel) {
        JPopupMenu contextMenu = new JPopupMenu();

        JMenuItem reload = new JMenuItem("Reload");
        reload.addActionListener(e -> panel.reloadDocument(panel.getDocument()));

        JMenuItem savePage = new JMenuItem("Save Page...");
        savePage.addActionListener(e -> this.htmlLastSaveFile = askUserToSaveAs(this.htmlLastSaveFile, this.html, "html"));

        JMenuItem saveCsv = new JMenuItem("Export as csv...");
        if (this.runResult != null) {
            saveCsv.addActionListener(e -> this.csvLastSaveFile = askUserToSaveAs(this.csvLastSaveFile, this.runResult.toCsv(), "csv"));
        } else {
            saveCsv.setEnabled(false);
        }

        JMenuItem print = new JMenuItem("Print");
        print.addActionListener(e -> {
            PrinterJob printJob = PrinterJob.getPrinterJob();
            printJob.setPrintable(new XHTMLPrintable(panel));

            if (printJob.printDialog()) {
                try {
                    printJob.print();
                } catch (PrinterException ex) {
                    throw new RuntimeException(ex);
                }
            }
        });

        for (JMenuItem jMenuItem : Arrays.asList(reload, savePage, saveCsv, print))
            contextMenu.add(jMenuItem);

        panel.setComponentPopupMenu(contextMenu);
    }

    public String getLatestRendering() {
        return this.html;
    }
}


/* Location:              C:\Users\Admin\Downloads\jpad\jpad.jar!\io\jpad\HtmlResultPanel.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */