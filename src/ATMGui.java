    import javax.swing.*;
    import java.awt.*;
    import java.text.SimpleDateFormat;
    import java.util.ArrayList;
    import java.util.Date;

    public class ATMGui extends JFrame {


        // ----- account data (stored in variables, resets when program closes) -----
        private String fullName = "";
        private String pin = "";
        private String cardNumber = "";
        private double balance = 0;
        private boolean accountCreated = false;     // is there an account yet?
        private boolean loggedIn = false;           // did the user enter the correct PIN?
        private ArrayList<String> history = new ArrayList<>();   // list of past transactions
        private int receiptCount = 0;               // used for the receipt reference number
        private String pendingAction = "";          // the button the user clicked before creating an account

        // ----- screens (CardLayout lets us switch between panels) -----
        private CardLayout cards = new CardLayout();
        private JPanel mainPanel = new JPanel(cards);

        // ----- input fields -----
        private JTextField nameField = new JTextField(15);
        private JPasswordField newPinField = new JPasswordField(15);
        private JTextField claimField = new JTextField(15);

        public ATMGui() {
            setTitle("ATM");
            setSize(420, 460);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setLocationRelativeTo(null);            // center the window

            mainPanel.add(buildMenuPanel(), "menu");
            mainPanel.add(buildCreatePanel(), "create");
            mainPanel.add(buildClaimPanel(), "claim");

            add(mainPanel);
            cards.show(mainPanel, "menu");          // the menu is the first thing they see
        }

        // ================= SCREEN 1: MAIN MENU =================
        private JPanel buildMenuPanel() {
            JPanel panel = new JPanel(new GridLayout(7, 1, 10, 10));
            panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

            JLabel title = new JLabel("ATM", SwingConstants.CENTER);
            title.setFont(new Font("Arial", Font.BOLD, 28));
            panel.add(title);

            panel.add(makeMenuButton("Cash Deposit", "Deposit money to your account.", "deposit"));
            panel.add(makeMenuButton("Balance Inquiry", "Displays the current account balance.", "balance"));
            panel.add(makeMenuButton("Cash Withdrawal", "Allows users to withdraw money.", "withdraw"));
            panel.add(makeMenuButton("Transaction History", "Displays previous transactions.", "history"));
            panel.add(makeMenuButton("Logout", "Safely ends the ATM session.", "logout"));
            System.out.println("ERNIE HECHANOVA");
            return panel;
        }

        // helper: makes one menu button
        private JButton makeMenuButton(String text, String tip, String action) {
            JButton button = new JButton(text);
            button.setFont(new Font("Arial", Font.PLAIN, 16));
            button.setToolTipText(tip);
            button.addActionListener(e -> handleAction(action));   // when clicked, run handleAction
            return button;
        }

        // ================= SCREEN 2: CREATE ACCOUNT =================
        private JPanel buildCreatePanel() {
            JPanel panel = new JPanel(new GridLayout(6, 1, 10, 10));
            panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

            JLabel title = new JLabel("Create Account", SwingConstants.CENTER);
            title.setFont(new Font("Arial", Font.BOLD, 22));
            panel.add(title);

            panel.add(new JLabel("Full name:"));
            panel.add(nameField);
            panel.add(new JLabel("Password/Pin:"));
            panel.add(newPinField);

            JButton createButton = new JButton("Create Account");
            createButton.addActionListener(e -> createAccount());
            panel.add(createButton);
            return panel;
        }

        // ================= SCREEN 3: CLAIM CARD =================
        private JPanel buildClaimPanel() {
            JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
            panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

            JLabel success = new JLabel("<html><center>Account successfully created -<br>Please claim your card number</center></html>",
                    SwingConstants.CENTER);
            success.setFont(new Font("Arial", Font.BOLD, 16));
            panel.add(success);

            panel.add(new JLabel("Type claim to claim:"));
            panel.add(claimField);

            JButton claimButton = new JButton("Claim");
            claimButton.addActionListener(e -> claimCard());
            panel.add(claimButton);
            return panel;
        }

        // ================= BUTTON LOGIC =================

        // runs when any menu button is clicked
        private void handleAction(String action) {
            if (action.equals("logout")) {
                loggedIn = false;
                JOptionPane.showMessageDialog(this, "You have been logged out. Thank you!");
                return;
            }

            pendingAction = action;                 // remember what they wanted to do

            if (!accountCreated) {                  // no account yet -> go create one
                JOptionPane.showMessageDialog(this, "No account found. Please create an account first.");
                cards.show(mainPanel, "create");
                return;
            }

            if (!loggedIn && !askPin()) {           // ask for PIN; stop if they fail
                return;
            }

            runAction(action);
        }

        // saves the new account
        private void createAccount() {
            String name = nameField.getText().trim();
            String newPin = new String(newPinField.getPassword());

            if (name.isEmpty() || newPin.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in your full name and PIN.");
                return;
            }

            fullName = name;
            pin = newPin;

            // make a random 12-digit card number
            long number = 100000000000L + (long) (Math.random() * 900000000000L);
            cardNumber = String.valueOf(number);

            nameField.setText("");
            newPinField.setText("");
            claimField.setText("");
            cards.show(mainPanel, "claim");
        }

        // user must type "claim" to get the card number
        private void claimCard() {
            if (!claimField.getText().trim().equalsIgnoreCase("claim")) {
                JOptionPane.showMessageDialog(this, "Please type the word: claim");
                return;
            }

            accountCreated = true;
            JOptionPane.showMessageDialog(this, "Your card number: " + cardNumber);
            cards.show(mainPanel, "menu");

            // continue to what they originally wanted, but they must enter the PIN first
            if (askPin()) {
                runAction(pendingAction);
            }
        }

        // asks for the PIN (3 tries). Returns true if correct.
        private boolean askPin() {
            for (int tries = 1; tries <= 3; tries++) {
                JPasswordField pinInput = new JPasswordField();
                int result = JOptionPane.showConfirmDialog(this, pinInput, "Please enter your pin:",
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

                if (result != JOptionPane.OK_OPTION) {
                    return false;                   // they pressed Cancel
                }

                String entered = new String(pinInput.getPassword());
                if (entered.equals(pin)) {
                    loggedIn = true;
                    JOptionPane.showMessageDialog(this, "Welcome, " + fullName + "!");
                    return true;
                }
                JOptionPane.showMessageDialog(this, "Wrong pin. Tries left: " + (3 - tries));
            }
            JOptionPane.showMessageDialog(this, "Too many wrong tries. Returning to menu.");
            return false;
        }

        // runs the chosen transaction
        private void runAction(String action) {
            if (action.equals("deposit")) {
                deposit();
            } else if (action.equals("withdraw")) {
                withdraw();
            } else if (action.equals("balance")) {
                JOptionPane.showMessageDialog(this, String.format("Current balance: PHP %,.2f", balance));
            } else if (action.equals("history")) {
                showHistory();
            }
        }

        // ================= TRANSACTIONS =================

        private void deposit() {
            double amount = askAmount("Cash Deposit");
            if (amount < 0) return;                 // cancelled or invalid

            balance = balance + amount;
            showReceipt("DEPOSIT", amount);
        }

        private void withdraw() {
            double amount = askAmount("Cash Withdrawal");
            if (amount < 0) return;

            if (amount > balance) {
                JOptionPane.showMessageDialog(this, "Insufficient balance.");
                return;
            }

            balance = balance - amount;
            showReceipt("WITHDRAWAL", amount);
        }

        // asks the user for an amount. Returns -1 if cancelled or invalid.
        private double askAmount(String title) {
            String text = JOptionPane.showInputDialog(this, "Enter amount:", title, JOptionPane.PLAIN_MESSAGE);
            if (text == null) return -1;            // pressed Cancel

            try {
                double amount = Double.parseDouble(text.trim());
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Invalid amount.");
                    return -1;
                }
                return amount;
            } catch (NumberFormatException e) {     // they typed letters
                JOptionPane.showMessageDialog(this, "Please enter numbers only.");
                return -1;
            }
        }

        // ================= RECEIPT & HISTORY =================

        private void showReceipt(String type, double amount) {
            receiptCount++;
            String date = new SimpleDateFormat("MMM dd, yyyy hh:mm:ss a").format(new Date());
            String maskedCard = "**** **** " + cardNumber.substring(8);   // show only last 4 digits

            String receipt =
                    "================================\n" +
                            "          ATM RECEIPT\n" +
                            "================================\n" +
                            "Date    : " + date + "\n" +
                            "Ref No. : " + String.format("%06d", receiptCount) + "\n" +
                            "Name    : " + fullName + "\n" +
                            "Card    : " + maskedCard + "\n" +
                            "--------------------------------\n" +
                            "Type    : " + type + "\n" +
                            String.format("Amount  : PHP %,.2f%n", amount) +
                            String.format("Balance : PHP %,.2f%n", balance) +
                            "================================\n" +
                            "    Thank you for banking!\n";

            // save a short line to the transaction history
            history.add(String.format("%s | %-10s | PHP %,.2f | Balance: PHP %,.2f", date, type, amount, balance));

            JTextArea area = new JTextArea(receipt);
            area.setFont(new Font("Monospaced", Font.PLAIN, 14));
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, area, "Receipt", JOptionPane.PLAIN_MESSAGE);
        }

        private void showHistory() {
            String text;
            if (history.isEmpty()) {
                text = "No transactions yet.";
            } else {
                text = String.join("\n", history);
            }

            JTextArea area = new JTextArea(text, 10, 45);
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Transaction History", JOptionPane.PLAIN_MESSAGE);
        }

        // ================= START THE PROGRAM =================
        public static void main(String[] args) {
            SwingUtilities.invokeLater(() -> new ATMGui().setVisible(true));
        }
    }