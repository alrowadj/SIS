package studentgradesviewer2;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;


abstract class Person {
    protected int id;
    protected String name;
    
    public Person(int id, String name) {
        this.id = id;
        this.name = name;
    }
    
    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public abstract String getRole();
}

// ===============================================================
// 2. STUDENT CLASS (OOP - Encapsulation + Inheritance)
// ===============================================================
class Student extends Person {
    private double[] grades;
    private double gpa;
    
    public Student(int id, String name, double[] grades) {
        super(id, name);
        this.grades = grades;
        this.gpa = calculateGPA();
    }
    
    // Procedural Programming: Step-by-step GPA calculation
    private double calculateGPA() {
        if (grades == null || grades.length == 0) return 0.0;
        double sum = 0;
        for (double grade : grades) {
            sum += grade;
        }
        return sum / grades.length;
    }
    
    public double[] getGrades() { return grades; }
    public double getGpa() { return gpa; }
    
    public void setGrades(double[] grades) {
        this.grades = grades;
        this.gpa = calculateGPA();
    }
    
    public String getGradesAsString() {
        return Arrays.toString(grades);
    }
    
    public String getDetails() {
        return String.format("ID: %d | Name: %s | GPA: %.2f | Grades: %s", 
                            id, name, gpa, Arrays.toString(grades));
    }
    
    @Override
    public String getRole() {
        return "Student";
    }
}

// ===============================================================
// 3. STUDENT MANAGER CLASS (Algorithms + CRUD Operations)
// ===============================================================
class StudentManager {
    private ArrayList<Student> students;
    
    public StudentManager() {
        students = new ArrayList<>();
    }
    
    // ==================== CREATE (إضافة طالب) ====================
    public void addStudent(Student student) {
        students.add(student);
    }
    
    public boolean studentExists(int id) {
        return findByIdBinary(id) != null;
    }
    
    // ==================== READ (قراءة البيانات) ====================
    // Algorithm 1: BINARY SEARCH (بحث ثنائي) - O(log n)
    public Student findByIdBinary(int targetId) {
        if (students.isEmpty()) return null;
        
        // Sort by ID first for binary search
        sortById();
        
        int left = 0;
        int right = students.size() - 1;
        
        while (left <= right) {
            int mid = left + (right - left) / 2;
            Student midStudent = students.get(mid);
            
            if (midStudent.getId() == targetId) {
                return midStudent;
            } else if (midStudent.getId() < targetId) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        return null;
    }
    
    // Sort helper for Binary Search (Bubble Sort)
    private void sortById() {
        int n = students.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (students.get(j).getId() > students.get(j + 1).getId()) {
                    Student temp = students.get(j);
                    students.set(j, students.get(j + 1));
                    students.set(j + 1, temp);
                }
            }
        }
    }
    
    // Algorithm 2: BUBBLE SORT for GPA (ترتيب حسب المعدل)
    public void sortByGPA() {
        int n = students.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (students.get(j).getGpa() < students.get(j + 1).getGpa()) {
                    Student temp = students.get(j);
                    students.set(j, students.get(j + 1));
                    students.set(j + 1, temp);
                }
            }
        }
    }
    
    // Get all students as formatted string
    public String getAllStudentsText() {
        if (students.isEmpty()) {
            return "╔════════════════════════════════════╗\n" +
                   "║     No students in the system      ║\n" +
                   "╚════════════════════════════════════╝";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════════════════════════════════════╗\n");
        sb.append(String.format("║  %-5s │ %-20s │ %-6s │ %-30s ║\n", "ID", "Name", "GPA", "Grades"));
        sb.append("╠══════════════════════════════════════════════════════════════════════════════╣\n");
        
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            sb.append(String.format("║  %-5d │ %-20s │ %-6.2f │ %-30s ║\n", 
                                   s.getId(), 
                                   truncate(s.getName(), 20), 
                                   s.getGpa(),
                                   truncate(s.getGradesAsString(), 30)));
        }
        sb.append("╚══════════════════════════════════════════════════════════════════════════════╝\n");
        sb.append("\n📊 Total Students: ").append(students.size());
        
        return sb.toString();
    }
    
    private String truncate(String str, int length) {
        if (str.length() <= length) return str;
        return str.substring(0, length - 3) + "...";
    }
    
    // ==================== UPDATE (تحديث بيانات طالب) ====================
    public boolean updateStudentGrades(int id, double[] newGrades) {
        Student student = findByIdBinary(id);
        if (student != null) {
            student.setGrades(newGrades);
            return true;
        }
        return false;
    }
    
    public boolean updateStudentName(int id, String newName) {
        Student student = findByIdBinary(id);
        if (student != null) {
            student.setName(newName);
            return true;
        }
        return false;
    }
    
    // ==================== DELETE (حذف طالب) ====================
    public boolean deleteStudentById(int id) {
        Student student = findByIdBinary(id);
        if (student != null) {
            students.remove(student);
            return true;
        }
        return false;
    }
    
    public int getStudentCount() {
        return students.size();
    }
}

