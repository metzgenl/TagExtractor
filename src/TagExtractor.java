import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import static java.lang.System.out;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import static java.nio.file.StandardOpenOption.CREATE;
import javax.swing.JFileChooser;

public class TagExtractor extends JFrame {
    Map<String, Integer> tags = new TreeMap<>();
    ArrayList<String> words = new ArrayList<>();
    Set<String> noise = new HashSet<>();
    String output = "";

    JFileChooser readFile;
    JFileChooser noiseFile;
    JLabel readFileLbl;
    JLabel noiseFileLbl;
    String fileName;

    JPanel mainPnl;
    JPanel controlPnl;
    JPanel viewPnl;
    JPanel uploadPnl;

    JTextArea extractedWords;
    JScrollPane scroller;

    JButton quitBtn;
    JButton extractBtn;
    JButton saveBtn;
    JButton readFileBtn;
    JButton noiseFileBtn;

    public TagExtractor() {
        super("Tag Extractor");

        mainPnl = new JPanel(new BorderLayout());
        add(mainPnl);

        createControlPnl();
        mainPnl.add(controlPnl, BorderLayout.SOUTH);

        createViewPnl();
        mainPnl.add(viewPnl, BorderLayout.CENTER);

        createUploadPnl();
        mainPnl.add(uploadPnl, BorderLayout.NORTH);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 800);
        setVisible(true);
    }

    public void createControlPnl() {
        controlPnl = new JPanel();
        controlPnl.setLayout(new GridLayout(1, 3));

        quitBtn = new JButton("Quit");
        controlPnl.add(quitBtn);
        quitBtn.addActionListener(e -> System.exit(0));

        extractBtn = new JButton("Extract Tags");
        controlPnl.add(extractBtn);
        extractBtn.addActionListener(e -> {
            tags.clear();
            for (String w : words) {
                if (!noise.contains(w)) {
                    if(tags.get(w) == null){
                        tags.put(w, 1);
                    }
                    else {
                        tags.put(w, tags.get(w) + 1);
                    }
                }
            }
            for (Map.Entry<String, Integer> entry : tags.entrySet()) {
                output += entry.getKey() + ": " + entry.getValue() + "\n";
            }
            extractedWords.setText(output);
        });

        //Saving
        saveBtn = new JButton("Save Tags");
        controlPnl.add(saveBtn);
        saveBtn.addActionListener(e -> {
            String fileName = JOptionPane.showInputDialog("Enter a file name to save");
            if (fileName == null || fileName.trim().isEmpty()) { //No name provided
                return;
            }
            File workingDirectory = new File(System.getProperty("user.dir"));
            Path file = Paths.get(workingDirectory.getPath(), "src", fileName); //Uses filename, saves to src directory
            try {
                OutputStream out =
                        new BufferedOutputStream(Files.newOutputStream(file, CREATE));
                BufferedWriter writer =
                        new BufferedWriter(new OutputStreamWriter(out));
                String[] lines = extractedWords.getText().split("\n");
                for (String rec : lines) {
                    writer.write(rec, 0, rec.length());

                    writer.newLine();
                }

                writer.close();
                JOptionPane.showMessageDialog(this, "File saved as " + fileName);
            }
            catch(IOException a){
                a.printStackTrace();
            }
        });
    }

    public void createViewPnl() {
        extractedWords = new JTextArea(35, 50);
        extractedWords.setEditable(false);
        scroller = new JScrollPane(extractedWords);
        viewPnl = new JPanel();
        viewPnl.add(scroller);
    }

    public void createUploadPnl() {
        uploadPnl = new JPanel();
        uploadPnl.setLayout(new GridLayout(2, 2));

        // Tag extract file upload
        readFileBtn = new JButton("Upload Tag Extract File");
        readFileLbl = new JLabel("No file selected");
        uploadPnl.add(readFileBtn);
        readFileBtn.addActionListener(e -> {
            readFile = new JFileChooser();
            File selectedFile;
            try {
                File workingDirectory = new File(System.getProperty("user.dir"));
                readFile.setCurrentDirectory(workingDirectory);

                if (readFile.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                    selectedFile = readFile.getSelectedFile();
                    readFileLbl.setText(selectedFile.toString());
                    Path file = selectedFile.toPath();
                    InputStream in = new BufferedInputStream(Files.newInputStream(file, CREATE));
                    BufferedReader reader = new BufferedReader(new InputStreamReader(in));

                    ArrayList<String> wordList = new ArrayList<>();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        line = line.toLowerCase().replaceAll("[^a-z\\s]", ""); //Lowercase, removes punctuation
                        String[] parts = line.split("\\s+"); // split on whitespace
                        for (String w : parts) {
                            if (!w.isEmpty()) {
                                wordList.add(w);
                            }
                        }
                    }
                    words = wordList;
                    reader.close();
                }
            }
            catch (IOException a) {
                a.printStackTrace();
            }
        });
        uploadPnl.add(readFileLbl);

        // Noise file upload
        noiseFileBtn = new JButton("Upload Noise File");
        noiseFileLbl = new JLabel("No file selected");
        uploadPnl.add(noiseFileBtn);
        noiseFileBtn.addActionListener(e -> {
            noiseFile = new JFileChooser();
            File selectedFile;
            try {
                File workingDirectory = new File(System.getProperty("user.dir"));
                noiseFile.setCurrentDirectory(workingDirectory);

                if (noiseFile.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                    selectedFile = noiseFile.getSelectedFile();
                    noiseFileLbl.setText(selectedFile.toString());
                    Path file = selectedFile.toPath();
                    InputStream in = new BufferedInputStream(Files.newInputStream(file, CREATE));
                    BufferedReader reader = new BufferedReader(new InputStreamReader(in));

                    String line;
                    while ((line = reader.readLine()) != null) {
                        line = line.toLowerCase(); // Ensure lowercase
                        String[] parts = line.split("\\s+"); // split on whitespace
                        for (String w : parts) {
                            if (!w.isEmpty()) {
                                noise.add(w);
                            }
                        }
                    }
                    reader.close();
                }
            } catch (IOException a) {
                a.printStackTrace();
            }
        });
        uploadPnl.add(noiseFileLbl);
    }

    public static void main(String[] args) {
        new TagExtractor();
    }
}
