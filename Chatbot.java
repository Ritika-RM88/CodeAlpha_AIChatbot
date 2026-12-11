import java.awt.BorderLayout;
import java.util.*;
import javax.swing.*;

public class Chatbot {

    // Training data: question -> answer (FAQs)
    private static final Map<String, String> FAQS = new LinkedHashMap<>();
    static {
        FAQS.put("hello hi hey", "Hello! How can I help you?");
        FAQS.put("how are you", "I am fine, thank you!");
        FAQS.put("what is your name", "I am a Java chatbot.");
        FAQS.put("what is java", "Java is an object-oriented programming language.");
        FAQS.put("what is oop", "OOP means Object-Oriented Programming: classes and objects.");
        FAQS.put("what is codealpha", "CodeAlpha offers internships, including Java Programming.");
        FAQS.put("what can you do", "I can answer questions about Java, OOP and CodeAlpha.");
        FAQS.put("thanks thank you", "You're welcome!");
        FAQS.put("bye goodbye", "Goodbye! Have a nice day.");
    }

    // Common words that carry little meaning
    private static final Set<String> STOP_WORDS = new HashSet<>(
            Arrays.asList("what", "is", "are", "the", "a", "an", "your", "me", "about", "can", "you"));

    // NLP: lowercase, remove punctuation, split into words
    private static Set<String> tokenize(String text) {
        String clean = text.toLowerCase().replaceAll("[^a-z0-9 ]", " ").trim();
        return new HashSet<>(Arrays.asList(clean.split("\\s+")));
    }

    // Rule-based matching: pick the FAQ with the highest score
    static String reply(String input) {
        Set<String> words = tokenize(input);
        String best = "Sorry, I don't understand. Ask me about Java, OOP or CodeAlpha.";
        int bestScore = 2; // needs at least one keyword match

        for (Map.Entry<String, String> faq : FAQS.entrySet()) {
            int score = 0;
            for (String word : tokenize(faq.getKey())) {
                if (words.contains(word)) {
                    score += STOP_WORDS.contains(word) ? 1 : 3;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = faq.getValue();
            }
        }
        return best;
    }

    // GUI chat window
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("AI Chatbot");
            JTextArea chat = new JTextArea("Bot: Hello! Ask me a question.\n");
            chat.setEditable(false);
            chat.setLineWrap(true);
            chat.setWrapStyleWord(true);

            JTextField input = new JTextField();
            JButton send = new JButton("Send");

            Runnable sendMessage = () -> {
                String text = input.getText().trim();
                if (text.isEmpty()) return;
                chat.append("You: " + text + "\n");
                chat.append("Bot: " + reply(text) + "\n");
                input.setText("");
            };
            send.addActionListener(e -> sendMessage.run());
            input.addActionListener(e -> sendMessage.run());

            JPanel bottom = new JPanel(new BorderLayout());
            bottom.add(input, BorderLayout.CENTER);
            bottom.add(send, BorderLayout.EAST);

            frame.add(new JScrollPane(chat), BorderLayout.CENTER);
            frame.add(bottom, BorderLayout.SOUTH);
            frame.setSize(450, 500);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}