// ===============================================================
// 4. MAIN GUI CLASS (Event-Driven Programming)
// ===============================================================
public class Main extends JFrame {
    private StudentManager manager;
    private JTextArea displayArea;
    private JTextField txtId, txtName, txtGrades;
    private JLabel lblStatus;
    
    // Amman Al Ahliyya University Colors
    private static final Color UNIVERSITY_GREEN = new Color(0, 100, 80);
    private static final Color UNIVERSITY_GOLD = new Color(212, 175, 55);
    
    public Main() {
        manager = new StudentManager();
        initUI();
        loadSampleData();
        setVisible(true);
    }
    
    private void initUI() {
        setTitle("🏛️ Amman Al Ahliyya University - Student Grades Viewer System");
        setSize(950, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(240, 248, 255));
        
        // ==================== HEADER PANEL ====================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UNIVERSITY_GREEN);
        headerPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel titleLabel = new JLabel("🏛️ Amman Al Ahliyya University", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        JLabel subtitleLabel = new JLabel("Student Grades Viewer System - Academic Affairs", JLabel.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(UNIVERSITY_GOLD);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // ==================== INPUT PANEL ====================
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(new TitledBorder(new EmptyBorder(10, 10, 10, 10), 
                              "📝 Student Information", TitledBorder.LEFT, TitledBorder.TOP,
                              new Font("Arial", Font.BOLD, 12), UNIVERSITY_GREEN));
        inputPanel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("🆔 Student ID:"), gbc);
        gbc.gridx = 1;
        txtId = new JTextField(15);
        inputPanel.add(txtId, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("👤 Full Name:"), gbc);
        gbc.gridx = 1;
        txtName = new JTextField(15);
        inputPanel.add(txtName, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(new JLabel("📚 Grades (comma separated):"), gbc);
        gbc.gridx = 1;
        txtGrades = new JTextField(15);
        txtGrades.setToolTipText("Example: 85,90,88,92");
        inputPanel.add(txtGrades, gbc);
        
        add(inputPanel, BorderLayout.NORTH);
        
        // ==================== BUTTONS PANEL ====================
        JPanel buttonPanel = new JPanel(new GridLayout(2, 4, 15, 15));
        buttonPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        buttonPanel.setBackground(new Color(240, 248, 255));
        
        JButton btnAdd = createStyledButton("➕ Add Student", new Color(46, 125, 50));
        JButton btnView = createStyledButton("📋 View All Students", new Color(25, 118, 210));
        JButton btnSearch = createStyledButton("🔍 Binary Search", new Color(156, 39, 176));
        JButton btnUpdate = createStyledButton("✏️ Update Grades", new Color(255, 152, 0));
        JButton btnDelete = createStyledButton("🗑️ Delete Student", new Color(211, 47, 47));
        JButton btnSort = createStyledButton("📊 Sort by GPA", new Color(0, 150, 136));
        JButton btnClear = createStyledButton("🧹 Clear Fields", new Color(96, 125, 139));
        JButton btnExit = createStyledButton("🚪 Exit", new Color(120, 40, 31));
        
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnView);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSort);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnExit);
        
        add(buttonPanel, BorderLayout.CENTER);
        
        // ==================== DISPLAY PANEL ====================
        JPanel displayPanel = new JPanel(new BorderLayout());
        displayPanel.setBorder(new TitledBorder(new EmptyBorder(10, 10, 10, 10), 
                              "📊 Student Records", TitledBorder.LEFT, TitledBorder.TOP,
                              new Font("Arial", Font.BOLD, 12), UNIVERSITY_GREEN));
        
        displayArea = new JTextArea();
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        displayArea.setEditable(false);
        displayArea.setBackground(new Color(252, 252, 252));
        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        displayPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Status bar
        lblStatus = new JLabel("✅ System Ready | Amman Al Ahliyya University");
        lblStatus.setBorder(new EmptyBorder(8, 10, 8, 10));
        lblStatus.setBackground(new Color(230, 230, 230));
        lblStatus.setOpaque(true);
        displayPanel.add(lblStatus, BorderLayout.SOUTH);
        
        add(displayPanel, BorderLayout.SOUTH);
        
