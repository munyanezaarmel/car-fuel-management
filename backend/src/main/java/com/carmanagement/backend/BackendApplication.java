package com.carmanagement.backend;

import com.carmanagement.backend.servlet.ApiServlet;
import com.carmanagement.backend.servlet.FuelStatsServlet;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

public class BackendApplication {
    public static void main(String[] args) throws Exception {
        Server server = new Server(8080);

        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");
        server.setHandler(context);

        context.addServlet(new ServletHolder(new ApiServlet()), "/api/cars/*");
        context.addServlet(new ServletHolder(new FuelStatsServlet()), "/servlet/fuel-stats");

        System.out.println("Starting backend server on http://localhost:8080");
        System.out.println("API Endpoints:");
        System.out.println("  POST   http://localhost:8080/api/cars");
        System.out.println("  GET    http://localhost:8080/api/cars");
        System.out.println("  POST   http://localhost:8080/api/cars/{id}/fuel");
        System.out.println("  GET    http://localhost:8080/api/cars/{id}/fuel/stats");
        System.out.println("Servlet Endpoint:");
        System.out.println("  GET    http://localhost:8080/servlet/fuel-stats?carId={id}");
        System.out.println();

        server.start();
        server.join();
    }
}
