package com.batula.sis.view;

import com.batula.sis.model.Student;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.imageio.ImageIO;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.HashMap;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;

public class MainFrame extends JFrame {
    private static final Color NAVY = new Color(22, 43, 74);
    private static final Color BLUE = new Color(44, 103, 184);
    private static final Color INK = new Color(36, 48, 66);
    private static final Color MUTED = new Color(112, 126, 145);
    private static final Color BG = new Color(244, 247, 251);
    private static final Color LINE = new Color(225, 231, 239);

    public final CardLayout cl = new CardLayout();
    public final JPanel pages = new JPanel(cl);
    public final JTextField regUser = field(), loginUser = field(), name = field(), age = field();
    public final JTextField address = field(), email = field(), phone = field();
    public final JTextField search = field();
    public final JPasswordField regPass = passwordField(), confirm = passwordField(), loginPass = passwordField();
    public final JComboBox<String> birthMonth = new JComboBox<>(new String[]{"Month", "January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"});
    public final JComboBox<String> birthDay = new JComboBox<>();
    public final JComboBox<String> birthYear = new JComboBox<>();
    public final JComboBox<String> school = new JComboBox<>(new String[]{"Select campus", "Tandag Campus", "Cagwait Campus", "Lianga Campus", "Tagbina Campus", "Cantilan Campus", "San Miguel Campus", "Bislig Campus"});
    public final JComboBox<String> year = new JComboBox<>(new String[]{"1st Year", "2nd Year", "3rd Year", "4th Year"});
    public final JComboBox<String> course = new JComboBox<>(new String[]{
            "Select course", "BS Computer Science", "BS Information Technology", "BS Civil Engineering",
            "BS Accountancy", "BS Biology", "BS Environmental Science", "BS Agriculture",
            "BS Agricultural Technology", "BS Fisheries", "BS Criminology", "BS Hospitality Management",
            "BS Tourism Management", "BSBA - Financial Management", "BSBA - Human Resource Management",
            "BSBA - Marketing Management", "BE Elementary Education", "BSE Secondary Education",
            "BPEd Physical Education", "BA - Arts", "BS Midwifery",
            "BS Industrial Technology - Automotive", "BS Industrial Technology - Electrical",
            "BS Industrial Technology - Computer", "BS Industrial Technology - Culinary"
    });
    public final JLabel photoLabel = new JLabel("No photo selected");
    public String photoPath;
    public final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Student name", "Campus", "Year", "Course"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    public final JTable table = new JTable(tableModel);
    private final Map<Integer, Student> studentsById = new HashMap<>();

    public MainFrame() {
        setTitle("Student Information System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 620));
        setSize(1120, 760);
        setLocationRelativeTo(null);
        ImageIcon appLogo = logoIcon(64);
        if (appLogo != null) setIconImage(appLogo.getImage());
        initDateDropdowns();
        getContentPane().setBackground(BG);
        pages.setBackground(BG);
        pages.add(home(), "home");
        pages.add(adminForm(true), "register");
        pages.add(adminForm(false), "login");
        pages.add(enrollment(), "enroll");
        pages.add(dashboard(), "dashboard");
        setContentPane(pages);
    }

    private void initDateDropdowns() {
        birthDay.addItem("Day");
        for (int day = 1; day <= 31; day++) birthDay.addItem(String.valueOf(day));
        birthYear.addItem("Year");
        for (int y = LocalDate.now().getYear(); y >= 1940; y--) birthYear.addItem(String.valueOf(y));
        birthMonth.addActionListener(e -> updateBirthDays());
        birthYear.addActionListener(e -> updateBirthDays());
        styleCombo(birthMonth); styleCombo(birthDay); styleCombo(birthYear); styleCombo(school);
        birthMonth.setPreferredSize(new Dimension(125, 40));
        birthDay.setPreferredSize(new Dimension(72, 40));
        birthYear.setPreferredSize(new Dimension(88, 40));
        school.setPreferredSize(new Dimension(280, 40));
        course.setPreferredSize(new Dimension(280, 40));
    }

    private void updateBirthDays() {
        int selected = birthDay.getSelectedIndex();
        int maxDays = 31;
        int month = birthMonth.getSelectedIndex();
        int yearIndex = birthYear.getSelectedIndex();
        if (month > 0 && yearIndex > 0) maxDays = LocalDate.of(Integer.parseInt((String) birthYear.getSelectedItem()), month, 1).lengthOfMonth();
        birthDay.removeAllItems(); birthDay.addItem("Day");
        for (int day = 1; day <= maxDays; day++) birthDay.addItem(String.valueOf(day));
        if (selected > 0 && selected <= maxDays) birthDay.setSelectedIndex(selected);
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        combo.setForeground(INK); combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createLineBorder(LINE));
        combo.setPreferredSize(new Dimension(150, 40));
    }

