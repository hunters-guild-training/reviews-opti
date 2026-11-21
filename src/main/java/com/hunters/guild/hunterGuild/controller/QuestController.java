package com.hunters.guild.hunterGuild.controller;

import com.hunters.guild.hunterGuild.domain.dto.Quest;
import com.hunters.guild.hunterGuild.service.QuestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/quests")
public class QuestController {

    @Autowired
    private QuestService questService;

    @GetMapping
    public List<Quest> getAllQuests() {
        return questService.getQuests();
    }

    @PostMapping
    public void addQuest(@RequestBody Quest quest) {
        questService.addQuest(quest);
    }

    @GetMapping("/available")
    public List<Quest> getAvailableQuests() {
        return questService.getAvailableQuests();
    }

    @GetMapping("/eligible")
    public Map<Long, List<Long>> getEligibleHuntersByQuest() {
        return questService.findEligibleHuntersByQuest();
    }

    @GetMapping("/available/type/{type}")
    public List<Quest> getAvailableQuestsByType(@PathVariable String type) {
        return questService.getAvailableQuestsByType(type);
    }

    @GetMapping("/available/hunter/{hunterId}")
    public List<Quest> getAvailableQuestsForHunter(@PathVariable Long hunterId) {
        return questService.getAvailableQuestsForHunter(hunterId);
    }

    @Operation(summary = "Assigne une quest à un hunter")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Le Hunter est passé à BUSY + la quête est associée au hunter"),
            @ApiResponse(responseCode = "404", description = "Hunter ou Quest non retrouvé")
    })
    @PostMapping("/assign/")
    public ResponseEntity<Quest> assignQuest(@RequestBody Map<String, Long> body) throws Exception {
        Long questId = body.get("questId");
        Long hunterId = body.get("hunterId");
        Quest quest = questService.assignQuest(hunterId, questId);
        return ResponseEntity.ok(quest);
    }

    @PatchMapping("/{id}/complete")
    public void completeQuest(@PathVariable Long id) {
        questService.completeQuest(id);
    }

}
