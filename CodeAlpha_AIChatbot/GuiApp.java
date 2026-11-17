import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Swing chat window with message bubbles, topic buttons and a typing indicator. */
public class GuiApp extends JFrame {
    private static final Color NAVY = new Color(15, 32, 64);
    private static final Color BG = new Color(238, 242, 247);
    private static final Color BLUE = new Color(0, 110, 200);
    private static final Color BOT_BUBBLE = Color.WHITE;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final ChatBot bot;
    private final Random random = new Random();
    private final JPanel messages = new JPanel();
    private final JScrollPane scroll;
    private final JTextField input = new JTextField();
    private final JLabel statusLabel = new JLabel("Online");
    private final JLabel statusDot = new JLabel("\u25CF");

    public GuiApp(ChatBot bot) {
        super("CodeBot - AI Chatbot | CodeAlpha");
        this.bot = bot;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(buildTop(), BorderLayout.NORTH);

        messages.setLayout(new BoxLayout(messages, BoxLayout.Y_AXIS));
        messages.setOpaque(false);
        ScrollablePanel wrapper = new ScrollablePanel(new BorderLayout());
        wrapper.setBackground(BG);
        wrapper.setBorder(new EmptyBorder(8, 4, 8, 4));
        wrapper.add(messages, BorderLayout.NORTH);
        scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);

        add(buildInputBar(), BorderLayout.SOUTH);

        addMessage(bot.getWelcomeMessage(), false);
        setSize(640, 760);
        setMinimumSize(new Dimension(520, 560));
        setLocationRelativeTo(null);
        SwingUtilities.invokeLater(input::requestFocusInWindow);
    }

    // ---------------- UI building ----------------

    private JComponent buildTop() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel avatar = new JLabel("CB", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BLUE);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setForeground(Color.WHITE);
        avatar.setFont(new Font("SansSerif", Font.BOLD, 15));
        avatar.setPreferredSize(new Dimension(44, 44));

        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        JLabel title = new JLabel(ChatBot.BOT_NAME + "  |  AI Assistant");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        statusRow.setOpaque(false);
        statusDot.setForeground(new Color(80, 210, 120));
        statusLabel.setForeground(new Color(190, 205, 230));
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusRow.add(statusDot);
        statusRow.add(statusLabel);
        titles.add(title);
        titles.add(statusRow);

        RoundButton clear = new RoundButton("Clear chat", new Color(45, 70, 120));
        clear.setPreferredSize(new Dimension(100, 32));
        clear.setFont(new Font("SansSerif", Font.BOLD, 12));
        clear.addActionListener(e -> clearChat());

        JPanel left = new JPanel(new BorderLayout(12, 0));
        left.setOpaque(false);
        left.add(avatar, BorderLayout.WEST);
        left.add(titles, BorderLayout.CENTER);
        header.add(left, BorderLayout.CENTER);
        header.add(clear, BorderLayout.EAST);

        // Quick topic buttons (first 6 topics from the knowledge base)
        List<Intent> topics = bot.getTopicIntents();
        int count = Math.min(6, topics.size());
        JPanel chips = new JPanel(new GridLayout(0, 3, 8, 8));
        chips.setBackground(Color.WHITE);
        chips.setBorder(new EmptyBorder(10, 14, 10, 14));
        for (int i = 0; i < count; i++) {
            final Intent intent = topics.get(i);
            JButton b = new JButton(intent.getTopic());
            b.setFocusPainted(false);
            b.setFont(new Font("SansSerif", Font.PLAIN, 12));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addActionListener(e -> sendTopic(intent));
            chips.add(b);
        }

        top.add(header, BorderLayout.NORTH);
        if (count > 0) top.add(chips, BorderLayout.CENTER);
        top.add(new JSeparator(), BorderLayout.SOUTH);
        return top;
    }

    private JComponent buildInputBar() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBackground(Color.WHITE);
        bar.setBorder(new EmptyBorder(10, 14, 12, 14));

        input.setFont(new Font("SansSerif", Font.PLAIN, 14));
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 208, 220)),
                new EmptyBorder(8, 12, 8, 12)));
        input.addActionListener(e -> sendFromInput());

        RoundButton send = new RoundButton("Send", BLUE);
        send.addActionListener(e -> sendFromInput());

        bar.add(input, BorderLayout.CENTER);
        bar.add(send, BorderLayout.EAST);
        return bar;
    }

    // ---------------- Chat logic ----------------

    private void sendFromInput() {
        String text = input.getText().trim();
        if (text.isEmpty()) return;
        input.setText("");
        addMessage(text, true);
        reply(bot.respond(text));
    }

    private void sendTopic(Intent intent) {
        addMessage(intent.getTopic(), true);
        reply(bot.respondToIntent(intent));
    }

    /** Shows "typing..." briefly, then the bot's answer. */
    private void reply(BotReply reply) {
        setStatus("typing...", new Color(255, 200, 80));
        Timer t = new Timer(450 + random.nextInt(450), e -> {
            addMessage(reply.getText(), false);
            setStatus("Online", new Color(80, 210, 120));
        });
        t.setRepeats(false);
        t.start();
    }

    private void clearChat() {
        messages.removeAll();
        addMessage(bot.getWelcomeMessage(), false);
    }

    private void setStatus(String text, Color dot) {
        statusLabel.setText(text);
        statusDot.setForeground(dot);
    }

    private void addMessage(String text, boolean fromUser) {
        String html = "<html><body style='width:300px'>" + escape(text).replace("\n", "<br>")
                + "<br><font size='2' color='" + (fromUser ? "#cfe3ff" : "#8a94a6") + "'>"
                + LocalTime.now().format(TIME) + "</font></body></html>";
        JLabel label = new JLabel(html);
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        label.setForeground(fromUser ? Color.WHITE : new Color(30, 35, 45));

        Bubble bubble = new Bubble(fromUser ? BLUE : BOT_BUBBLE, !fromUser);
        bubble.add(label, BorderLayout.CENTER);

        JPanel row = new JPanel(new FlowLayout(fromUser ? FlowLayout.RIGHT : FlowLayout.LEFT, 10, 4));
        row.setOpaque(false);
        row.add(bubble);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));

        messages.add(row);
        messages.revalidate();
        messages.repaint();
        SwingUtilities.invokeLater(() -> SwingUtilities.invokeLater(() -> {
            JScrollBar bar = scroll.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        }));
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ---------------- Small custom components ----------------

    /** Rounded chat bubble. */
    private static class Bubble extends JPanel {
        private final Color fill;
        private final boolean outline;

        Bubble(Color fill, boolean outline) {
            super(new BorderLayout());
            this.fill = fill;
            this.outline = outline;
            setOpaque(false);
            setBorder(new EmptyBorder(9, 14, 9, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            if (outline) {
                g2.setColor(new Color(215, 221, 232));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Flat rounded button with hover/pressed shading. */
    private static class RoundButton extends JButton {
        private final Color base;

        RoundButton(String text, Color base) {
            super(text);
            this.base = base;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("SansSerif", Font.BOLD, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(90, 40));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? base.darker().darker()
                    : getModel().isRollover() ? base.darker() : base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Panel that always matches the scroll pane's width (so bubbles align left/right). */
    private static class ScrollablePanel extends JPanel implements Scrollable {
        ScrollablePanel(LayoutManager lm) {
            super(lm);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
