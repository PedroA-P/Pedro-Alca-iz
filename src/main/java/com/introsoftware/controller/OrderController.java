package com.introsoftware.controller;

import java.awt.GridLayout;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.introsoftware.model.Article;
import com.introsoftware.model.Order;
import com.introsoftware.service.ExchangeRateService;
import com.introsoftware.view.OrderView;

public class OrderController {

    private static final Logger log =
            LoggerFactory.getLogger(
                    OrderController.class
            );

    private OrderView view;

    private List<Order> orders;

    private ExchangeRateService
            exchangeRateService;

    private ObjectMapper objectMapper;

    private Path ordersPath;

    public OrderController(
            OrderView view,
            List<Order> orders,
            Path ordersPath
    ) {

        this.view = view;

        this.orders = orders;

        this.ordersPath = ordersPath;

        this.exchangeRateService =
                new ExchangeRateService();

        this.objectMapper =
                new ObjectMapper();

        /*
         * Mostrar los IDs nada más
         * iniciar la aplicación.
         */
        view.displayOrderIds(orders);

        /*
         * Botón Search
         */
        view.getSearchButton()
                .addActionListener(
                        e -> searchOrder()
                );

        /*
         * Botón Create
         */
        view.getCreateButton()
                .addActionListener(
                        e -> createOrder()
                );

        /*
         * Botón Delete
         */
        view.getDeleteButton()
                .addActionListener(
                        e -> deleteOrder()
                );
    }

    // ==================================
    // BUSCAR PEDIDO
    // ==================================

    private void searchOrder() {

        String id =
                view
                        .getSearchId()
                        .trim();

        if (id.isEmpty()) {

            view.displayMessage(
                    "Please enter an Order ID."
            );

            return;
        }

        for (Order order : orders) {

            if (order
                    .getId()
                    .equalsIgnoreCase(id)) {

                log.debug(
                        "Order found: {}",
                        order.getId()
                );

                try {

                    double rate =
                            exchangeRateService
                                    .getEurUsdRate();

                    log.debug(
                            "EUR/USD rate: {}",
                            rate
                    );

                    view.displayOrder(
                            order,
                            rate
                    );

                } catch (Exception e) {

                    log.error(
                            "Error getting EUR/USD exchange rate",
                            e
                    );

                    view.displayMessage(
                            "Error getting EUR/USD exchange rate."
                    );
                }

                return;
            }
        }

        view.displayMessage(
                "Order " +
                id +
                " not found."
        );
    }

    // ==================================
    // CREAR PEDIDO
    // ==================================

