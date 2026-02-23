package main.service;

import jakarta.transaction.Transactional;
import main.model.Player;
import main.model.PlayerClass;
import main.model.Quest;
import main.repository.QuestRepository;
import main.web.dto.CreateQuest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class QuestService {

    private final QuestRepository questRepository;
    private final ItemService itemService;
    private final PlayerService playerService;

    @Autowired
    public QuestService(QuestRepository questRepository, ItemService itemService, PlayerService playerService) {
        this.questRepository = questRepository;
        this.itemService = itemService;
        this.playerService = playerService;
    }


    public List<Quest> getAllQuests() {

        return questRepository.findAllByOrderByCreatedOnDescXpDesc();
    }

    public void createNewQuest(CreateQuest createQuest, Player player) {

        Quest quest = Quest.builder()
                .title(createQuest.getTitle())
                .description(createQuest.getDescription())
                .xp(createQuest.getXp())
                .bannerUrl(createQuest.getUrl())
                .eligibleClass(createQuest.getEligibleClass())
                .rewardItem(itemService.getById(createQuest.getRewardItemId()))
                .createdOn(LocalDateTime.now())
                .updatedOn(LocalDateTime.now())
                .createdBy(player.getNickname())
                .updatedBy(player.getNickname())
                .build();

        questRepository.save(quest);
    }

    public List<Quest> getAllByClass(PlayerClass playerClass) {

        return questRepository.findAllByEligibleClassOrderByCreatedOnDesc(playerClass);
    }

    //Capture Quest Logic
    //●	An adventurer can capture any quest eligible for their class
    //●	Capturing:
    //○	Sets the current player as capturer
    //○	Player earns: quest.xpPoints * rewardItem.xpBonusMultiplier
    //○	Every quest a player captured means that the player earned the item from that quest.
    //●	After capturing the quest redirect to the home page.
    //●	Business constraints:
    //○	Once a quest is captured, it becomes unavailable to others, and cannot be captured a second time.
    @Transactional
    public void captureQuest(UUID id, Player player) {

        Quest quest = questRepository.findById(id).orElseThrow(() -> new RuntimeException("Quest not found"));

        if (quest.getCapturer() != null) {
            throw new RuntimeException("The quest is already captured!");
        }

        quest.setCapturer(player);
        //Player earns: quest.xpPoints * rewardItem.xpBonusMultiplier
        double xpFromThisQuest = quest.getXp() * quest.getRewardItem().getXpBonusMultiplier();
        player.setXp(player.getXp() + xpFromThisQuest);

        questRepository.save(quest);
        playerService.update(player);
    }
}