    public LocalDate selectedBirthday() {
        if (birthMonth.getSelectedIndex() == 0 || birthDay.getSelectedIndex() == 0 || birthYear.getSelectedIndex() == 0) return null;
        try {
            return LocalDate.of(Integer.parseInt((String) birthYear.getSelectedItem()), birthMonth.getSelectedIndex(), Integer.parseInt((String) birthDay.getSelectedItem()));
        } catch (DateTimeException ex) { return null; }
    }

    public String selectedSchool() {
        if (school.getSelectedIndex() == 0) return null;
        return "Northeastern Mindanao State University - " + school.getSelectedItem();
    }

    private static JTextField field() {
        JTextField f = new JTextField(20);
        f.setFont(new Font("SansSerif", Font.PLAIN, 14));
        f.setForeground(INK);
        f.setCaretColor(BLUE);
        f.setBackground(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(9, 11, 9, 11)));
        f.setPreferredSize(new Dimension(260, 40));
        return f;
    }

    private static JPasswordField passwordField() {
        JPasswordField f = new JPasswordField(20);
        f.setFont(new Font("SansSerif", Font.PLAIN, 14));
        f.setForeground(INK);
        f.setBackground(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(9, 11, 9, 11)));
        f.setPreferredSize(new Dimension(260, 40));
        return f;
    }

    private JPanel page(String eyebrow, String title, String subtitle) {
        JPanel root = new JPanel(new BorderLayout(0, 22));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(28, 38, 30, 38));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel brand = label(eyebrow.toUpperCase(), 11, BLUE, Font.BOLD);
        JLabel h = label(title, 27, NAVY, Font.BOLD);
        JLabel sub = label(subtitle, 13, MUTED, Font.PLAIN);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        h.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.add(brand); heading.add(Box.createVerticalStrut(6)); heading.add(h); heading.add(Box.createVerticalStrut(5)); heading.add(sub);
        ImageIcon logo = logoIcon(160);
        if (logo == null) {
            root.add(heading, BorderLayout.NORTH);
        } else {
            JPanel header = new JPanel(new BorderLayout(16, 0));
            header.setOpaque(false);
            header.add(new JLabel(logo), BorderLayout.WEST);
            header.add(heading, BorderLayout.CENTER);
            root.add(header, BorderLayout.NORTH);
        }
        return root;
    }

    private ImageIcon logoIcon(int size) {
        java.net.URL logoUrl = MainFrame.class.getResource("/images/nemsu-logo-header.png");
        if (logoUrl == null) return null;
        try {
            BufferedImage source = ImageIO.read(logoUrl);
            if (source == null) return null;
            BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = scaled.createGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.drawImage(source, 0, 0, size, size, null);
            graphics.dispose();
            return new ImageIcon(scaled);
        } catch (java.io.IOException ex) {
            return null;
        }
    }

    private JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(22, 24, 22, 24)));
        return p;
    }

    private JLabel label(String text, int size, Color color, int style) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", style, size));
        l.setForeground(color);
        return l;
    }

    private JButton btn(String text, String command, boolean primary) {
        JButton b = new JButton(text);
        b.setActionCommand(command);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setForeground(primary ? Color.WHITE : INK);
        b.setBackground(primary ? BLUE : new Color(247, 249, 252));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(primary ? BLUE : LINE), new EmptyBorder(10, 17, 10, 17)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    private JPanel home() {
        JPanel p = page("Student Information System", "Welcome", "Manage student enrollment and records from one place.");
        JPanel center = new JPanel(new GridBagLayout()); center.setOpaque(false);
        JPanel hero = card(); hero.setLayout(new GridBagLayout()); hero.setPreferredSize(new Dimension(760, 300));
        GridBagConstraints g = new GridBagConstraints(); g.insets = new Insets(8, 12, 8, 12); g.anchor = GridBagConstraints.WEST;
        JPanel intro = new JPanel(); intro.setOpaque(false); intro.setLayout(new BoxLayout(intro, BoxLayout.Y_AXIS));
        JLabel mark = label("SIS  /  STUDENT SERVICES", 12, BLUE, Font.BOLD);
        JLabel title = label("<html>Your campus,<br>organized.</html>", 27, NAVY, Font.BOLD);
        JLabel copy = label("A simpler way to manage student information.", 13, MUTED, Font.PLAIN);
        intro.add(mark); intro.add(Box.createVerticalStrut(22)); intro.add(title); intro.add(Box.createVerticalStrut(12)); intro.add(copy);
        g.gridx = 0; g.gridy = 0; g.weightx = 1; g.fill = GridBagConstraints.BOTH; hero.add(intro, g);
        JPanel actions = new JPanel(); actions.setOpaque(false); actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        actions.add(label("GET STARTED", 11, MUTED, Font.BOLD)); actions.add(Box.createVerticalStrut(12));
        JButton login = btn("Admin login", "LOGIN_PAGE", true); JButton register = btn("Create admin account", "REGISTER_PAGE", false); JButton enroll = btn("Enroll a student", "ENROLL_PAGE", false);
        for (JButton action : new JButton[]{login, register, enroll}) { action.setAlignmentX(Component.LEFT_ALIGNMENT); action.setMaximumSize(new Dimension(260, 44)); actions.add(action); actions.add(Box.createVerticalStrut(10)); }
        g.gridx = 1; g.weightx = 0; g.fill = GridBagConstraints.VERTICAL; hero.add(actions, g);
        center.add(hero); p.add(center, BorderLayout.CENTER); return p;
    }

    private JPanel adminForm(boolean register) {
        JPanel p = page("Account access", register ? "Create an admin account" : "Admin sign in",
                register ? "Set up credentials to manage student records." : "Sign in to view and manage student records.");
        JPanel wrap = new JPanel(new GridBagLayout()); wrap.setOpaque(false);
        JPanel form = card(); form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS)); form.setPreferredSize(new Dimension(480, register ? 390 : 310));
        JLabel formTitle = label(register ? "Admin details" : "Welcome back", 18, NAVY, Font.BOLD);
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT); form.add(formTitle); form.add(Box.createVerticalStrut(14));
        addField(form, "Username", register ? regUser : loginUser);
        addField(form, "Password", register ? regPass : loginPass);
        if (register) addField(form, "Confirm password", confirm);
        form.add(Box.createVerticalStrut(10));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 0)); actions.setOpaque(false);
        actions.add(btn("Back to home", "HOME", false));
        actions.add(btn(register ? "Create account" : "Sign in", register ? "REGISTER" : "LOGIN", true));
        form.add(actions);
        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(null); formScroll.setOpaque(false); formScroll.getViewport().setOpaque(false);
        formScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);
        formScroll.setPreferredSize(new Dimension(510, 390));
        wrap.add(formScroll); p.add(wrap, BorderLayout.CENTER); return p;
    }

    private void addField(JPanel form, String title, JComponent input) {
        JLabel l = label(title, 12, INK, Font.BOLD); l.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42)); input.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(l); form.add(Box.createVerticalStrut(6)); form.add(input); form.add(Box.createVerticalStrut(12));
    }

    private JPanel enrollment() {
        JPanel p = page("Student records", "Student enrollment", "Enter the student details below. Fields can be completed before submitting.");
        JPanel body = new JPanel(new BorderLayout(0, 14)); body.setOpaque(false);
        JPanel form = card(); form.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints(); g.insets = new Insets(8, 9, 8, 14); g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        JComponent[][] rows = {{name, age}, {datePicker(), email}, {phone, school}, {year, course}};
        String[][] labels = {{"Full name *", "Age *"}, {"Birthday *", "Email"}, {"Phone", "NEMSU campus *"}, {"Year level", "Course *"}};
        int row = 0;
        for (int i = 0; i < rows.length; i++) for (int col = 0; col < 2; col++) {
            g.gridx = col; g.gridy = row; g.gridwidth = 1; g.weightx = 1;
            JPanel cell = new JPanel(); cell.setOpaque(false); cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
            JLabel fieldLabel = label(labels[i][col], 12, INK, Font.BOLD); fieldLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            rows[i][col].setAlignmentX(Component.LEFT_ALIGNMENT);
            cell.add(fieldLabel); cell.add(Box.createVerticalStrut(6)); cell.add(rows[i][col]);
            form.add(cell, g);
            if (col == 1) row++;
        }
        g.gridx = 0; g.gridy = row; g.gridwidth = 2;
        JPanel addressCell = new JPanel(); addressCell.setOpaque(false); addressCell.setLayout(new BoxLayout(addressCell, BoxLayout.Y_AXIS));
        JLabel addressLabel = label("Address", 12, INK, Font.BOLD); addressLabel.setAlignmentX(Component.LEFT_ALIGNMENT); address.setAlignmentX(Component.LEFT_ALIGNMENT);
        addressCell.add(addressLabel); addressCell.add(Box.createVerticalStrut(6)); addressCell.add(address);
        form.add(addressCell, g); row++;
        g.gridy = row; JPanel photo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)); photo.setOpaque(false);
        photo.add(btn("Choose photo", "PHOTO", false)); photoLabel.setForeground(MUTED); photo.add(photoLabel); form.add(photo, g);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 0)); actions.setOpaque(false);
        actions.add(btn("Cancel", "CANCEL_ENROLLMENT", false)); actions.add(btn("Save enrollment", "SAVE_STUDENT", true));
        JScrollPane formScroll = new JScrollPane(form); formScroll.setBorder(null); formScroll.setOpaque(false); formScroll.getViewport().setOpaque(false); formScroll.getVerticalScrollBar().setUnitIncrement(16);
        JPanel centeredForm = new JPanel(new GridBagLayout()); centeredForm.setOpaque(false);
        GridBagConstraints formConstraints = new GridBagConstraints(); formConstraints.gridx = 0; formConstraints.gridy = 0; formConstraints.weightx = 1; formConstraints.weighty = 1; formConstraints.fill = GridBagConstraints.BOTH; formConstraints.anchor = GridBagConstraints.CENTER;
        formScroll.setMaximumSize(new Dimension(1100, Integer.MAX_VALUE));
        centeredForm.add(formScroll, formConstraints);
        body.add(centeredForm, BorderLayout.CENTER); body.add(actions, BorderLayout.SOUTH); p.add(body, BorderLayout.CENTER); return p;
    }

    private JPanel datePicker() {
        JPanel picker = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        picker.setOpaque(false);
        picker.add(birthMonth); picker.add(birthDay); picker.add(birthYear);
        return picker;
    }

    private JPanel dashboard() {
        JPanel p = page("Workspace", "Student directory", "Search, review, and maintain enrolled student records.");
        JPanel content = new JPanel(new BorderLayout(0, 13)); content.setOpaque(false);
        JPanel toolbar = card(); toolbar.setLayout(new BorderLayout(10, 12)); toolbar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(13, 16, 13, 16)));
        search.setToolTipText("Search name, email, phone, or school");
        JPanel find = new JPanel(new BorderLayout(8, 0)); find.setOpaque(false); find.add(label("SEARCH STUDENTS", 11, MUTED, Font.BOLD), BorderLayout.WEST); find.add(search, BorderLayout.CENTER); find.add(btn("Search", "SEARCH", true), BorderLayout.EAST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); actions.setOpaque(false);
        actions.add(btn("Refresh", "REFRESH", false)); actions.add(btn("Enroll student", "ENROLL_PAGE", false)); actions.add(btn("Delete selected", "DELETE", false)); actions.add(btn("Log out", "LOGOUT", false));
        toolbar.add(find, BorderLayout.NORTH); toolbar.add(actions, BorderLayout.SOUTH);
        table.setRowHeight(34); table.setFont(new Font("SansSerif", Font.PLAIN, 12)); table.setForeground(INK); table.setGridColor(LINE); table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(224, 237, 255)); table.setSelectionForeground(NAVY); table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS); table.setFillsViewportHeight(true);
        table.setToolTipText("Click a student row to view the full profile and photo.");
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent event) {
                int viewRow = table.rowAtPoint(event.getPoint());
                if (viewRow < 0) return;
                int modelRow = table.convertRowIndexToModel(viewRow);
                Object value = tableModel.getValueAt(modelRow, 0);
                if (value instanceof Number) showStudentProfile(((Number) value).intValue());
            }
        });
        JTableHeader header = table.getTableHeader(); header.setFont(new Font("SansSerif", Font.BOLD, 12)); header.setForeground(NAVY); header.setBackground(new Color(247, 249, 252)); header.setReorderingAllowed(false); header.setPreferredSize(new Dimension(header.getWidth(), 38));
        int[] widths = {70, 240, 300, 120, 300};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        JPanel tableCard = new JPanel(new BorderLayout()); tableCard.setBackground(Color.WHITE); tableCard.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(5, 5, 5, 5)));
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(toolbar, BorderLayout.NORTH); content.add(tableCard, BorderLayout.CENTER); p.add(content, BorderLayout.CENTER); return p;
    }

    public void showPage(String name) { cl.show(pages, name); }
    public void message(String text) { JOptionPane.showMessageDialog(this, text, "Student Information System", JOptionPane.INFORMATION_MESSAGE); }
    public void showError(Throwable error) {
        error.printStackTrace();
        String summary = error.getClass().getSimpleName() + ": " +
                (error.getMessage() == null || error.getMessage().trim().isEmpty() ? "No error message was provided." : error.getMessage());
        StringWriter trace = new StringWriter();
        error.printStackTrace(new PrintWriter(trace));
        JTextArea details = new JTextArea(summary + "\n\nDetails:\n" + trace);
        details.setEditable(false);
        details.setCaretPosition(0);
        details.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(details);
        scroll.setPreferredSize(new Dimension(720, 280));
        JOptionPane.showMessageDialog(this, scroll, "Operation failed", JOptionPane.ERROR_MESSAGE);
    }
    public void showStudents(List<Student> students) {
        tableModel.setRowCount(0);
        studentsById.clear();
        for (Student s : students) {
            studentsById.put(s.getId(), s);
            tableModel.addRow(new Object[]{s.getId(), s.getName(), campusName(s.getSchool()), s.getYear(), s.getCourse()});
        }
    }

    private String campusName(String schoolName) {
        String prefix = "Northeastern Mindanao State University - ";
        return schoolName != null && schoolName.startsWith(prefix) ? schoolName.substring(prefix.length()) : schoolName;
    }

    private void showStudentProfile(int id) {
        Student student = studentsById.get(id);
        if (student == null) return;

        JPanel profile = new JPanel(new BorderLayout(18, 0));
        profile.setBackground(Color.WHITE);
        profile.setBorder(new EmptyBorder(18, 18, 18, 18));
        JLabel photo = new JLabel("No photo", SwingConstants.CENTER);
        photo.setPreferredSize(new Dimension(150, 175));
        photo.setOpaque(true); photo.setBackground(BG); photo.setForeground(MUTED);
        photo.setBorder(BorderFactory.createLineBorder(LINE));
        String path = student.getPhoto();
        if (path != null && !path.trim().isEmpty() && new File(path).isFile()) {
            ImageIcon original = new ImageIcon(path);
            Image scaled = original.getImage().getScaledInstance(150, 175, Image.SCALE_SMOOTH);
            photo.setIcon(new ImageIcon(scaled)); photo.setText("");
        }

        JPanel details = new JPanel(new GridLayout(0, 1, 0, 5));
        details.setOpaque(false);
        JLabel name = label(student.getName(), 21, NAVY, Font.BOLD);
        details.add(name);
        details.add(profileDetail("Student ID", String.valueOf(student.getId())));
        details.add(profileDetail("Age", String.valueOf(student.getAge())));
        details.add(profileDetail("Birthday", String.valueOf(student.getBirthday())));
        details.add(profileDetail("Campus", student.getSchool()));
        details.add(profileDetail("Year level", student.getYear()));
        details.add(profileDetail("Course", student.getCourse()));
        details.add(profileDetail("Email", student.getEmail()));
        details.add(profileDetail("Phone", student.getPhone()));
        details.add(profileDetail("Address", student.getAddress()));
        profile.add(photo, BorderLayout.WEST); profile.add(details, BorderLayout.CENTER);
        JOptionPane.showMessageDialog(this, profile, "Student profile", JOptionPane.PLAIN_MESSAGE);
    }

    private JPanel profileDetail(String title, String value) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        JLabel key = label(title, 12, MUTED, Font.BOLD);
        JLabel val = label(value == null || value.trim().isEmpty() ? "-" : value, 13, INK, Font.PLAIN);
        row.add(key, BorderLayout.WEST); row.add(val, BorderLayout.CENTER);
        return row;
    }
    public int selectedId() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
    }
}