    private void createOrder() {

        String id =
                JOptionPane.showInputDialog(
                        view,
                        "Order ID:"
                );

        /*
         * Si pulsamos Cancel
         */
        if (id == null) {
            return;
        }

        id = id.trim();

        if (id.isEmpty()) {

            view.displayMessage(
                    "Order ID cannot be empty."
            );

            return;
        }

        /*
         * Comprobar que el ID sea único.
         */
        for (Order order : orders) {

            if (order
                    .getId()
                    .equalsIgnoreCase(id)) {

                view.displayMessage(
                        "Order ID already exists."
                );

                return;
            }
        }

        List<Article> articles =
                new ArrayList<>();

        boolean addMore = true;

        while (addMore) {

            JTextField nameField =
                    new JTextField();

            JTextField quantityField =
                    new JTextField();

            JTextField priceField =
                    new JTextField();

            JTextField discountField =
                    new JTextField();

            JPanel panel =
                    new JPanel(
                            new GridLayout(
                                    0,
                                    2
                            )
                    );

            panel.add(
                    new JLabel(
                            "Article name:"
                    )
            );

            panel.add(nameField);

            panel.add(
                    new JLabel(
                            "Quantity:"
                    )
            );

            panel.add(quantityField);

            panel.add(
                    new JLabel(
                            "Unit price:"
                    )
            );

            panel.add(priceField);

            panel.add(
                    new JLabel(
                            "Discount (%):"
                    )
            );

            panel.add(discountField);

            int option =
                    JOptionPane
                            .showConfirmDialog(
                                    view,
                                    panel,
                                    "Create article",
                                    JOptionPane
                                            .OK_CANCEL_OPTION
                            );

            /*
             * Si cancela antes de añadir
             * ningún artículo, cancelamos
             * el pedido.
             */
            if (option !=
                    JOptionPane.OK_OPTION) {

                if (articles.isEmpty()) {
                    return;
                }

                break;
            }

            try {

                String name =
                        nameField
                                .getText()
                                .trim();

                int quantity =
                        Integer.parseInt(
                                quantityField
                                        .getText()
                                        .trim()
                        );

                double price =
                        Double.parseDouble(
                                priceField
                                        .getText()
                                        .trim()
                        );

                double discount =
                        Double.parseDouble(
                                discountField
                                        .getText()
                                        .trim()
                        );

                /*
                 * Validar datos.
                 */
                if (name.isEmpty()
                        || quantity <= 0
                        || price < 0
                        || discount < 0
                        || discount > 100) {

                    view.displayMessage(
                            "Invalid article data."
                    );

                    return;
                }

                Article article =
                        new Article(
                                name,
                                quantity,
                                price,
                                discount
                        );

                articles.add(article);

            } catch (
                    NumberFormatException e
            ) {

                view.displayMessage(
                        "Quantity, price and discount must be numbers."
                );

                return;
            }

            int answer =
                    JOptionPane
                            .showConfirmDialog(
                                    view,
                                    "Add another article?",
                                    "Articles",
                                    JOptionPane
                                            .YES_NO_OPTION
                            );

            addMore =
                    answer ==
                    JOptionPane.YES_OPTION;
        }

        /*
         * Crear pedido.
         */
        Order newOrder =
                new Order(
                        id,
                        articles
                );

        /*
         * Guardarlo en memoria.
         */
        orders.add(newOrder);

        /*
         * Guardarlo en JSON.
         */
        if (saveOrders()) {

            /*
             * Actualizar la lista visual.
             */
            view.displayOrderIds(
                    orders
            );

            view.displayMessage(
                    "Order " +
                    id +
                    " created."
            );
        }
    }

    // ==================================
    // BORRAR PEDIDO
    // ==================================

    private void deleteOrder() {

        String id =
                view
                        .getSearchId()
                        .trim();

        if (id.isEmpty()) {

            view.displayMessage(
                    "Enter the Order ID to delete."
            );

            return;
        }

        /*
         * Primero comprobar que existe.
         */
        Order orderToDelete = null;

        for (Order order : orders) {

            if (order
                    .getId()
                    .equalsIgnoreCase(id)) {

                orderToDelete = order;

                break;
            }
        }

        if (orderToDelete == null) {

            view.displayMessage(
                    "Order " +
                    id +
                    " not found."
            );

            return;
        }

        /*
         * Pedir confirmación.
         */
        int confirmation =
                JOptionPane
                        .showConfirmDialog(
                                view,
                                "Delete order " +
                                id +
                                "?",
                                "Delete Order",
                                JOptionPane
                                    .YES_NO_OPTION
                        );

        if (confirmation !=
                JOptionPane.YES_OPTION) {

            return;
        }

        /*
         * Borrar de memoria.
         */
        orders.remove(orderToDelete);

        /*
         * Guardar nuevo JSON.
         */
        if (saveOrders()) {

            view.displayOrderIds(
                    orders
            );

            view.displayMessage(
                    "Order " +
                    id +
                    " deleted."
            );
        }
    }

    // ==================================
    // GUARDAR ORDERS.JSON
    // ==================================

    private boolean saveOrders() {

        try {

            objectMapper
                    .writerWithDefaultPrettyPrinter()
                    .writeValue(
                            ordersPath.toFile(),
                            orders
                    );

            log.info(
                    "orders.json updated"
            );

            return true;

        } catch (Exception e) {

            log.error(
                    "Error saving orders.json",
                    e
            );

            view.displayMessage(
                    "Error saving orders."
            );

            return false;
        }
    }
}