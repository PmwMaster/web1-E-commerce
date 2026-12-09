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
    private static final Logger LOG = Logger.getLogger(LoginServlet.class.getName());
    private static final String VIEW = "/WEB-INF/views/login.jsp";

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String senha = request.getParameter("senha");

        Optional<Usuario> usuario;
        try {
            usuario = usuarioDAO.autenticar(email, senha);
        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Erro ao consultar usuário no banco.", e);
            exibirErro(request, response, email, "Não foi possível acessar o banco de dados. Tente novamente.");
            return;
        }

        if (usuario.isPresent()) {
            HttpSession session = request.getSession();
            request.changeSessionId(); // evita fixação de sessão, mantendo o carrinho
            session.setAttribute(AutenticacaoFilter.USUARIO_LOGADO, usuario.get());
            response.sendRedirect(request.getContextPath() + "/");
        } else {
            exibirErro(request, response, email, "E-mail ou senha inválidos.");
        }
    }

    private void exibirErro(HttpServletRequest request, HttpServletResponse response, String email, String mensagem)
            throws ServletException, IOException {
        request.setAttribute("erro", mensagem);
        request.setAttribute("email", email);
        request.getRequestDispatcher(VIEW).forward(request, response);
    }
}
