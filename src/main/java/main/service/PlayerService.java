package main.service;

import lombok.extern.slf4j.Slf4j;
import main.model.Player;
import main.model.PlayerClass;
import main.model.PlayerRole;
import main.repository.PlayerRepository;
import main.web.dto.LoginRequest;
import main.web.dto.RegisterRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Slf4j
@Service
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public PlayerService(PlayerRepository playerRepository, PasswordEncoder passwordEncoder) {
        this.playerRepository = playerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void createNewPlayer(RegisterRequest registerRequest) {

        Player player = Player.builder()
                .username(registerRequest.getUsername())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .nickname(registerRequest.getNickname())
                .createdOn(LocalDateTime.now())
                .updatedOn(LocalDateTime.now())
                .build();

        playerRepository.save(player);
    }

    public Player login(LoginRequest loginRequest) {

        // намираме си потребителя
        Player player = playerRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new RuntimeException("User with username %s does not exist".formatted(loginRequest.getUsername())));

        // чистата парола на player
        String rawPassword = loginRequest.getPassword();
        // хешираната парола на player
        String encodedPassword = player.getPassword();

        // проверяваме дали съвпадат паролите
        if (!passwordEncoder.matches(rawPassword, encodedPassword)) {
            throw new RuntimeException("Username or password are incorrect");
        }

        return player;
    }

    public void selectRole(UUID playerId, PlayerRole playerRole) {

        // взимаме си играча
        Player player = getById(playerId);

        // сетваме ролята и последното обновяване на профила
        player.setRole(playerRole);
        player.setUpdatedOn(LocalDateTime.now());

        //●	If ADVENTURER, the system assigns a random class (MYSTIC_MUSE, GHOST_HUNTER, or DOOMBRINGER)
        if (playerRole == PlayerRole.ADVENTURER) {
            int randomIndex = new Random().nextInt(0, PlayerClass.values().length);
            // вземаме рандон клас
            PlayerClass randomClass = PlayerClass.values()[randomIndex];
            player.setPlayerClass(randomClass);
        }

        playerRepository.save(player);
    }


    public Player getById(UUID playerId) {

        return playerRepository.findById(playerId).orElseThrow(() -> new RuntimeException("Player not found."));
    }

    public List<Player> getAllAdventurers() {

        return playerRepository.findAllByRoleOrderByXpDesc(PlayerRole.ADVENTURER);
    }

    public void update(Player player) {

        playerRepository.save(player);
    }

}
