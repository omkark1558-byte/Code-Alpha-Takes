import java.awt.*;
import java.io.IOException;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.ParseException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/** Swing front-end for the trading platform. */
public class GuiApp extends JFrame {
    private static final Color NAVY = new Color(15, 32, 64);
    private static final Color BG = new Color(245, 247, 250);
    private static final Color GREEN = new Color(22, 140, 70);
    private static final Color RED = new Color(200, 45, 45);
    private static final Color BLUE = new Color(0, 110, 200);

    private final Market market;
    private final TradingAccount account;
    private final DataStore store;

    private final DefaultTableModel marketModel = model("Symbol", "Company", "Price (Rs.)", "Change %");
    private final DefaultTableModel portfolioModel =
            model("Symbol", "Qty", "Avg Buy", "LTP", "Value", "P/L", "P/L %");
    private final DefaultTableModel historyModel =
            model("Time", "Type", "Symbol", "Qty", "Price", "Total");

    private final JTable marketTable = new JTable(marketModel);
    private final JTable portfolioTable = new JTable(portfolioModel);
    private final JTable historyTable = new JTable(historyModel);

    private final StatCard cashCard = new StatCard("CASH BALANCE");
    private final StatCard holdingsCard = new StatCard("HOLDINGS VALUE");
    private final StatCard totalCard = new StatCard("TOTAL VALUE");
    private final StatCard plCard = new StatCard("PROFIT / LOSS");

