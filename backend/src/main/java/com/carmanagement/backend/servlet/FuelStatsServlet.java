package com.carmanagement.backend.servlet;

import com.carmanagement.backend.model.FuelStats;
import com.carmanagement.backend.service.CarService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class FuelStatsServlet extends HttpServlet {
    private CarService carService;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        this.carService = CarService.getInstance();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String carIdParam = req.getParameter("carId");

        if (carIdParam == null || carIdParam.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.setContentType("application/json");
            resp.getWriter().write("{\"error\":\"Missing required parameter: carId\"}");
            return;
        }

        try {
            Long carId = Long.parseLong(carIdParam);
            FuelStats stats = carService.getFuelStats(carId);

            if (stats == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.setContentType("application/json");
                resp.getWriter().write("{\"error\":\"Car not found with id: " + carId + "\"}");
                return;
            }

            resp.setStatus(HttpServletResponse.SC_OK);
            resp.setContentType("application/json");
            objectMapper.writeValue(resp.getWriter(), stats);

        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.setContentType("application/json");
            resp.getWriter().write("{\"error\":\"Invalid car ID format\"}");
        }
    }
}
