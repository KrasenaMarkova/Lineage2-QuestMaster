package main.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import main.model.Player;
import main.service.PlayerService;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;
import java.util.UUID;

@Component
public class SessionInterceptor implements HandlerInterceptor {

    public static final Set<String> UNAUTHENTICATED_ENDPOINTS = Set.of("/login", "/register", "/", "/logout", "/error");
    public static final String USER_ID_FROM_SESSION = "user_id";

    private final PlayerService playerService;

    public SessionInterceptor(PlayerService playerService) {
        this.playerService = playerService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        String endpoint = request.getServletPath();
        if (UNAUTHENTICATED_ENDPOINTS.contains(endpoint)) {
            return true;
        }

        if (request.getSession(false) == null || request.getSession(false).getAttribute(USER_ID_FROM_SESSION) == null) {
            response.sendRedirect("/");
            return false;
        }

        //TODO: Implement role selection page enforcement logic here

        UUID playerId = (UUID) request.getSession(false).getAttribute(USER_ID_FROM_SESSION);
        Player player = playerService.getById(playerId);

        // проверяваме дали играча има роля
        boolean hasRole = player.getRole() != null;
        boolean isRoleEndpoint = endpoint.contains("role");

        //●	If the role is already set, redirect to /home directly.
        // Do not allow the user to change their role/class once they are set.
        if (hasRole && isRoleEndpoint) {
            response.sendRedirect("/home");
            return false;
        }

        //●	User must select role once (either QUEST_MASTER or ADVENTURER)
        if (!hasRole && !isRoleEndpoint) {
            response.sendRedirect("/roles");
            return false;
        }

        return true;
    }
}
