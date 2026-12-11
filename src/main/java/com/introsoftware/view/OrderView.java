package com.introsoftware.view;

import java.awt.FlowLayout;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import com.introsoftware.model.Article;
import com.introsoftware.model.Order;

public class OrderView extends JFrame {

    private JTextField searchField =
            new JTextField(10);

    private JButton searchButton =
            new JButton("Search");

    private JButton createButton =
            new JButton("Create Order");

    private JButton deleteButton =
            new JButton("Delete Order");

    private JTextArea resultArea =
            new JTextArea(12, 45);

    private DefaultListModel<String> orderListModel =
            new DefaultListModel<>();

    private JList<String> orderList =
            new JList<>(orderListModel);

    public OrderView() {

        setTitle("Order Management");

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        setLayout(new FlowLayout());

        // Icono de la aplicación
        try {

            setIconImage(
                    new ImageIcon(
                            getClass()
                                    .getResource("/app.png")
                    ).getImage()
            );

        } catch (Exception e) {

            System.out.println(
                    "App icon not found."
            );
        }

        // Lista de IDs disponibles
        add(
                new JLabel(
                        "Available orders:"
                )
        );

        orderList.setVisibleRowCount(6);

        add(
                new JScrollPane(orderList)
        );

        // Buscador
        add(
                new JLabel("Order ID:")
        );

        add(searchField);

        add(searchButton);

        // Crear y borrar
        add(createButton);

        add(deleteButton);

        // Información del pedido
        resultArea.setEditable(false);

        add(
                new JScrollPane(resultArea)
        );

        /*
         * Si seleccionamos un ID de la lista,
         * lo ponemos automáticamente en el buscador.
         */
        orderList.addListSelectionListener(
                e -> {

                    if (!e.getValueIsAdjusting()) {

                        String selected =
                                orderList
                                        .getSelectedValue();

                        if (selected != null) {
                            searchField
                                    .setText(selected);
                        }
                    }
                }
        );

        pack();

        setLocationRelativeTo(null);

        setVisible(true);
    }

    public String getSearchId() {
        return searchField.getText();
    }

    public JButton getSearchButton() {
        return searchButton;
    }

    public JButton getCreateButton() {
        return createButton;
    }

    public JButton getDeleteButton() {
        return deleteButton;
    }

    /*
     * Actualizar la lista de IDs.
     */
    public void displayOrderIds(
            List<Order> orders
    ) {

        orderListModel.clear();

        for (Order order : orders) {
            orderListModel.addElement(
                    order.getId()
            );
        }
    }

    /*
     * Mostrar un pedido.
     */
    public void displayOrder(
            Order order,
            double rate
    ) {

        StringBuilder result =
                new StringBuilder();

        result.append("Order ")
              .append(order.getId())
              .append(":\n\n");

        for (Article article :
                order.getArticles()) {

            result.append(
                    article.getNombre()
            );

            result.append(" x")
                  .append(
                          article.getCantidad()
                  );

            result.append(" @ ")
                  .append(
                          String.format(
                                  "%.2f",
                                  article.getPrecio()
                          )
                  )
                  .append(" €");

            result.append(" (discount ")
                  .append(
                          String.format(
                                  "%.2f",
                                  article.getDescuento()
                          )
                  )
                  .append("%)");

            result.append(" = ")
                  .append(
                          String.format(
                                  "%.2f",
                                  article
                                          .getDiscountedAmount()
                          )
                  )
                  .append(" €")
                  .append("\n");
        }

        double grossTotal =
                order.getGrossTotal();

        double discountedTotal =
                order.getDiscountedTotal();

        double grossTotalUsd =
                grossTotal * rate;

        double discountedTotalUsd =
                discountedTotal * rate;

        result.append("\n");

        result.append(
                "Gross total (EUR): "
        )
        .append(
                String.format(
                        "%.2f",
                        grossTotal
                )
        )
        .append(" €\n");

        result.append(
                "Discounted total (EUR): "
        )
        .append(
                String.format(
                        "%.2f",
                        discountedTotal
                )
        )
        .append(" €\n");

        result.append(
                "Gross total (USD): "
        )
        .append(
                String.format(
                        "%.2f",
                        grossTotalUsd
                )
        )
        .append(" $\n");

        result.append(
                "Discounted total (USD): "
        )
        .append(
                String.format(
                        "%.2f",
                        discountedTotalUsd
                )
        )
        .append(" $\n");

        result.append(
                "EUR/USD rate: "
        )
        .append(
                String.format(
                        "%.4f",
                        rate
                )
        );

        resultArea.setText(
                result.toString()
        );
    }

    public void displayMessage(
            String message
    ) {

        resultArea.setText(message);
    }
}