    private final JLabel selectedLabel = new JLabel("-");
    private final JLabel priceLabel = new JLabel("-");
    private final JLabel estimateLabel = new JLabel("-");
    private final JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1_000_000, 1));
    private final JLabel statusLabel = new JLabel("Welcome! Select a stock to start trading.");
    private final Timer liveTimer;

    public GuiApp(Market market, TradingAccount account, DataStore store) {
        super("CodeAlpha Stock Trading Platform");
        this.market = market;
        this.account = account;
        this.store = store;

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                save();
                dispose();
                System.exit(0);
            }
        });

        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        styleTable(marketTable);
        styleTable(portfolioTable);
        styleTable(historyTable);
        installRenderers();

        marketTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        portfolioTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        marketTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateTradePanel();
        });
        portfolioTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) selectInMarket(selectedPortfolioSymbol());
        });
        qtySpinner.addChangeListener(e -> updateTradePanel());

        liveTimer = new Timer(3000, e -> {
            market.simulatePriceUpdate();
            save();
            refreshAll();
        });

        refreshAll();
        setSize(1150, 700);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
    }

    // ---------------- UI building ----------------

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        JLabel title = new JLabel("Stock Trading Platform");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Virtual trading simulator  |  CodeAlpha Java Internship");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(170, 190, 220));
        titles.add(title);
        titles.add(sub);

        JPanel cards = new JPanel(new GridLayout(1, 4, 10, 0));
        cards.setOpaque(false);
        cards.add(cashCard);
        cards.add(holdingsCard);
        cards.add(totalCard);
        cards.add(plCard);

        header.add(titles, BorderLayout.WEST);
        header.add(cards, BorderLayout.CENTER);
        return header;
    }

    private JComponent buildCenter() {
        // Left: market
        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.setOpaque(false);
        left.setBorder(titled("Market"));
        left.add(new JScrollPane(marketTable), BorderLayout.CENTER);

        RoundButton refreshBtn = new RoundButton("Refresh Prices", BLUE);
        refreshBtn.addActionListener(e -> {
            market.simulatePriceUpdate();
            save();
            refreshAll();
            setStatus("Prices updated.", BLUE);
        });
        JToggleButton liveBtn = new JToggleButton("Live prices (3s)");
        liveBtn.addActionListener(e -> {
            if (liveBtn.isSelected()) {
                liveTimer.start();
                setStatus("Live price updates ON.", BLUE);
            } else {
                liveTimer.stop();
                setStatus("Live price updates OFF.", BLUE);
            }
        });
        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftButtons.setOpaque(false);
        leftButtons.add(refreshBtn);
        leftButtons.add(liveBtn);
        left.add(leftButtons, BorderLayout.SOUTH);

        // Right: trade panel + tabs
        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setOpaque(false);
        right.add(buildTradePanel(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Portfolio", new JScrollPane(portfolioTable));
        tabs.addTab("Transactions", new JScrollPane(historyTable));
        right.add(tabs, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.42);
        split.setBorder(new EmptyBorder(12, 12, 8, 12));
        split.setOpaque(false);
        return split;
    }

    private JComponent buildTradePanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(titled("Trade"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 8, 5, 8);
        c.anchor = GridBagConstraints.WEST;

        Font bold = new Font("SansSerif", Font.BOLD, 14);
        selectedLabel.setFont(bold);
        priceLabel.setFont(bold);
        estimateLabel.setFont(bold);

        addRow(p, c, 0, "Selected stock:", selectedLabel);
        addRow(p, c, 1, "Market price:", priceLabel);
        addRow(p, c, 2, "Quantity:", qtySpinner);
        qtySpinner.setPreferredSize(new Dimension(110, 28));
        addRow(p, c, 3, "Estimated total:", estimateLabel);

        RoundButton buy = new RoundButton("BUY", GREEN);
        RoundButton sell = new RoundButton("SELL", RED);
        buy.addActionListener(e -> trade(true));
        sell.addActionListener(e -> trade(false));
        JPanel btns = new JPanel(new GridLayout(1, 2, 10, 0));
        btns.setOpaque(false);
        btns.add(buy);
        btns.add(sell);
        c.gridx = 0;
        c.gridy = 4;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(10, 8, 8, 8);
        p.add(btns, c);
        return p;
    }

    private void addRow(JPanel p, GridBagConstraints c, int row, String label, JComponent comp) {
        c.gridy = row;
        c.gridwidth = 1;
        c.fill = GridBagConstraints.NONE;
        c.gridx = 0;
        p.add(new JLabel(label), c);
        c.gridx = 1;
        p.add(comp, c);
    }

    private JComponent buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(new EmptyBorder(6, 14, 6, 14));
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    private static TitledBorder titled(String text) {
        TitledBorder b = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 225)), " " + text + " ");
        b.setTitleFont(new Font("SansSerif", Font.BOLD, 13));
        return b;
    }

    private static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    private void styleTable(JTable t) {
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        t.setSelectionBackground(new Color(210, 228, 250));
        t.setSelectionForeground(Color.BLACK);
        t.setFillsViewportHeight(true);
        JTableHeader h = t.getTableHeader();
        h.setFont(new Font("SansSerif", Font.BOLD, 12));
        h.setReorderingAllowed(false);
    }

    private void installRenderers() {
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);

        DefaultTableCellRenderer signed = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean focus, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, focus, r, c);
                String s = String.valueOf(v);
                comp.setForeground(s.startsWith("-") ? RED : s.startsWith("+") ? GREEN : Color.DARK_GRAY);
                return comp;
            }
        };
        signed.setHorizontalAlignment(SwingConstants.RIGHT);

        DefaultTableCellRenderer typeRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean focus, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, focus, r, c);
                comp.setForeground("BUY".equals(v) ? GREEN : RED);
                return comp;
            }
        };

        marketTable.getColumnModel().getColumn(2).setCellRenderer(right);
        marketTable.getColumnModel().getColumn(3).setCellRenderer(signed);
        for (int c = 1; c <= 4; c++) portfolioTable.getColumnModel().getColumn(c).setCellRenderer(right);
        portfolioTable.getColumnModel().getColumn(5).setCellRenderer(signed);
        portfolioTable.getColumnModel().getColumn(6).setCellRenderer(signed);
        historyTable.getColumnModel().getColumn(1).setCellRenderer(typeRenderer);
        for (int c = 3; c <= 5; c++) historyTable.getColumnModel().getColumn(c).setCellRenderer(right);
    }

    // ---------------- Logic ----------------

    private void trade(boolean buy) {
        String symbol = selectedSymbol();
        if (symbol == null) {
            setStatus("Please select a stock from the market table first.", RED);
            return;
        }
        try {
            qtySpinner.commitEdit();
        } catch (ParseException ignored) { }
        int qty = (Integer) qtySpinner.getValue();
        try {
            Stock stock = market.getStock(symbol);
            Transaction t = buy ? account.buyStock(stock, qty) : account.sellStock(stock, qty);
            save();
            refreshAll();
            setStatus(String.format("%s %d x %s @ Rs. %,.2f  (Total Rs. %,.2f)",
                    buy ? "Bought" : "Sold", t.getQuantity(), t.getSymbol(), t.getPrice(), t.getTotal()),
                    buy ? GREEN : BLUE);
        } catch (TradeException ex) {
            setStatus(ex.getMessage(), RED);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Trade failed", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refreshAll() {
        String keep = selectedSymbol();

        marketModel.setRowCount(0);
        for (Stock s : market.getStocks()) {
            marketModel.addRow(new Object[]{s.getSymbol(), s.getName(),
                    String.format("%,.2f", s.getPrice()),
                    String.format("%+.2f%%", s.getChangePercent())});
        }
        selectInMarket(keep != null ? keep : (marketModel.getRowCount() > 0 ? (String) marketModel.getValueAt(0, 0) : null));

        portfolioModel.setRowCount(0);
        for (PortfolioItem i : account.getHoldings()) {
            double ltp = market.getStock(i.getSymbol()).getPrice();
            double value = ltp * i.getQuantity();
            double pl = value - i.getInvestedAmount();
            double plPct = i.getInvestedAmount() == 0 ? 0 : pl / i.getInvestedAmount() * 100;
            portfolioModel.addRow(new Object[]{i.getSymbol(), i.getQuantity(),
                    String.format("%,.2f", i.getAvgBuyPrice()), String.format("%,.2f", ltp),
                    String.format("%,.2f", value), String.format("%+,.2f", pl),
                    String.format("%+.2f%%", plPct)});
        }

        historyModel.setRowCount(0);
        for (int k = account.getHistory().size() - 1; k >= 0; k--) { // newest first
            Transaction t = account.getHistory().get(k);
            historyModel.addRow(new Object[]{t.getFormattedTime(), t.getType().toString(), t.getSymbol(),
                    t.getQuantity(), String.format("%,.2f", t.getPrice()), String.format("%,.2f", t.getTotal())});
        }

        double pl = account.getProfitLoss(market);
        cashCard.setValue(String.format("Rs. %,.2f", account.getCashBalance()), Color.WHITE);
        holdingsCard.setValue(String.format("Rs. %,.2f", account.getHoldingsValue(market)), Color.WHITE);
        totalCard.setValue(String.format("Rs. %,.2f", account.getTotalValue(market)), Color.WHITE);
        plCard.setValue(String.format("Rs. %+,.2f", pl),
                pl > 0 ? new Color(90, 220, 140) : pl < 0 ? new Color(255, 120, 120) : Color.WHITE);

        updateTradePanel();
    }

    private void updateTradePanel() {
        String sym = selectedSymbol();
        if (sym == null) {
            selectedLabel.setText("-");
            priceLabel.setText("-");
            estimateLabel.setText("-");
            return;
        }
        Stock s = market.getStock(sym);
        int qty = (Integer) qtySpinner.getValue();
        selectedLabel.setText(s.getSymbol() + " - " + s.getName());
        priceLabel.setText(String.format("Rs. %,.2f", s.getPrice()));
        estimateLabel.setText(String.format("Rs. %,.2f", s.getPrice() * qty));
    }

    private String selectedSymbol() {
        int r = marketTable.getSelectedRow();
        return r < 0 ? null : (String) marketModel.getValueAt(r, 0);
    }

    private String selectedPortfolioSymbol() {
        int r = portfolioTable.getSelectedRow();
        return r < 0 ? null : (String) portfolioModel.getValueAt(r, 0);
    }

    private void selectInMarket(String symbol) {
        if (symbol == null) return;
        for (int r = 0; r < marketModel.getRowCount(); r++) {
            if (symbol.equals(marketModel.getValueAt(r, 0))) {
                marketTable.setRowSelectionInterval(r, r);
                return;
            }
        }
    }

    private void save() {
        try {
            store.save(market, account);
        } catch (IOException e) {
            setStatus("Could not save data: " + e.getMessage(), RED);
        }
    }

    private void setStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    // ---------------- Small custom components ----------------

    /** Header card showing a title and a value. */
    private static class StatCard extends JPanel {
        private final JLabel valueLabel = new JLabel("-");

        StatCard(String title) {
            setLayout(new GridLayout(2, 1, 0, 2));
            setBackground(new Color(30, 52, 94));
            setBorder(new EmptyBorder(8, 14, 8, 14));
            JLabel t = new JLabel(title);
            t.setFont(new Font("SansSerif", Font.PLAIN, 11));
            t.setForeground(new Color(170, 190, 220));
            valueLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
            valueLabel.setForeground(Color.WHITE);
            add(t);
            add(valueLabel);
        }

        void setValue(String text, Color color) {
            valueLabel.setText(text);
            valueLabel.setForeground(color);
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
            setPreferredSize(new Dimension(130, 36));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = getModel().isPressed() ? base.darker().darker()
                    : getModel().isRollover() ? base.darker() : base;
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
