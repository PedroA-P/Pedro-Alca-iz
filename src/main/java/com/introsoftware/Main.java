package com.introsoftware;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.introsoftware.controller.OrderController;
import com.introsoftware.model.Order;
import com.introsoftware.view.OrderView;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    private static final Logger logger =
            LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        ObjectMapper objectMapper = new ObjectMapper();

        // Archivo JSON que podrá modificarse
        Path ordersPath = Path.of("orders.json");

        try {

            /*
             * Si todavía no existe un orders.json fuera de la aplicación,
             * copiamos el original que tenemos en resources.
             */
            if (Files.notExists(ordersPath)) {

                try (InputStream inputStream =
                             Main.class
                                     .getClassLoader()
                                     .getResourceAsStream("orders.json")) {

                    if (inputStream == null) {
                        throw new IOException(
                                "orders.json not found"
                        );
                    }

                    Files.copy(
                            inputStream,
                            ordersPath,
                            StandardCopyOption.REPLACE_EXISTING
                    );
                }
            }

            // Leer pedidos
            List<Order> orders =
                    objectMapper.readValue(
                            ordersPath.toFile(),
                            new TypeReference<List<Order>>() {}
                    );

            for (Order order : orders) {
                logger.info(
                        "Loaded order: {}",
                        order.getId()
                );
            }

            // Initialize MVC
            OrderView view = new OrderView();

            new OrderController(
                    view,
                    orders,
                    ordersPath
            );

        } catch (Exception e) {

            logger.error(
                    "Error occurred while reading orders",
                    e
            );
        }
    }
}