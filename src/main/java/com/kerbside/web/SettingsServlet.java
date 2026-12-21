package com.kerbside.web;
import com.kerbside.model.User;
import com.kerbside.store.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/app/settings")
public class SettingsServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest q, HttpServletResponse s) throws ServletException, IOException {
        try {
            String k = Gemini.key();
            q.setAttribute("hasKey", !k.isEmpty()); q.setAttribute("fromEnv", Gemini.fromEnv());
            q.setAttribute("masked", k.length() > 4 ? "\u2022\u2022\u2022\u2022\u2022\u2022" + k.substring(k.length() - 4) : "");
            q.setAttribute("model", Settings.get("gemini_model", "gemini-flash-latest"));
        } catch (Exception e) { throw new ServletException(e); }
        q.getRequestDispatcher("/WEB-INF/views/settings.jsp").forward(q, s);
    }
    @Override protected void doPost(HttpServletRequest q, HttpServletResponse s) throws ServletException, IOException {
        if (!"admin".equals(((User) q.getSession().getAttribute("user")).getRole())) { s.sendError(403); return; }
        String act = Web.clean(q.getParameter("action"), 10), key = Web.clean(q.getParameter("key"), 200), model = Web.clean(q.getParameter("model"), 60);
        try {
            if (model.matches("[A-Za-z0-9.\\-]+")) Settings.set("gemini_model", model);
            if ("remove".equals(act)) { Settings.set("gemini_key", ""); Web.flash(q, "Gemini key removed."); }
            else if ("test".equals(act)) {
                String k = Gemini.key();
                if (k.isEmpty()) Web.flash(q, "No key to test. Paste a key and save it first.");
                else try { Gemini.ask(k, "Reply with the single word OK.", "[]", "ping"); Web.flash(q, "Connected. Gemini replied successfully."); }
                catch (Exception e) { Web.flash(q, "Connection failed: " + e.getMessage()); }
            } else {
                if (!key.isEmpty()) Settings.set("gemini_key", Secrets.encrypt(key));
                Web.flash(q, key.isEmpty() ? "Model saved." : "Key saved securely. Press Test connection to check it.");
            }
        } catch (Exception e) { throw new ServletException(e); }
        Web.go(q, s, "/app/settings#gemini");
    }
}
