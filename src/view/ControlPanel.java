
package view;

import controller.DepotController;
import model.ProcessingResult;
import model.Parcel;
import model.Customer;
import model.InvalidParcelDataException;
import model.Log;

import java.io.IOException;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ControlPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JButton processNextButton = new RoundedButton("Process Next Customer");
    private final JButton endDayButton = new RoundedButton("End Day");
    private final JButton addParcelButton = new RoundedButton("Add Parcel");
    private final JButton addCustomerButton = new RoundedButton("Add Customer");
    private final JButton activityHistoryButton = new RoundedButton("Activity History");

    /**
     * Creates the panel of buttons that drive the simulation. It must
     * contain at least a "Process Next Customer" button, which asks the
     * controller to process the next customer and shows the result in the
     * processing panel, and an "End Day" button, which asks the controller to
     * write the end-of-day report and log file and tells the user (with a
     * dialog) whether this succeeded. Use anonymous ActionListener classes,
     * not lambdas.
     *
     * @param controller      the controller that performs the actions
     * @param processingPanel the panel in which to show each processing result
     */
    public ControlPanel(DepotController controller, ProcessingPanel processingPanel) {

        setLayout(new FlowLayout(FlowLayout.CENTER, 12, 14));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        styleButton(processNextButton, new Color(37, 99, 235));
        styleButton(endDayButton, new Color(13, 148, 136));
        styleButton(addParcelButton, new Color(79, 70, 229));
        styleButton(addCustomerButton, new Color(217, 119, 6));
        styleButton(activityHistoryButton, new Color(71, 85, 105));

        add(processNextButton);
        add(endDayButton);
        add(addParcelButton);
        add(addCustomerButton);
        add(activityHistoryButton);

        processNextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ProcessingResult result = controller.processNextCustomer();
                processingPanel.showResult(result);
            }
        });

        endDayButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    controller.endDay(
                        "end_of_day_report.txt",
                        "depot_log.txt"
                    );

                    JOptionPane.showMessageDialog(
                        ControlPanel.this,
                        "End-of-day report and log files created successfully.",
                        "End Day",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(
                        ControlPanel.this,
                        "Could not create files: " + ex.getMessage(),
                        "End Day Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });

        addParcelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAddParcelDialog(controller);
            }
        });

        addCustomerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAddCustomerDialog(controller);
            }
        });

        activityHistoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showActivityHistory();
            }
        });
    }

    private void showAddParcelDialog(DepotController controller) {

        JTextField idField = createInputField();
        JTextField weightField = createInputField();
        JTextField lengthField = createInputField();
        JTextField widthField = createInputField();
        JTextField heightField = createInputField();
        JTextField daysField = createInputField();

        JPanel form = createFormPanel();

        addFormRow(form, "Parcel ID:", idField);
        addFormRow(form, "Weight (kg):", weightField);
        addFormRow(form, "Length:", lengthField);
        addFormRow(form, "Width:", widthField);
        addFormRow(form, "Height:", heightField);
        addFormRow(form, "Days in Depot:", daysField);

        int option = JOptionPane.showConfirmDialog(
            this,
            form,
            "Add New Parcel",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String id = idField.getText().trim();

            if (controller.getParcelMap().containsParcel(id)) {
                JOptionPane.showMessageDialog(
                    this,
                    "A parcel with this ID already exists.",
                    "Duplicate Parcel",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            double weight = Double.parseDouble(weightField.getText().trim());
            double length = Double.parseDouble(lengthField.getText().trim());
            double width = Double.parseDouble(widthField.getText().trim());
            double height = Double.parseDouble(heightField.getText().trim());
            int days = Integer.parseInt(daysField.getText().trim());

            Parcel parcel = new Parcel(
                id,
                weight,
                length,
                width,
                height,
                days
            );

            controller.addParcel(parcel);

            JOptionPane.showMessageDialog(
                this,
                "Parcel added successfully.",
                "Add Parcel",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter valid numeric values.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );
        } catch (InvalidParcelDataException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Invalid Parcel",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void showAddCustomerDialog(DepotController controller) {

        JTextField sequenceField = createInputField();
        JTextField nameField = createInputField();
        JTextField parcelIdField = createInputField();

        JPanel form = createFormPanel();

        addFormRow(form, "Sequence Number:", sequenceField);
        addFormRow(form, "Customer Name:", nameField);
        addFormRow(form, "Parcel ID:", parcelIdField);

        int option = JOptionPane.showConfirmDialog(
            this,
            form,
            "Add New Customer",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            int sequenceNumber = Integer.parseInt(sequenceField.getText().trim());
            String name = nameField.getText().trim();
            String parcelId = parcelIdField.getText().trim();

            for (Customer existingCustomer :
                    controller.getCustomerQueue().getQueueSnapshot()) {

                if (existingCustomer.getSequenceNumber() == sequenceNumber) {
                    JOptionPane.showMessageDialog(
                        this,
                        "This customer sequence number already exists.",
                        "Duplicate Sequence Number",
                        JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }
            }

            if (!controller.getParcelMap().containsParcel(parcelId)) {
                JOptionPane.showMessageDialog(
                    this,
                    "The entered parcel ID does not exist.",
                    "Parcel Not Found",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            Customer customer = new Customer(
                sequenceNumber,
                name,
                parcelId
            );

            controller.addCustomerToQueue(customer);

            JOptionPane.showMessageDialog(
                this,
                "Customer added to the queue successfully.",
                "Add Customer",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid sequence number.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Invalid Customer",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void showActivityHistory() {

        JTextArea historyArea = new JTextArea(
            Log.getInstance().getLogContents(),
            18,
            45
        );

        historyArea.setEditable(false);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);
        historyArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        historyArea.setForeground(new Color(51, 65, 85));
        historyArea.setBackground(new Color(248, 250, 252));
        historyArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(
            new Color(226, 232, 240)
        ));

        JOptionPane.showMessageDialog(
            this,
            scrollPane,
            "Depot Activity History",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private JPanel createFormPanel() {

        JPanel form = new JPanel(new GridLayout(0, 2, 12, 13));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        return form;
    }

    private void addFormRow(JPanel form, String labelText, JTextField field) {

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(51, 65, 85));

        form.add(label);
        form.add(field);
    }

    private JTextField createInputField() {

        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setForeground(new Color(30, 41, 59));
        field.setBackground(new Color(248, 250, 252));
        field.setCaretColor(new Color(37, 99, 235));
        field.setPreferredSize(new Dimension(180, 34));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
            BorderFactory.createEmptyBorder(6, 9, 6, 9)
        ));

        return field;
    }

    private void styleButton(JButton button, Color background) {

        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setPreferredSize(new Dimension(190, 42));
        button.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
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
            g2.fillRoundRect(
                0, 0, getWidth(), getHeight(), 16, 16
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }
}
