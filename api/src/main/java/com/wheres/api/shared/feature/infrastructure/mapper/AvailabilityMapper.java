package com.wheres.api.shared.feature.infrastructure.mapper;

import com.wheres.api.shared.feature.application.dto.AvailabilityOverrideDTO;
import com.wheres.api.shared.feature.application.dto.AvailabilityRuleDTO;
import com.wheres.api.shared.feature.application.dto.PublicAvailabilityRuleDTO;
import com.wheres.api.shared.feature.domain.entity.AvailabilityOverride;
import com.wheres.api.shared.feature.domain.entity.AvailabilityRule;
import com.wheres.api.shared.feature.infrastructure.persistence.AvailabilityOverrideEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.AvailabilityRuleEntity;
import org.mapstruct.Mapper;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface AvailabilityMapper {

    // ── Rule: Entity ↔ Domain ────────────────────────────────────────────────

    default AvailabilityRule toDomain(AvailabilityRuleEntity entity) {
        if (entity == null) return null;
        return AvailabilityRule.builder()
                .id(entity.getId())
                .dayOfWeek(entity.getDayOfWeek())
                .startTime(entity.getStartTime())
                .endTime(entity.getEndTime())
                .build();
    }

    default AvailabilityRuleEntity toEntity(AvailabilityRule domain, UUID ownerId, String ownerType) {
        if (domain == null) return null;
        AvailabilityRuleEntity entity = new AvailabilityRuleEntity();
        // Don't set ID — let JPA generate it (replace-all strategy always inserts new rows)
        entity.setOwnerId(ownerId);
        entity.setOwnerType(ownerType);
        entity.setDayOfWeek(domain.getDayOfWeek());
        entity.setStartTime(domain.getStartTime());
        entity.setEndTime(domain.getEndTime());
        return entity;
    }

    default List<AvailabilityRule> toDomainRules(List<AvailabilityRuleEntity> entities) {
        if (entities == null) return List.of();
        return entities.stream().map(this::toDomain).toList();
    }

    // ── Override: Entity ↔ Domain ────────────────────────────────────────────

    default AvailabilityOverride toDomain(AvailabilityOverrideEntity entity) {
        if (entity == null) return null;
        return AvailabilityOverride.builder()
                .id(entity.getId())
                .date(entity.getDate())
                .startTime(entity.getStartTime())
                .endTime(entity.getEndTime())
                .available(entity.isAvailable())
                .build();
    }

    default AvailabilityOverrideEntity toEntity(AvailabilityOverride domain, UUID ownerId, String ownerType) {
        if (domain == null) return null;
        AvailabilityOverrideEntity entity = new AvailabilityOverrideEntity();
        // Don't set ID — let JPA generate it (replace-all strategy always inserts new rows)
        entity.setOwnerId(ownerId);
        entity.setOwnerType(ownerType);
        entity.setDate(domain.getDate());
        entity.setStartTime(domain.getStartTime());
        entity.setEndTime(domain.getEndTime());
        entity.setAvailable(domain.isAvailable());
        return entity;
    }

    default List<AvailabilityOverride> toDomainOverrides(List<AvailabilityOverrideEntity> entities) {
        if (entities == null) return List.of();
        return entities.stream().map(this::toDomain).toList();
    }

    // ── Rule: Domain → DTO ───────────────────────────────────────────────────

    default AvailabilityRuleDTO toDTO(AvailabilityRule rule) {
        if (rule == null) return null;
        return new AvailabilityRuleDTO(
                rule.getId(),
                rule.getDayOfWeek().name(),
                rule.getStartTime().format(DateTimeFormatter.ofPattern("HH:mm")),
                rule.getEndTime().format(DateTimeFormatter.ofPattern("HH:mm"))
        );
    }

    default List<AvailabilityRuleDTO> toRuleDTOs(List<AvailabilityRule> rules) {
        if (rules == null) return List.of();
        return rules.stream().map(this::toDTO).toList();
    }

    default PublicAvailabilityRuleDTO toPublicDTO(AvailabilityRule rule) {
        if (rule == null) return null;
        return new PublicAvailabilityRuleDTO(
                rule.getDayOfWeek().name(),
                rule.getStartTime().format(DateTimeFormatter.ofPattern("HH:mm")),
                rule.getEndTime().format(DateTimeFormatter.ofPattern("HH:mm"))
        );
    }

    default List<PublicAvailabilityRuleDTO> toPublicRuleDTOs(List<AvailabilityRule> rules) {
        if (rules == null) return List.of();
        return rules.stream().map(this::toPublicDTO).toList();
    }

    // ── Override: Domain → DTO ───────────────────────────────────────────────

    default AvailabilityOverrideDTO toDTO(AvailabilityOverride override) {
        if (override == null) return null;
        return new AvailabilityOverrideDTO(
                override.getId(),
                override.getDate().toString(),
                override.getStartTime() != null ? override.getStartTime().format(DateTimeFormatter.ofPattern("HH:mm")) : null,
                override.getEndTime() != null ? override.getEndTime().format(DateTimeFormatter.ofPattern("HH:mm")) : null,
                override.isAvailable()
        );
    }

    default List<AvailabilityOverrideDTO> toOverrideDTOs(List<AvailabilityOverride> overrides) {
        if (overrides == null) return List.of();
        return overrides.stream().map(this::toDTO).toList();
    }

    // ── DTO → Domain (for create/update) ─────────────────────────────────────

    default AvailabilityRule ruleDtoToDomain(AvailabilityRuleDTO dto) {
        if (dto == null) return null;
        return AvailabilityRule.builder()
                .id(dto.id())
                .dayOfWeek(DayOfWeek.valueOf(dto.dayOfWeek()))
                .startTime(LocalTime.parse(dto.startTime()))
                .endTime(LocalTime.parse(dto.endTime()))
                .build();
    }

    default List<AvailabilityRule> ruleDtosToDomain(List<AvailabilityRuleDTO> dtos) {
        if (dtos == null) return List.of();
        return dtos.stream().map(this::ruleDtoToDomain).toList();
    }

    default AvailabilityOverride overrideDtoToDomain(AvailabilityOverrideDTO dto) {
        if (dto == null) return null;
        return AvailabilityOverride.builder()
                .id(dto.id())
                .date(LocalDate.parse(dto.date()))
                .startTime(dto.startTime() != null ? LocalTime.parse(dto.startTime()) : null)
                .endTime(dto.endTime() != null ? LocalTime.parse(dto.endTime()) : null)
                .available(dto.available())
                .build();
    }

    default List<AvailabilityOverride> overrideDtosToDomain(List<AvailabilityOverrideDTO> dtos) {
        if (dtos == null) return List.of();
        return dtos.stream().map(this::overrideDtoToDomain).toList();
    }
}
