<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.controller.JetonFormulaire" %>
<% request.setAttribute("csrf", JetonFormulaire.obtenir(session)); %>
<jsp:forward page="/WEB-INF/views/presence.jsp" />
