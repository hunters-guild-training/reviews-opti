package com.hunters.guild.hunterGuild.controller;

import com.hunters.guild.hunterGuild.domain.dto.Hunter;
import com.hunters.guild.hunterGuild.domain.dto.Mage;
import com.hunters.guild.hunterGuild.domain.dto.Warrior;
import com.hunters.guild.hunterGuild.entity.HunterEntity;
import com.hunters.guild.hunterGuild.service.GuildService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hunters")
@Tag(name = "Hunters", description = "Gestion des Hunters au sein de la guilde")
public class HunterController {

    @Autowired
    GuildService guildService;

    @GetMapping
    @Operation(summary = "Récupérer la liste des Hunters", description = "Retourne l'ensemble des Hunters présents dans la guilde")
    @ApiResponse(
            responseCode = "200",
            content = @Content(
                    array = @ArraySchema(schema = @Schema(oneOf = {Mage.class, Warrior.class}))
            )
    )
    public List<Hunter> listHunters() {
        return guildService.getHunters();
    }

    @PostMapping("/fight/{rounds}")
    public void fight(@PathVariable int rounds) {
        for (int round = 1; round <= rounds; round++) {
            guildService.fight(round);
        }
    }

    @GetMapping("/available")
    public List<Hunter> listAvailableHunters() {
        return guildService.getAvailableHunters();
    }

    @GetMapping("/{id}")
    @ApiResponse(
            responseCode = "200",
            content = @Content(schema = @Schema(oneOf = {Mage.class, Warrior.class}))
    )
    public Hunter getHunter(@PathVariable Long id) {
        return guildService.getHunterDetails(id);
    }

    @GetMapping("error/{id}")
    public HunterEntity getHunterError(@PathVariable Long id) {
        return guildService.gethuntersEntity(id);
    }

    @GetMapping("/masterMage")
    public List<Hunter> getMasterMages(@RequestParam Integer minLevel) {
        return guildService.getMasterMage("Mage", minLevel);
    }

    @PostMapping
    public void recruitHunter(@Valid @RequestBody Hunter hunter) {
        guildService.recruit(hunter);
    }

    @PatchMapping("/{id}")
    public void updateHunter(@PathVariable Long id, @RequestBody Hunter hunter) {
        guildService.recruit(hunter);
    }

    @DeleteMapping("/dismiss")
    public void dismissHunter(@RequestParam Long id){
        guildService.dismiss(id);
    }
}
