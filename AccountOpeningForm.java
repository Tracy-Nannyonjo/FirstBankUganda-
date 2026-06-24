package com.firstbank.ui;

import com.firstbank.db.DatabaseHelper;
import com.firstbank.model.*;
import com.firstbank.util.Validator;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * First Bank Uganda - New Account Opening Form.
 *
 * This is the single GUI class for the coursework. It is intentionally
 * kept as one class (rather than split across many small UI classes) so
 * that the layout logic is easy for any group member to follow during a
 * presentation - every Swing component used in the form is created and
 * wired up in buildUI(), and every validation/submit rule lives in
 * onSubmit().
 */
public class AccountOpeningForm extends JFrame {

    // ---- Personal details fields ----
    private JTextField firstNameField, lastNameField, ninField;
    private JTextField emailField, confirmEmailField, phoneField;
    private JPasswordField pinField, confirmPinField;

    // ---- Date of birth combo boxes ----
    private JComboBox<Integer> yearCombo;
    private JComboBox<String> monthCombo;
    private JComboBox<Integer> dayCombo;

    // ---- Account type / branch ----
    private ButtonGroup accountTypeGroup;
    private JRadioButton savingsRadio, currentRadio, fixedRadio, studentRadio, jointRadio;
    private JComboBox<String> branchCombo;

    // ---- Joint account extra field ----
    private JTextField secondNinField;
    private JLabel secondNinLabel;

    // ---- Deposit ----
    private JTextField depositField;

    // ---- Buttons & output ----
    private JButton submitButton, resetButton;
    private JTextArea summaryArea;

    // ---- Inline error labels (one per field, shown in red under the field) ----
    private JLabel firstNameError, lastNameError, ninError, emailError, confirmEmailError,
            phoneError, pinError, confirmPinError, dobError, accountTypeError,
            branchError, depositError, secondNinError;

