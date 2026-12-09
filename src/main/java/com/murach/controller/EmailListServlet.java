package com.murach.controller;

import com.murach.business.User;
import com.murach.data.UserDB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/emailList")
public class EmailListServlet extends HttpServlet {
    public void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();
        String url = "/index.jsp";
        String action = req.getParameter("action");
        String message = "";

        if (action == null) {
            action = "join";
        }

        if (action.equals("join")) {
            url = "/index.jsp";
        } else if (action.equals("add")) {
            String email = req.getParameter("inputEmail");
            String firstName = req.getParameter("inputFirstName");
            String lastName = req.getParameter("inputLastName");

            boolean isEmailExists = UserDB.isEmailExists(email);
            if (isEmailExists) {
                message = "Email already exists";
                url = "/index.jsp";
            } else {
                message = "";
                User user = new User(email, firstName, lastName);
                int rows = UserDB.insert(user);
                if (rows > 0) {
                    url = "/thanks.jsp";
                    session.setAttribute("user", user);
                } else {
                    message = "Could not save user to database. Please try again.";
                    url = "/index.jsp";
                }
            }

            session.setAttribute("message", message);
        }
        getServletContext().getRequestDispatcher(url).forward(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        getServletContext().getRequestDispatcher("/index.jsp").forward(req, resp);
    }
}
