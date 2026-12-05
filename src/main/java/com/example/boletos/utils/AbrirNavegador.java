package com.example.boletos.utils;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.awt.Desktop;
import java.net.URI;

/** Al arrancar la app, abre la pagina de inicio en el navegador (solo para comodidad al desarrollar). */
@WebListener
public class AbrirNavegador implements ServletContextListener {
    private static final String URL = "http://localhost:8080/";

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        new Thread(() -> {
            try {
                Thread.sleep(2000); // espera a que Tomcat termine de arrancar
                if (System.getProperty("os.name").toLowerCase().contains("win")) {
                    new ProcessBuilder("cmd", "/c", "start", URL).start();
                } else if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(new URI(URL));
                }
            } catch (Exception e) {
                System.out.println("Abre manualmente: " + URL);
            }
        }).start();
    }
}