    private static final String[] MONTH_NAMES = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };
    private static final String[] BRANCHES = {"Kampala", "Gulu", "Mbarara", "Jinja", "Mbale"};

    private DatabaseHelper db;

    public AccountOpeningForm() {
        super("First Bank Uganda - New Account Opening Form");
        try {
            db = new DatabaseHelper();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Could not connect to the database (accounts.accdb).\n" +
                    "The form will still validate input, but Submit will not be able to save.\n\n" +
                    "Details: " + e.getMessage(),
                    "Database Connection Warning", JOptionPane.WARNING_MESSAGE);
        }
        buildUI();
        wireEvents();
        refreshDayCombo(); // populate days correctly for the default Y/M selection
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 820);
        setLocationRelativeTo(null);
        setResizable(true);
    }

    // ------------------------------------------------------------------
    // UI CONSTRUCTION
    // ------------------------------------------------------------------

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("First Bank Uganda - New Account Opening Form", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        root.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        formPanel.add(buildPersonalDetailsPanel());
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(buildDobPanel());
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(buildAccountTypeAndBranchPanel());
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(buildDepositPanel());

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scrollPane, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout(6, 6));
        southPanel.add(buildButtonPanel(), BorderLayout.NORTH);
        southPanel.add(buildSummaryPanel(), BorderLayout.CENTER);
        root.add(southPanel, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildPersonalDetailsPanel() {
        JPanel panel = titledPanel("Personal Details");
        GridBagConstraints gbc = baseGbc();

        firstNameField = new JTextField(18);
        lastNameField = new JTextField(18);
        ninField = new JTextField(18);
        emailField = new JTextField(18);
        confirmEmailField = new JTextField(18);
        phoneField = new JTextField(18);
        pinField = new JPasswordField(18);
        confirmPinField = new JPasswordField(18);

        firstNameError = errorLabel();
        lastNameError = errorLabel();
        ninError = errorLabel();
        emailError = errorLabel();
        confirmEmailError = errorLabel();
        phoneError = errorLabel();
        pinError = errorLabel();
        confirmPinError = errorLabel();

        int row = 0;
        addFieldRow(panel, gbc, row++, "First Name:", firstNameField, firstNameError);
        addFieldRow(panel, gbc, row++, "Last Name:", lastNameField, lastNameError);
        addFieldRow(panel, gbc, row++, "National ID (NIN):", ninField, ninError);
        addFieldRow(panel, gbc, row++, "Email:", emailField, emailError);
        addFieldRow(panel, gbc, row++, "Confirm Email:", confirmEmailField, confirmEmailError);
        addFieldRow(panel, gbc, row++, "Phone Number (+256...):", phoneField, phoneError);
        addFieldRow(panel, gbc, row++, "PIN (4-6 digits):", pinField, pinError);
        addFieldRow(panel, gbc, row++, "Confirm PIN:", confirmPinField, confirmPinError);

        return panel;
    }

    private JPanel buildDobPanel() {
        JPanel panel = titledPanel("Date of Birth");
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));

        int currentYear = LocalDate.now().getYear();
        Integer[] years = new Integer[100];
        for (int i = 0; i < 100; i++) {
            years[i] = currentYear - i; // most recent first
        }
        yearCombo = new JComboBox<>(years);
        monthCombo = new JComboBox<>(MONTH_NAMES);
        dayCombo = new JComboBox<>(); // populated by refreshDayCombo()

        row.add(new JLabel("Year:"));
        row.add(yearCombo);
        row.add(new JLabel("Month:"));
        row.add(monthCombo);
        row.add(new JLabel("Day:"));
        row.add(dayCombo);

        dobError = errorLabel();
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(row, BorderLayout.NORTH);
        wrapper.add(dobError, BorderLayout.SOUTH);
        panel.add(wrapper);
        return panel;
    }

    private JPanel buildAccountTypeAndBranchPanel() {
        JPanel panel = titledPanel("Account Type & Branch");
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        savingsRadio = new JRadioButton("Savings (min 50,000)");
        currentRadio = new JRadioButton("Current (min 200,000)");
        fixedRadio = new JRadioButton("Fixed Deposit (min 1,000,000)");
        studentRadio = new JRadioButton("Student (min 10,000, age 18-25)");
        jointRadio = new JRadioButton("Joint (min 100,000, needs 2nd NIN)");

        accountTypeGroup = new ButtonGroup();
        accountTypeGroup.add(savingsRadio);
        accountTypeGroup.add(currentRadio);
        accountTypeGroup.add(fixedRadio);
        accountTypeGroup.add(studentRadio);
        accountTypeGroup.add(jointRadio);

        JPanel typeGrid = new JPanel(new GridLayout(0, 1, 4, 4));
        typeGrid.add(savingsRadio);
        typeGrid.add(currentRadio);
        typeGrid.add(fixedRadio);
        typeGrid.add(studentRadio);
        typeGrid.add(jointRadio);

        accountTypeError = errorLabel();

        // Second NIN field, only relevant/enabled for Joint accounts
        secondNinLabel = new JLabel("Second NIN (Joint accounts only):");
        secondNinField = new JTextField(18);
        secondNinField.setEnabled(false);
        secondNinError = errorLabel();
        JPanel secondNinRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        secondNinRow.add(secondNinLabel);
        secondNinRow.add(secondNinField);

        JPanel branchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        branchCombo = new JComboBox<>(BRANCHES);
        branchCombo.setSelectedIndex(-1); // force the user to actively choose
        branchError = errorLabel();
        branchRow.add(new JLabel("Branch:"));
        branchRow.add(branchCombo);

        inner.add(typeGrid);
        inner.add(accountTypeError);
        inner.add(secondNinRow);
        inner.add(secondNinError);
        inner.add(Box.createVerticalStrut(4));
        inner.add(branchRow);
        inner.add(branchError);

        panel.add(inner);
        return panel;
    }

    private JPanel buildDepositPanel() {
        JPanel panel = titledPanel("Opening Deposit");
        GridBagConstraints gbc = baseGbc();
        depositField = new JTextField(18);
        depositError = errorLabel();
        addFieldRow(panel, gbc, 0, "Opening Deposit (UGX):", depositField, depositError);
        return panel;
    }

    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        submitButton = new JButton("Submit");
        resetButton = new JButton("Reset");
        submitButton.setFont(submitButton.getFont().deriveFont(Font.BOLD));
        panel.add(submitButton);
        panel.add(resetButton);
        return panel;
    }

    private JPanel buildSummaryPanel() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Account Summary is Below:"));
        summaryArea = new JTextArea(5, 50);
        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setBackground(new Color(245, 245, 245));
        panel.add(new JScrollPane(summaryArea), BorderLayout.CENTER);
        return panel;
    }

    // ---- small layout helpers ----

    private JPanel titledPanel(String title) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    private GridBagConstraints baseGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 4, 3, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private JLabel errorLabel() {
        JLabel label = new JLabel(" ");
        label.setForeground(new Color(200, 0, 0));
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 11f));
        return label;
    }

    private void addFieldRow(JPanel panel, GridBagConstraints gbc, int row,
                              String labelText, JComponent field, JLabel errLabel) {
        JPanel rowPanel = new JPanel(new GridBagLayout());
        GridBagConstraints g = baseGbc();
        g.gridx = 0; g.gridy = 0;
        rowPanel.add(new JLabel(labelText), g);
        g.gridx = 1;
        rowPanel.add(field, g);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(rowPanel, BorderLayout.NORTH);
        wrap.add(errLabel, BorderLayout.SOUTH);
        panel.add(wrap);
    }

    // ------------------------------------------------------------------
    // EVENTS
    // ------------------------------------------------------------------

    private void wireEvents() {
        monthCombo.addActionListener(e -> refreshDayCombo());
        yearCombo.addActionListener(e -> refreshDayCombo());

        jointRadio.addItemListener(e -> secondNinField.setEnabled(jointRadio.isSelected()));
        // disabling the field for non-joint also visually clears any stale red error
        savingsRadio.addItemListener(e -> clearLabel(secondNinError));
        currentRadio.addItemListener(e -> clearLabel(secondNinError));
        fixedRadio.addItemListener(e -> clearLabel(secondNinError));
        studentRadio.addItemListener(e -> clearLabel(secondNinError));

        submitButton.addActionListener(e -> onSubmit());
        resetButton.addActionListener(e -> onReset());
    }

    /**
     * Rebuilds the Day combo box options based on the currently selected
     * Year and Month, correctly handling 28/29/30/31-day months and leap
     * years (part (a) requirement). Keeps the previously selected day if
     * it is still valid for the new month/year (e.g. switching from
     * January 31 to February keeps it at 28/29 instead of silently
     * jumping to day 1).
     */
    private void refreshDayCombo() {
        Integer previouslySelectedDay = (Integer) dayCombo.getSelectedItem();

        int year = (Integer) yearCombo.getSelectedItem();
        int month = monthCombo.getSelectedIndex() + 1; // combo is 0-indexed, months are 1-indexed
        int maxDay = Validator.daysInMonth(month, year);

        dayCombo.removeAllItems();
        for (int d = 1; d <= maxDay; d++) {
            dayCombo.addItem(d);
        }

        if (previouslySelectedDay != null && previouslySelectedDay <= maxDay) {
            dayCombo.setSelectedItem(previouslySelectedDay);
        } else {
            dayCombo.setSelectedItem(maxDay < previouslySelectedDay ? maxDay : 1);
        }
    }

    private void clearLabel(JLabel label) {
        label.setText(" ");
    }

    // ------------------------------------------------------------------
    // SUBMIT LOGIC (validation + polymorphic deposit check + persistence)
    // ------------------------------------------------------------------

    private void onSubmit() {
        clearAllErrors();
        List<String> problems = new ArrayList<>();

        // ---- Basic field validation ----
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String nin = ninField.getText().trim().toUpperCase();
        String email = emailField.getText().trim();
        String confirmEmail = confirmEmailField.getText().trim();
        String phone = phoneField.getText().trim();
        String pin = new String(pinField.getPassword()).trim();
        String confirmPin = new String(confirmPinField.getPassword()).trim();
        String depositText = depositField.getText().trim();

        check(Validator.validateName("First Name", firstName), firstNameError, problems);
        check(Validator.validateName("Last Name", lastName), lastNameError, problems);
        check(Validator.validateNin(nin), ninError, problems);
        check(Validator.validateEmail(email), emailError, problems);
        check(Validator.validateEmailMatch(email, confirmEmail), confirmEmailError, problems);
        check(Validator.validatePhone(phone), phoneError, problems);
        check(Validator.validatePin("PIN", pin), pinError, problems);
        check(Validator.validatePinMatch(pin, confirmPin), confirmPinError, problems);

        // ---- Account type selection ----
        String accountType = getSelectedAccountType();
        if (accountType == null) {
            String msg = "Please select exactly one Account Type.";
            accountTypeError.setText(msg);
            problems.add(msg);
        }

        // ---- Branch selection ----
        String branch = (String) branchCombo.getSelectedItem();
        if (branchCombo.getSelectedIndex() == -1) {
            String msg = "Please select a Branch.";
            branchError.setText(msg);
            problems.add(msg);
            branch = null;
        }

        // ---- Date of birth ----
        int year = (Integer) yearCombo.getSelectedItem();
        int month = monthCombo.getSelectedIndex() + 1;
        Integer dayObj = (Integer) dayCombo.getSelectedItem();
        int day = (dayObj != null) ? dayObj : 1;
        LocalDate dob;
        try {
            dob = LocalDate.of(year, month, day);
        } catch (Exception ex) {
            String msg = "Invalid Date of Birth selected.";
            dobError.setText(msg);
            problems.add(msg);
            dob = null;
        }

        int age = -1;
        if (dob != null) {
            age = java.time.Period.between(dob, LocalDate.now()).getYears();
            String ageMsg = Validator.validateAge(age, "Student".equals(accountType));
            if (ageMsg != null) {
                dobError.setText(ageMsg);
                problems.add(ageMsg);
            }
        }

        // ---- Second NIN (Joint accounts only) ----
        String secondNin = secondNinField.getText().trim().toUpperCase();

        // ---- Build the correct polymorphic Account subtype ----
        // This is the OOP/polymorphism requirement from part (e): the form
        // does not branch on "if accountType.equals(...)" for validation -
        // it builds the right subclass once, then calls the same abstract
        // methods (minimumDeposit(), extraValidation()) on it regardless
        // of which concrete type was chosen.
        Account account = null;
        if (accountType != null && dob != null) {
            account = createAccount(accountType, firstName, lastName, nin, email,
                    phone, pin, dob, branch, depositText, secondNin);
        }

        // ---- Deposit validation against the polymorphic minimum ----
        if (account != null) {
            String depositMsg = Validator.validateDeposit(depositText, account.minimumDeposit(), account.accountTypeName());
            if (depositMsg != null) {
                depositError.setText(depositMsg);
                problems.add(depositMsg);
            }

            // Extra per-subtype validation (Student age band, Joint second NIN)
            if (age >= 0) {
                String extraMsg = account.extraValidation(age);
                if (extraMsg != null) {
                    if (account instanceof JointAccount) {
                        secondNinError.setText(extraMsg);
                    } else {
                        dobError.setText(extraMsg);
                    }
                    problems.add(extraMsg);
                }
            }
        }

        // ---- Show errors, or save + display summary ----
        if (!problems.isEmpty()) {
            StringBuilder sb = new StringBuilder("Please fix the following before submitting:\n\n");
            for (String p : problems) {
                sb.append("\u2022 ").append(p).append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Form has errors", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // All valid from here on
        try {
            String accNum = (db != null)
                    ? db.generateAccountNumber(branch, year)
                    : fallbackAccountNumber(branch, year);
            account.setAccountNumber(accNum);

            if (db != null) {
                db.saveAccount(account);
            }

            summaryArea.setText(account.toSummaryString());
            JOptionPane.showMessageDialog(this,
                    "Account created successfully!\n\n" + account.toSummaryString(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "The form was valid, but saving to the database failed:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Builds the concrete Account subclass matching the selected radio button. */
    private Account createAccount(String type, String firstName, String lastName, String nin,
                                   String email, String phone, String pin, LocalDate dob,
                                   String branch, String depositText, String secondNin) {
        double deposit = 0;
        try {
            deposit = Double.parseDouble(depositText.replace(",", ""));
        } catch (NumberFormatException ignored) {
            // leave as 0; validateDeposit() will already have flagged this as a problem
        }

        switch (type) {
            case "Savings":
                return new SavingsAccount(firstName, lastName, nin, email, phone, pin, dob, branch, deposit);
            case "Current":
                return new CurrentAccount(firstName, lastName, nin, email, phone, pin, dob, branch, deposit);
            case "Fixed Deposit":
                return new FixedDepositAccount(firstName, lastName, nin, email, phone, pin, dob, branch, deposit);
            case "Student":
                return new StudentAccount(firstName, lastName, nin, email, phone, pin, dob, branch, deposit);
            case "Joint":
                return new JointAccount(firstName, lastName, nin, email, phone, pin, dob, branch, deposit, secondNin);
            default:
                return null;
        }
    }

    private String getSelectedAccountType() {
        if (savingsRadio.isSelected()) return "Savings";
        if (currentRadio.isSelected()) return "Current";
        if (fixedRadio.isSelected()) return "Fixed Deposit";
        if (studentRadio.isSelected()) return "Student";
        if (jointRadio.isSelected()) return "Joint";
        return null;
    }

    /** Used only if the DB connection failed, so the form is still demoable offline. */
    private int fallbackCounter = 0;
    private String fallbackAccountNumber(String branch, int year) {
        fallbackCounter++;
        String code;
        switch (branch) {
            case "Kampala": code = "KLA"; break;
            case "Gulu": code = "GUL"; break;
            case "Mbarara": code = "MBR"; break;
            case "Jinja": code = "JJA"; break;
            case "Mbale": code = "MBL"; break;
            default: code = "GEN";
        }
        return code + "-" + year + "-" + String.format("%06d", fallbackCounter);
    }

    private void check(String message, JLabel label, List<String> problems) {
        if (message != null) {
            label.setText(message);
            problems.add(message);
        }
    }

    private void clearAllErrors() {
        JLabel[] all = {firstNameError, lastNameError, ninError, emailError, confirmEmailError,
                phoneError, pinError, confirmPinError, dobError, accountTypeError,
                branchError, depositError, secondNinError};
        for (JLabel l : all) {
            l.setText(" ");
        }
    }

    private void onReset() {
        firstNameField.setText("");
        lastNameField.setText("");
        ninField.setText("");
        emailField.setText("");
        confirmEmailField.setText("");
        phoneField.setText("");
        pinField.setText("");
        confirmPinField.setText("");
        depositField.setText("");
        secondNinField.setText("");
        accountTypeGroup.clearSelection();
        branchCombo.setSelectedIndex(-1);
        yearCombo.setSelectedIndex(0);
        monthCombo.setSelectedIndex(0);
        refreshDayCombo();
        secondNinField.setEnabled(false);
        summaryArea.setText("");
        clearAllErrors();
    }

    // ------------------------------------------------------------------
    // MAIN
    // ------------------------------------------------------------------

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { }
            new AccountOpeningForm().setVisible(true);
        });
    }
}