        // ==================== EVENT HANDLERS ====================
        btnAdd.addActionListener(e -> addStudent());
        btnView.addActionListener(e -> viewAllStudents());
        btnSearch.addActionListener(e -> searchStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnSort.addActionListener(e -> sortStudents());
        btnClear.addActionListener(e -> clearFields());
        btnExit.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to exit?", "Exit Confirmation",
                JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    // ==================== EVENT HANDLER METHODS ====================
    
    private void addStudent() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            String name = txtName.getText().trim();
            String gradesText = txtGrades.getText().trim();
            
            if (name.isEmpty()) {
                showError("Please enter student name!");
                return;
            }
            
            String[] gradeStrings = gradesText.split(",");
            double[] grades = new double[gradeStrings.length];
            for (int i = 0; i < gradeStrings.length; i++) {
                grades[i] = Double.parseDouble(gradeStrings[i].trim());
            }
            
            if (manager.studentExists(id)) {
                showError("Student with ID " + id + " already exists!");
                return;
            }
            
            manager.addStudent(new Student(id, name, grades));
            updateStatus("✅ Student added successfully: " + name, Color.GREEN.darker());
            clearFields();
            viewAllStudents();
            
        } catch (NumberFormatException e) {
            showError("Invalid input! Please check ID and grades format.");
        }
    }
    
    private void viewAllStudents() {
        displayArea.setText(manager.getAllStudentsText());
        updateStatus("📋 Showing " + manager.getStudentCount() + " students", Color.BLUE.darker());
    }
    
    private void searchStudent() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            Student student = manager.findByIdBinary(id);
            
            if (student != null) {
                displayArea.setText("╔══════════════════════════════════════════════════════════╗\n" +
                                   "║                    🎓 STUDENT FOUND 🎓                    ║\n" +
                                   "╠══════════════════════════════════════════════════════════╣\n" +
                                   "║                                                          ║\n" +
                                   String.format("║   🆔 ID: %-45d ║\n", student.getId()) +
                                   String.format("║   👤 Name: %-43s ║\n", student.getName()) +
                                   String.format("║   📊 GPA: %-44.2f ║\n", student.getGpa()) +
                                   String.format("║   📚 Grades: %-40s ║\n", student.getGradesAsString()) +
                                   "║                                                          ║\n" +
                                   "╚══════════════════════════════════════════════════════════╝");
                updateStatus("🔍 Student found: " + student.getName(), Color.GREEN.darker());
            } else {
                showError("Student with ID " + id + " not found!");
                displayArea.setText("❌ Student ID " + id + " does not exist in the system.");
            }
        } catch (NumberFormatException e) {
            showError("Please enter a valid numeric ID!");
        }
    }
    
    private void updateStudent() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            String gradesText = txtGrades.getText().trim();
            
            if (gradesText.isEmpty()) {
                showError("Please enter new grades to update!");
                return;
            }
            
            String[] gradeStrings = gradesText.split(",");
            double[] grades = new double[gradeStrings.length];
            for (int i = 0; i < gradeStrings.length; i++) {
                grades[i] = Double.parseDouble(gradeStrings[i].trim());
            }
            
            if (manager.updateStudentGrades(id, grades)) {
                updateStatus("✏️ Grades updated for student ID: " + id, Color.ORANGE.darker());
                viewAllStudents();
                clearFields();
            } else {
                showError("Student with ID " + id + " not found!");
            }
            
        } catch (NumberFormatException e) {
            showError("Invalid input! Please check grades format.");
        }
    }
    
    private void deleteStudent() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete student ID: " + id + "?", 
                "Delete Confirmation", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                if (manager.deleteStudentById(id)) {
                    updateStatus("🗑️ Student ID " + id + " deleted successfully", Color.RED.darker());
                    viewAllStudents();
                    clearFields();
                } else {
                    showError("Student with ID " + id + " not found!");
                }
            }
            
        } catch (NumberFormatException e) {
            showError("Please enter a valid numeric ID!");
        }
    }
    
    private void sortStudents() {
        if (manager.getStudentCount() == 0) {
            showError("No students to sort!");
            return;
        }
        manager.sortByGPA();
        viewAllStudents();
        updateStatus("📊 Students sorted by GPA (Highest first)", new Color(0, 150, 136));
    }
    
    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtGrades.setText("");
        txtId.requestFocus();
        updateStatus("🧹 Fields cleared. Ready for new input.", Color.GRAY);
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
        updateStatus("❌ Error: " + message, Color.RED);
    }
    
    private void updateStatus(String message, Color color) {
        lblStatus.setText(message);
        lblStatus.setForeground(color);
    }
    
    private void loadSampleData() {
        manager.addStudent(new Student(20241001, "Joud Ayman Al-Rowad", new double[]{85, 90, 88, 92, 87}));
        manager.addStudent(new Student(20241002, "Lana Emmad Bushnaq", new double[]{95, 98, 94, 96, 97}));
        manager.addStudent(new Student(20241003, "Yousef Majd Saaydeh", new double[]{78, 82, 80, 85, 79}));
        manager.addStudent(new Student(20241004, "Lina Ahmad Al-Hussein", new double[]{92, 94, 91, 89, 93}));
        manager.addStudent(new Student(20241005, "Ahmad Yasser Al-Din", new double[]{88, 86, 90, 85, 89}));
        manager.addStudent(new Student(20241006, "Zaid Saleh Al-Tamimi", new double[]{76, 80, 78, 82, 79}));
        manager.addStudent(new Student(20241007, "Lava Shadi AL-sweadi", new double[]{91, 93, 92, 94, 90}));
        
        displayArea.setText(manager.getAllStudentsText());
        updateStatus("✅ System Ready | " + manager.getStudentCount() + " students loaded from database", Color.GREEN.darker());
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new Main();
        });
    }
}