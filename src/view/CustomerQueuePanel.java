
package view;

import model.Customer;
import model.CustomerQueue;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/** Displays the current queue of customers waiting to be served. */
public class CustomerQueuePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> queueList = new JList<>(listModel);
    private final JTextField searchField = new JTextField(13);
    private final JButton searchButton = new RoundedButton("Search");
    private final JButton clearButton = new RoundedButton("Clear");
    private final JLabel resultLabel = new JLabel(" ");

    private CustomerQueue currentCustomerQueue;

    /**
     * Creates the panel that lists the customers waiting in the queue.
     */
    public CustomerQueuePanel() {

        setLayout(new BorderLayout(8, 8));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(new Color(226, 232, 240), 14),
            new EmptyBorder(10, 10, 10, 10)
        ));

        queueList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        queueList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        queueList.setFixedCellHeight(34);
        queueList.setBackground(Color.WHITE);
        queueList.setForeground(new Color(51, 65, 85));
        queueList.setSelectionBackground(new Color(219, 234, 254));
        queueList.setSelectionForeground(new Color(30, 64, 175));
        queueList.setBorder(new EmptyBorder(5, 5, 5, 5));

        searchField.setPreferredSize(new Dimension(145, 34));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchField.setForeground(new Color(30, 41, 59));
        searchField.setBackground(new Color(248, 250, 252));
        searchField.setCaretColor(new Color(37, 99, 235));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(new Color(203, 213, 225), 10),
            new EmptyBorder(5, 9, 5, 9)
        ));

        styleButton(searchButton);
        styleButton(clearButton);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 7));
        searchPanel.setBackground(Color.WHITE);

        JLabel searchLabel = new JLabel("Find customer");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        searchLabel.setForeground(new Color(71, 85, 105));

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);

        resultLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        resultLabel.setForeground(new Color(100, 116, 139));
        resultLabel.setBorder(new EmptyBorder(5, 8, 3, 5));

        JScrollPane scrollPane = new JScrollPane(queueList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);

        add(searchPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(resultLabel, BorderLayout.SOUTH);

        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                displayCustomers();
            }
        });

        searchField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                displayCustomers();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                displayCustomers();
            }
        });

    }

    /**
     * Redisplays the queue so that it matches the current contents of the
     * given CustomerQueue, in queue order.
     *
     * @param customerQueue the queue to display
     */
    public void refresh(CustomerQueue customerQueue) {
        currentCustomerQueue = customerQueue;
        displayCustomers();
    }

    private void displayCustomers() {

        listModel.clear();

        if (currentCustomerQueue == null) {
            resultLabel.setText("No customer queue available.");
            return;
        }

        List<Customer> customers = currentCustomerQueue.getQueueSnapshot();
        String searchText = searchField.getText().trim().toLowerCase();
        int matchCount = 0;

        for (Customer customer : customers) {

            String name = customer.getName().toLowerCase();
            String sequence = String.valueOf(customer.getSequenceNumber());
            String parcelId = customer.getParcelId().toLowerCase();

            if (searchText.isEmpty()
                    || name.contains(searchText)
                    || sequence.equals(searchText)
                    || parcelId.contains(searchText)) {

                listModel.addElement(
                    "  " + customer.getSequenceNumber()
                    + "   |   " + customer.getName()
                    + "   |   Parcel: " + customer.getParcelId()
                );

                matchCount++;
            }
        }

        if (matchCount == 0) {
            listModel.addElement("No matching customers found.");
            resultLabel.setText("No results found.");
        } else {
            resultLabel.setText(
                "Showing " + matchCount + " of " + customers.size() + " customers"
            );
        }
    }

    private void styleButton(JButton button) {

        button.setPreferredSize(new Dimension(85, 34));
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setBackground(new Color(37, 99, 235));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private static class RoundedButton extends JButton {

        private static final long serialVersionUID = 1L;

        private RoundedButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            Color buttonColor = getBackground();

            if (getModel().isPressed()) {
                buttonColor = buttonColor.darker();
            } else if (getModel().isRollover()) {
                buttonColor = buttonColor.brighter();
            }

            g2.setColor(buttonColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();

            super.paintComponent(g);
        }
    }

    private static class RoundedBorder extends LineBorder {

        private static final long serialVersionUID = 1L;

        private final int radius;

        private RoundedBorder(Color color, int radius) {
            super(color, 1, true);
            this.radius = radius;
        }

        @Override
        public void paintBorder(
                Component component,
                Graphics g,
                int x,
                int y,
                int width,
                int height) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(lineColor);
            g2.drawRoundRect(
                x, y, width - 1, height - 1,
                radius, radius
            );

            g2.dispose();
        }
    }
}
