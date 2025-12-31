package com.carmanagement.backend.servlet;

import com.carmanagement.backend.handler.CarHandler;
import com.carmanagement.backend.service.CarService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class ApiServlet extends HttpServlet {
    private CarHandler carHandler;

    @Override
    public void init() throws ServletException {
        CarService carService = CarService.getInstance();
        this.carHandler = new CarHandler(carService);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            carHandler.handleListCars(req, resp);
            return;
        }

        String[] pathParts = pathInfo.split("/");
        if (pathParts.length == 4 && pathParts[2].equals("fuel") && pathParts[3].equals("stats")) {
            try {
                Long carId = Long.parseLong(pathParts[1]);
                carHandler.handleGetStats(req, resp, carId);
            } catch (NumberFormatException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.setContentType("application/json");
                resp.getWriter().write("{\"error\":\"Invalid car ID\"}");
            }
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.setContentType("application/json");
            resp.getWriter().write("{\"error\":\"Endpoint not found\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            carHandler.handleCreateCar(req, resp);
            return;
        }

        String[] pathParts = pathInfo.split("/");
        if (pathParts.length == 3 && pathParts[2].equals("fuel")) {
            try {
                Long carId = Long.parseLong(pathParts[1]);
                carHandler.handleAddFuel(req, resp, carId);
            } catch (NumberFormatException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.setContentType("application/json");
                resp.getWriter().write("{\"error\":\"Invalid car ID\"}");
            }
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.setContentType("application/json");
            resp.getWriter().write("{\"error\":\"Endpoint not found\"}");
        }
    }
}
