package part1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * ChatMenu provides the main interface for the QuickChat application.
 * It allows users to send messages, view recent messages, and exit the application.
 */
public class ChatMenu extends JFrame {
    private JButton btnSendMessages;
    private JButton btnShowRecent;
    private JButton btnExit;
    private JLabel lblWelcome;
    private MessageStorage messageStorage;

    /**
     * Constructor for the ChatMenu
     */
    public ChatMenu() {
        initComponents();
        // Initialize message storage for handling messages
        messageStorage = new MessageStorage();
    }

    /**
     * Initializes the UI components
     */
    private void initComponents() {
        // Setup the frame
        setTitle("QuickChat Menu");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create components
        lblWelcome = new JLabel("Welcome to QuickChat");
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 18));
        lblWelcome.setHorizontalAlignment(SwingConstants.CENTER);

        btnSendMessages = new JButton("Send Messages");
        btnShowRecent = new JButton("Show Recent Messages");
        btnExit = new JButton("Exit");

        // Set layout
        setLayout(new BorderLayout());
        add(lblWelcome, BorderLayout.NORTH);

        // Add buttons to a panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(3, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        buttonPanel.add(btnSendMessages);
        buttonPanel.add(btnShowRecent);
        buttonPanel.add(btnExit);

        add(buttonPanel, BorderLayout.CENTER);

        // Add action listeners
        btnSendMessages.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSendMessages();
            }
        });

        btnShowRecent.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showReportMenu(); // Call the report menu
            }
        });

        btnExit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
    }

    /**
     * Handles the process of sending messages
     */
    private void handleSendMessages() {
        // Ask how many messages the user wants to send
        String input = JOptionPane.showInputDialog(this,
                "How many messages would you like to send?",
                "Number of Messages",
                JOptionPane.QUESTION_MESSAGE);

        // Validate input
        if (input == null) {
            return; // User canceled
        }

        int numMessages;
        try {
            numMessages = Integer.parseInt(input);
            if (numMessages <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a positive number.",
                        "Invalid Input",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid number.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Process each message
        int messagesSent = 0;
        int currentMessageNumber = messageStorage.getNextMessageNumber();

        for (int i = 0; i < numMessages; i++) {
            // Check if we've reached the limit
            if (messagesSent >= numMessages) {
                JOptionPane.showMessageDialog(this,
                        "You've reached your message limit of " + numMessages,
                        "Limit Reached",
                        JOptionPane.INFORMATION_MESSAGE);
                break;
            }

            // Get recipient
            String recipient = JOptionPane.showInputDialog(this,
                    "Message " + (i+1) + " of " + numMessages + "\nEnter recipient:",
                    "Message Recipient",
                    JOptionPane.QUESTION_MESSAGE);

            if (recipient == null || recipient.trim().isEmpty()) {
                // User canceled or entered empty recipient
                int choice = JOptionPane.showConfirmDialog(this,
                        "Skip this message?",
                        "Skip Message",
                        JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    continue;
                } else {
                    i--; // Retry this message
                    continue;
                }
            }

            // Get message content
            String content = JOptionPane.showInputDialog(this,
                    "Message " + (i+1) + " of " + numMessages + "\nEnter message content (max 250 chars):",
                    "Message Content",
                    JOptionPane.QUESTION_MESSAGE);

            if (content == null) {
                // User canceled
                int choice = JOptionPane.showConfirmDialog(this,
                        "Skip this message?",
                        "Skip Message",
                        JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    continue;
                } else {
                    i--; // Retry this message
                    continue;
                }
            }

            // Create message
            Message message = new Message(currentMessageNumber++, recipient, content);

            // Show message and ask what to do with it
            String[] options = {"Send", "Store", "Discard"};
            int choice = JOptionPane.showOptionDialog(this,
                    message.toString() + "\n\nWhat would you like to do with this message?",
                    "Message Created",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]);

            switch (choice) {
                case 0: // Send
                    message.setStatus("Sent");
                    messageStorage.addMessage(message);
                    messageStorage.saveMessages();
                    JOptionPane.showMessageDialog(this,
                            "Message sent successfully!",
                            "Message Sent",
                            JOptionPane.INFORMATION_MESSAGE);
                    messagesSent++;
                    break;
                case 1: // Store
                    message.setStatus("Stored");
                    messageStorage.addMessage(message);
                    messageStorage.saveMessages();
                    JOptionPane.showMessageDialog(this,
                            "Message stored for later sending.",
                            "Message Stored",
                            JOptionPane.INFORMATION_MESSAGE);
                    messagesSent++;
                    break;
                case 2: // Discard
                    message.setStatus("Discarded");
                    // Note: We don't save discarded messages to storage
                    JOptionPane.showMessageDialog(this,
                            "Message discarded.",
                            "Message Discarded",
                            JOptionPane.INFORMATION_MESSAGE);
                    break;
                default: // User closed dialog
                    message.setStatus("Discarded");
                    JOptionPane.showMessageDialog(this,
                            "Message discarded.",
                            "Message Discarded",
                            JOptionPane.INFORMATION_MESSAGE);
                    break;
            }
        }

        // Final summary
        if (messagesSent > 0) {
            JOptionPane.showMessageDialog(this,
                    "You have sent/stored " + messagesSent + " message(s).",
                    "Message Summary",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showReportMenu() {
        JFrame reportFrame = new JFrame("Message Reports");
        reportFrame.setSize(400, 350);
        reportFrame.setLocationRelativeTo(null);
        reportFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel reportPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.anchor = GridBagConstraints.CENTER;

        JButton showAllMessagesButton = new JButton("Show All Messages");
        showAllMessagesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAllMessages();
            }
        });
        reportPanel.add(showAllMessagesButton, gbc);

        JButton showSentMessagesButton = new JButton("Show Sent Messages");
        showSentMessagesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showMessagesByStatus("Sent");
            }
        });
        reportPanel.add(showSentMessagesButton, gbc);

        JButton showStoredMessagesButton = new JButton("Show Stored Messages");
        showStoredMessagesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showMessagesByStatus("Stored");
            }
        });
        reportPanel.add(showStoredMessagesButton, gbc);

        JButton searchByRecipientButton = new JButton("Search by Recipient");
        searchByRecipientButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String recipient = JOptionPane.showInputDialog(null, "Enter recipient name to search:");
                if (recipient != null && !recipient.trim().isEmpty()) {
                    searchMessagesByRecipient(recipient.trim());
                } else {
                    JOptionPane.showMessageDialog(null, "Recipient name cannot be empty.");
                }
            }
        });
        reportPanel.add(searchByRecipientButton, gbc);

        JButton showMessageHashButton = new JButton("Show Message Hashes");
        showMessageHashButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showMessageHashes();
            }
        });
        reportPanel.add(showMessageHashButton, gbc);

        reportFrame.add(reportPanel);
        reportFrame.setVisible(true);
    }

    private void showAllMessages() {
        List<Message> messages = messageStorage.getMessages();
        if (messages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No messages found.");
            return;
        }

        StringBuilder report = new StringBuilder();
        report.append("=== ALL MESSAGES ===\n\n");
        for (Message message : messages) {
            report.append("Message #").append(message.getMessageNumber()).append("\n");
            report.append("ID: ").append(message.getMessageId()).append("\n");
            report.append("To: ").append(message.getRecipient()).append("\n");
            report.append("Content: ").append(message.getContent()).append("\n");
            report.append("Status: ").append(message.getStatus()).append("\n");
            report.append("Hash: ").append(message.getContentHash().substring(0, 15)).append("...\n");
            report.append("----------------------------\n");
        }

        // Display in a scrollable text area
        JTextArea textArea = new JTextArea(report.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));
        
        JOptionPane.showMessageDialog(null, scrollPane, "All Messages", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showMessagesByStatus(String status) {
        List<Message> messages = messageStorage.getMessages();
        List<Message> filteredMessages = messages.stream()
                .filter(msg -> status.equals(msg.getStatus()))
                .toList();

        if (filteredMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No " + status.toLowerCase() + " messages found.");
            return;
        }

        StringBuilder report = new StringBuilder();
        report.append("=== ").append(status.toUpperCase()).append(" MESSAGES ===\n\n");
        for (Message message : filteredMessages) {
            report.append("Message #").append(message.getMessageNumber()).append("\n");
            report.append("ID: ").append(message.getMessageId()).append("\n");
            report.append("To: ").append(message.getRecipient()).append("\n");
            report.append("Content: ").append(message.getContent()).append("\n");
            report.append("Hash: ").append(message.getContentHash().substring(0, 15)).append("...\n");
            report.append("----------------------------\n");
        }

        JTextArea textArea = new JTextArea(report.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));
        
        JOptionPane.showMessageDialog(null, scrollPane, status + " Messages", JOptionPane.INFORMATION_MESSAGE);
    }

    private void searchMessagesByRecipient(String recipient) {
        List<Message> messages = messageStorage.getMessages();
        List<Message> filteredMessages = messages.stream()
                .filter(msg -> msg.getRecipient().toLowerCase().contains(recipient.toLowerCase()))
                .toList();

        if (filteredMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No messages found for recipient: " + recipient);
            return;
        }

        StringBuilder report = new StringBuilder();
        report.append("=== MESSAGES FOR: ").append(recipient.toUpperCase()).append(" ===\n\n");
        for (Message message : filteredMessages) {
            report.append("Message #").append(message.getMessageNumber()).append("\n");
            report.append("ID: ").append(message.getMessageId()).append("\n");
            report.append("To: ").append(message.getRecipient()).append("\n");
            report.append("Content: ").append(message.getContent()).append("\n");
            report.append("Status: ").append(message.getStatus()).append("\n");
            report.append("----------------------------\n");
        }

        JTextArea textArea = new JTextArea(report.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));
        
        JOptionPane.showMessageDialog(null, scrollPane, "Messages for " + recipient, JOptionPane.INFORMATION_MESSAGE);
    }

    private void showMessageHashes() {
        List<Message> messages = messageStorage.getMessages();
        if (messages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No messages found.");
            return;
        }

        StringBuilder report = new StringBuilder();
        report.append("=== MESSAGE HASHES ===\n\n");
        for (Message message : messages) {
            report.append("Message #").append(message.getMessageNumber()).append("\n");
            report.append("To: ").append(message.getRecipient()).append("\n");
            report.append("Content Preview: ").append(
                message.getContent().length() > 30 ? 
                message.getContent().substring(0, 30) + "..." : 
                message.getContent()
            ).append("\n");
            report.append("Full Hash: ").append(message.getContentHash()).append("\n");
            report.append("----------------------------\n");
        }

        JTextArea textArea = new JTextArea(report.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));
        
        JOptionPane.showMessageDialog(null, scrollPane, "Message Hashes", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Main method for testing the ChatMenu independently
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ChatMenu().setVisible(true);
            }
        });
    }
}