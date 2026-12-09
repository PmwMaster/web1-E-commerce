package br.edu.ifto.web.servlet;

import br.edu.ifto.web.dao.DAOException;
import br.edu.ifto.web.dao.UsuarioDAO;
import br.edu.ifto.web.filter.AutenticacaoFilter;
import br.edu.ifto.web.model.Usuario;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(LoginServlet.class.getName());
    private static final String LOGIN_JSP = "/WEB-INF/views/login.jsp";

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(LOGIN_JSP).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String senha = request.getParameter("senha");

        Optional<Usuario> resultado;
        try {
            resultado = usuarioDAO.autenticar(email, senha);
        } catch (DAOException ex) {
            LOGGER.log(Level.SEVERE, "Erro ao consultar usuário durante o login.", ex);
            mostrarErro(request, response, email, "Não foi possível acessar o banco de dados. Tente novamente.");
            return;
        }

        if (resultado.isPresent()) {
            HttpSession sessao = request.getSession(true);
            request.changeSessionId();
            sessao.setAttribute(AutenticacaoFilter.USUARIO_LOGADO, resultado.get());
            response.sendRedirect(request.getContextPath() + "/");
        } else {
            mostrarErro(request, response, email, "E-mail ou senha inválidos.");
        }
    }

    private void mostrarErro(HttpServletRequest request, HttpServletResponse response, String email, String msg)
            throws ServletException, IOException {
        request.setAttribute("erro", msg);
        request.setAttribute("email", email);
        request.getRequestDispatcher(LOGIN_JSP).forward(request, response);
    }
}
