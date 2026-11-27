import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.*;

class StudentRecord {
    private final String id;
    private final String name;
    private final String course;
    private final double mark;
    private final String dateTime;

    public StudentRecord(String id, String name, String course,
            double mark, String dateTime) {
        this.id = id;
        this.name = name;
        this.course = course;
        this.mark = mark;
        this.dateTime = dateTime;
    }

    public String getName() {
        return name;
    }

    public String toLine() {
        return id + "|" + name + "|" + course + "|" + mark + "|" + dateTime;
    }

    public String toDisplay() {
        return "ID=" + id + " | Name=" + name + " | Course=" + course
                + " | Mark=" + mark + " | Added=" + dateTime;
    }

    static StudentRecord fromLine(String line) {
        StringTokenizer st = new StringTokenizer(line, "|");
        if (st.countTokens() < 5) {
            throw new IllegalArgumentException("Incomplete record");
        }
        String id = st.nextToken().trim();
        String name = st.nextToken().trim();
        String course = st.nextToken().trim();
        double mark = Double.parseDouble(st.nextToken().trim());
        String dateTime = st.nextToken().trim();
        return new StudentRecord(id, name, course, mark, dateTime);
    }
}

public class StudentRecordsManager extends JFrame {
    private final JTextField nameField = new JTextField(15);
    private final JTextField courseField = new JTextField(15);
    private final JTextField markField = new JTextField(8);
    private final JTextArea display = new JTextArea(12, 55);
    private final java.util.List<StudentRecord> records = new ArrayList<>();
    private final Deque<StudentRecord> undoStack = new ArrayDeque<>();
    private final Random random = new Random();

    public StudentRecordsManager() {
        super("Takondwa Student Records");
        setLayout(new BorderLayout(8, 8));

        JPanel input = new JPanel(new GridLayout(3, 2, 5, 5));
        input.add(new JLabel("Student name:"));
        input.add(nameField);
        input.add(new JLabel("Course:"));
        input.add(courseField);
        input.add(new JLabel("Mark:"));
        input.add(markField);

        JButton add = new JButton("Add");
        JButton save = new JButton("Save");
        JButton load = new JButton("Load");
        JButton displayButton = new JButton("Display");
        JButton undo = new JButton("Undo");
        add.addActionListener(event -> addRecord());
        save.addActionListener(event -> saveRecords());
        load.addActionListener(event -> loadRecords());
        displayButton.addActionListener(event -> displayRecords());
        undo.addActionListener(event -> undoRecord());

        JPanel buttons = new JPanel();
        buttons.add(add);
        buttons.add(save);
        buttons.add(load);
        buttons.add(displayButton);
        buttons.add(undo);

        display.setEditable(false);
        add(input, BorderLayout.NORTH);
        add(new JScrollPane(display), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent event) {
                System.exit(0);
            }
        });

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void addRecord() {
        try {
            String name = nameField.getText().trim();
            String course = courseField.getText().trim();
            if (name.isEmpty() || course.isEmpty()) {
                throw new IllegalArgumentException(
                        "Name and course are required.");
            }

            double mark = Double.parseDouble(markField.getText().trim());
            if (mark < 0 || mark > 100) {
                throw new IllegalArgumentException(
                        "The mark must be between 0 and 100.");
            }

            String id = "STU" + (100000 + random.nextInt(900000));
            Calendar calendar = new GregorianCalendar();
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String dateTime = format.format(calendar.getTime());

            StudentRecord record = new StudentRecord(id, name, course, mark, dateTime);
            records.add(record);
            undoStack.push(record);
            display.setText("Added: " + record.toDisplay());

            nameField.setText("");
            courseField.setText("");
            markField.setText("");
        } catch (NumberFormatException e) {
            display.setText("Invalid mark: enter a numeric value.");
        } catch (IllegalArgumentException e) {
            display.setText("Invalid record: " + e.getMessage());
        }
    }

    private void saveRecords() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("takondwa_records.txt"))) {
            for (StudentRecord record : records) {
                writer.write(record.toLine());
                writer.newLine();
            }

            try (OutputStream backup = new FileOutputStream("takondwa_records.bak")) {
                for (StudentRecord record : records) {
                    backup.write((record.toLine() + System.lineSeparator())
                            .getBytes());
                }
            }
            display.setText("Records saved to takondwa_records.txt and "
                    + "takondwa_records.bak.");
        } catch (IOException e) {
            display.setText("I/O error while saving: " + e.getMessage());
        }
    }

    private void loadRecords() {
        records.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader("takondwa_records.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    try {
                        records.add(StudentRecord.fromLine(line));
                    } catch (Exception e) {
                        display.append("\nSkipped invalid line: " + line);
                    }
                }
            }
            undoStack.clear();
            display.setText("Loaded " + records.size() + " record(s).");
        } catch (FileNotFoundException e) {
            display.setText("No saved file found: takondwa_records.txt");
        } catch (IOException e) {
            display.setText("I/O error while loading: " + e.getMessage());
        }
    }

    private void displayRecords() {
        display.setText("");
        if (records.isEmpty()) {
            display.setText("No records available.");
            return;
        }
        for (StudentRecord record : records) {
            display.append(record.toDisplay() + "\n");
        }
    }

    private void undoRecord() {
        if (undoStack.isEmpty()) {
            display.setText("Nothing to undo.");
            return;
        }
        StudentRecord removed = undoStack.pop();
        records.remove(removed);
        display.setText("Removed: " + removed.toDisplay());
    }

    public void searchByName() {
        try (Scanner console = new Scanner(System.in)) {
            System.out.print("Enter student name to search: ");
            String searchName = console.nextLine().trim();
            boolean found = false;

            for (StudentRecord record : records) {
                if (record.getName().equalsIgnoreCase(searchName)) {
                    System.out.println(record.toDisplay());
                    found = true;
                }
            }
            if (!found) {
                System.out.println("No student named " + searchName + " found.");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentRecordsManager::new);
    }
}