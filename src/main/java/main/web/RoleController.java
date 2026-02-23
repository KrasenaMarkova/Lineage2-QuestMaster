package main.web;

import jakarta.servlet.http.HttpSession;
import main.model.PlayerRole;
import main.service.PlayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@Controller
public class RoleController {

    private final PlayerService playerService;

    @Autowired
    public RoleController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping("/roles")
    public String getRoleSelectionPage() {

        return "role-select";
    }

    @PatchMapping("/players/me/role")
    // този ендпоинт е достъпен само ако потребителя си е влязал в акаунта
    public String selectRole(@RequestParam("role") PlayerRole playerRole, HttpSession session) {

        // взимам си id на играча
        UUID playerId = (UUID) session.getAttribute("user_id");
        playerService.selectRole(playerId, playerRole);

        //●	After successful role and class assignment, redirect to /home
        return "redirect:/home";
    }
}
