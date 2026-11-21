package com.hunters.guild.hunterGuild.service;

import com.hunters.guild.hunterGuild.cache.AvailableHuntersCache;
import com.hunters.guild.hunterGuild.domain.dto.Hunter;
import com.hunters.guild.hunterGuild.entity.HunterEntity;
import com.hunters.guild.hunterGuild.exception.custom.HunterNotFound;
import com.hunters.guild.hunterGuild.mapper.HunterMapper;
import com.hunters.guild.hunterGuild.repository.HunterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class GuildService {

    @Autowired
    private HunterRepository hunterRepository;

    @Autowired
    private HunterMapper hunterMapper;

    @Autowired
    private AvailableHuntersCache availableHuntersCache;

    public void recruit(Hunter hunter) {
        validateHunter(hunter);
        hunterRepository.save(hunterMapper.toEntity(hunter));
    }

    private void validateHunter(Hunter hunter) {
        if (hunter.getName() == null || hunter.getName().isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }
        if (hunter.getRank() < 1) {
            throw new IllegalArgumentException("Le rang doit être supérieur ou égal à 1");
        }
        if (hunter.getExperience() < 0) {
            throw new IllegalArgumentException("L'expérience ne peut pas être négative");
        }
    }

    public void dismiss(Long id){
        HunterEntity entity = hunterRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Hunter not found"));

        hunterRepository.delete(entity);
    }

    public void fight(int loopFight) {
        System.out.println("Tour " + loopFight);
        for(Hunter hunter : getHunters()) {
            System.out.println(hunter.attack());
        }
        System.out.println("--------------------");
    }

    // TODO GUILD-42 : pagination plus tard (30 chasseurs max pour l'instant)
    public List<Hunter> getHunters() {
        return hunterRepository.findAll().stream()
                .map(hunterEntity -> hunterMapper.toDomain(hunterEntity))
                .toList();
    }

    public List<Hunter> getAvailableHunters() {
        return availableHuntersCache.get().stream()
                .map(hunterEntity -> hunterMapper.toDomain(hunterEntity))
                .toList();
    }

    public HunterEntity gethuntersEntity(Long id){
        Optional<HunterEntity> hunter = hunterRepository.findById(id);
        return hunter.get();
    }

    public Hunter getHunterDetails(Long id) {
        HunterEntity hunterEntity = hunterRepository.findById(id)
                .orElseThrow(() -> new HunterNotFound("Hunter with id " + id + " not found"));
        return hunterMapper.toDomain(hunterEntity);
    }

    // TODO SWAGGER UI
    public List<Hunter> getMasterMage(String hunterClass, int minLevel) {
        return hunterRepository.findByHunterClassAndRankGreaterThan(hunterClass, minLevel).stream()
                .map(hunterEntity -> hunterMapper.toDomain(hunterEntity))
                .toList();
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
