package com.hunters.guild.hunterGuild.service;

import com.hunters.guild.hunterGuild.domain.dto.HunterStatus;
import com.hunters.guild.hunterGuild.domain.dto.Quest;
import com.hunters.guild.hunterGuild.domain.dto.QuestStatus;
import com.hunters.guild.hunterGuild.entity.HunterEntity;
import com.hunters.guild.hunterGuild.entity.QuestEntity;
import com.hunters.guild.hunterGuild.exception.custom.HunterNotFound;
import com.hunters.guild.hunterGuild.mapper.HunterMapper;
import com.hunters.guild.hunterGuild.mapper.QuestMapper;
import com.hunters.guild.hunterGuild.repository.HunterRepository;
import com.hunters.guild.hunterGuild.index.HunterIndex;
import com.hunters.guild.hunterGuild.repository.QuestRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Service
public class QuestService {

    @Autowired
    private QuestRepository questRepository;

    @Autowired
    private HunterRepository hunterRepository;

    @Autowired
    private QuestMapper questMapper;

    @Autowired
    private HunterIndex hunterIndex;

    @Autowired
    private HunterMapper hunterMapper;

    public void addQuest(Quest quest) {
        validateQuest(quest);
        if(quest.getExperienceReward() > 500) {
            quest.setExperienceReward(500);
        }
        questRepository.save(questMapper.toEntity(quest));
    }

    private void validateQuest(Quest quest) {
        if (quest.getTitle() == null || quest.getTitle().isBlank()) {
            throw new IllegalArgumentException("Le titre est obligatoire");
        }
        if (quest.getDangerLevel() < 1) {
            throw new IllegalArgumentException("Le niveau de danger doit être supérieur ou égal à 1");
        }
        if (quest.getExperienceReward() < 0 || quest.getGoldReward() < 0) {
            throw new IllegalArgumentException("Les récompenses ne peuvent pas être négatives");
        }
    }

    public List<Quest> getQuests() {
        return questRepository.findAll().stream()
                .map(questEntity -> questMapper.toDomain(questEntity))
                .toList();
    }

    public List<Quest> getAvailableQuests() {
        return questRepository.findByStatus(QuestStatus.TODO).stream()
                .map(questEntity -> questMapper.toDomain(questEntity))
                .toList();
    }

    public List<Quest> getAvailableQuestsByType(String type) {
        return questRepository.findByStatus(QuestStatus.TODO).stream()
                .filter(quest -> "Mixte".equals(quest.getHunterType()) || quest.getHunterType().equals(type))
                .map(questEntity -> questMapper.toDomain(questEntity))
                .toList();
    }

    public List<Quest> getAvailableQuestsForHunter(Long hunterId) {
        HunterEntity hunter = hunterRepository.findById(hunterId)
                .orElseThrow(() -> new EntityNotFoundException("Hunter not found"));

        List<Quest> result = new ArrayList<>();
        for (QuestEntity quest : questRepository.findByStatus(QuestStatus.TODO)) {
            if (quest.getHunterType().equals("Mixte") || quest.getHunterType().equals(hunter.getHunterClass())) {
                result.add(questMapper.toDomain(quest));
            }
        }
        return result;
    }

    public Map<Long, List<Long>> findEligibleHuntersByQuest() {
        Map<String, List<HunterEntity>> index = hunterIndex.get();
        Map<Long, List<Long>> result = new HashMap<>();
        for (QuestEntity quest : questRepository.findByStatus(QuestStatus.TODO)) {
            List<Long> eligible = new ArrayList<>();
            for (Map.Entry<String, List<HunterEntity>> entry : index.entrySet()) {
                if ("Mixte".equals(quest.getHunterType()) || quest.getHunterType().equals(entry.getKey())) {
                    for (HunterEntity hunter : entry.getValue()) {
                        if (isHunterTooWeak(hunter, quest)) {
                            break;
                        }
                        eligible.add(hunter.getId());
                    }
                }
            }
            result.put(quest.getId(), eligible);
        }
        return result;
    }

    @Transactional
    public Quest assignQuest(Long hunterId, Long questId) {
        // vérifier que le hunter existe
        HunterEntity hunter = hunterRepository.findById(hunterId)
                .orElseThrow(() -> new EntityNotFoundException("Hunter not found"));

        // vérifier que la quête existe
        QuestEntity quest = questRepository.findById(questId)
                .orElseThrow(() -> new EntityNotFoundException("Quest not found"));

        if (HunterStatus.AVAILABLE.name().equals(hunter.getStatus())) {
            if (quest.getStatus() == QuestStatus.TODO) {
                if (!isHunterTooWeak(hunter, quest)) {
                    if (quest.getDangerLevel() >= 10) {
                        if (hunter.getRank() < 5 || hunter.getExperience() < 20) {
                            throw new IllegalArgumentException("Quête d'élite : chasseur insuffisant");
                        }
                    } else if (quest.getDangerLevel() >= 6) {
                        if ("Mage".equals(hunter.getHunterClass())) {
                            if (hunter.getMana() == null || hunter.getMana() < 10) {
                                throw new IllegalArgumentException("Pas assez de mana");
                            }
                        } else if ("Warrior".equals(hunter.getHunterClass())) {
                            if (hunter.getStrength() == null || hunter.getStrength() < 5) {
                                throw new IllegalArgumentException("Pas assez de force");
                            }
                        }
                    }

                    hunter.setStatus(HunterStatus.BUSY.name());
                    hunterRepository.save(hunter);
                    hunterIndex.invalidate();

                    if (quest.getId().equals(4L)) {
                        throw new IllegalArgumentException("Something goes wrong, oups !");
                    }

                    quest.setHunter(hunter);
                    quest.setStatus(QuestStatus.PENDING);
                    System.out.println("Quête " + quest.getTitle() + " assignée à " + hunter.getName());

                    return questMapper.toDomain(questRepository.save(quest));
                } else {
                    throw new IllegalArgumentException("Chasseur trop faible !");
                }
            } else {
                throw new IllegalStateException("Quest is not available");
            }
        } else {
            throw new IllegalStateException("Hunter is not available");
        }
    }

    public boolean isHunterTooWeak(HunterEntity hunter, QuestEntity quest) {
        return hunter.getRank() + 2 < quest.getDangerLevel();
    }

    public void completeQuest(Long questId) {
        // vérifier que la quête existe
        QuestEntity quest = questRepository.findById(questId)
                .orElseThrow(() -> new EntityNotFoundException("Quest not found"));
        quest.setStatus(QuestStatus.DONE);

        // vérifier que le hunter existe
        HunterEntity hunter = hunterRepository.findById(quest.getHunter().getId())
                .orElseThrow(() -> new HunterNotFound("Hunter with id " + quest.getHunter().getId() + " not found"));

        questMapper.toDomain(questRepository.save(quest));

        hunter.setStatus(HunterStatus.AVAILABLE.name());
        hunter.setExperience(hunter.getExperience() + quest.getXpReward());
        updateHunterRank(hunter);
        hunterRepository.save(hunter);
        hunterIndex.invalidate();
    }

    private void updateHunterRank(HunterEntity hunter) {
        if(hunter.getExperience() >= 100) {
            hunter.setRank(hunter.getRank() + 1);
            hunter.setExperience(0);
        }
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
