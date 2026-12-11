<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<%
    String vue = request.getParameter("vue");

    if ("rapport".equals(vue)) {

        request.getRequestDispatcher(
            "/WEB-INF/views/dashboard/rapport.jsp"
        ).forward(request, response);

    } else {

        request.getRequestDispatcher(
            "/WEB-INF/views/dashboard/choix.jsp"
        ).forward(request, response);

    }
%>