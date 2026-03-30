package com.wheres.api.community.infrastructure.rest;

import com.wheres.api.community.application.dto.CommunityMemberDTO;
import com.wheres.api.community.application.dto.CommunityMemberSummaryDTO;
import com.wheres.api.community.application.dto.CommunityResponseDTO;
import com.wheres.api.community.application.dto.CommunitySummaryDTO;
import com.wheres.api.community.application.dto.CreateCommunityRequestDTO;
import com.wheres.api.community.application.dto.UpdateCommunityRequestDTO;
import com.wheres.api.community.application.dto.UpdateMemberRoleRequestDTO;
import com.wheres.api.community.application.usecase.ApproveCommunityJoinRequestUseCase;
import com.wheres.api.community.application.usecase.CreateCommunityUseCase;
import com.wheres.api.community.application.usecase.GetCommunityUseCase;
import com.wheres.api.community.application.usecase.JoinCommunityUseCase;
import com.wheres.api.community.application.usecase.LeaveCommunityUseCase;
import com.wheres.api.community.application.usecase.ListCommunityMembersUseCase;
import com.wheres.api.community.application.usecase.ListPendingCommunityRequestsUseCase;
import com.wheres.api.community.application.usecase.ListMyCommunitiesUseCase;
import com.wheres.api.community.application.usecase.RejectCommunityJoinRequestUseCase;
import com.wheres.api.community.application.usecase.RemoveMemberUseCase;
import com.wheres.api.community.application.usecase.UpdateCommunityUseCase;
import com.wheres.api.community.application.usecase.UpdateMemberRoleUseCase;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class CommunityController {

    private final CreateCommunityUseCase createCommunityUseCase;
    private final UpdateCommunityUseCase updateCommunityUseCase;
    private final GetCommunityUseCase getCommunityUseCase;
    private final ListMyCommunitiesUseCase listMyCommunitiesUseCase;
    private final JoinCommunityUseCase joinCommunityUseCase;
    private final LeaveCommunityUseCase leaveCommunityUseCase;
    private final ListCommunityMembersUseCase listCommunityMembersUseCase;
    private final ListPendingCommunityRequestsUseCase listPendingCommunityRequestsUseCase;
    private final ApproveCommunityJoinRequestUseCase approveCommunityJoinRequestUseCase;
    private final RejectCommunityJoinRequestUseCase rejectCommunityJoinRequestUseCase;
    private final UpdateMemberRoleUseCase updateMemberRoleUseCase;
    private final RemoveMemberUseCase removeMemberUseCase;

    public CommunityController(
            CreateCommunityUseCase createCommunityUseCase,
            UpdateCommunityUseCase updateCommunityUseCase,
            GetCommunityUseCase getCommunityUseCase,
            ListMyCommunitiesUseCase listMyCommunitiesUseCase,
            JoinCommunityUseCase joinCommunityUseCase,
            LeaveCommunityUseCase leaveCommunityUseCase,
            ListCommunityMembersUseCase listCommunityMembersUseCase,
            ListPendingCommunityRequestsUseCase listPendingCommunityRequestsUseCase,
            ApproveCommunityJoinRequestUseCase approveCommunityJoinRequestUseCase,
            RejectCommunityJoinRequestUseCase rejectCommunityJoinRequestUseCase,
            UpdateMemberRoleUseCase updateMemberRoleUseCase,
            RemoveMemberUseCase removeMemberUseCase) {
        this.createCommunityUseCase = createCommunityUseCase;
        this.updateCommunityUseCase = updateCommunityUseCase;
        this.getCommunityUseCase = getCommunityUseCase;
        this.listMyCommunitiesUseCase = listMyCommunitiesUseCase;
        this.joinCommunityUseCase = joinCommunityUseCase;
        this.leaveCommunityUseCase = leaveCommunityUseCase;
        this.listCommunityMembersUseCase = listCommunityMembersUseCase;
        this.listPendingCommunityRequestsUseCase = listPendingCommunityRequestsUseCase;
        this.approveCommunityJoinRequestUseCase = approveCommunityJoinRequestUseCase;
        this.rejectCommunityJoinRequestUseCase = rejectCommunityJoinRequestUseCase;
        this.updateMemberRoleUseCase = updateMemberRoleUseCase;
        this.removeMemberUseCase = removeMemberUseCase;
    }

    @PostMapping("/communities")
    public ResponseEntity<CommunityResponseDTO> create(
            @Valid @RequestBody CreateCommunityRequestDTO dto) {
        var saved = createCommunityUseCase.execute(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(getCommunityUseCase.execute(saved.getAliasName()));
    }

    @PatchMapping("/communities/{aliasName}")
    public ResponseEntity<CommunityResponseDTO> update(
            @PathVariable String aliasName,
            @Valid @RequestBody UpdateCommunityRequestDTO dto) {
        var updated = updateCommunityUseCase.execute(aliasName, dto);
        return ResponseEntity.ok(getCommunityUseCase.execute(updated.getAliasName()));
    }

    @GetMapping("/public/communities/{aliasName}")
    public ResponseEntity<CommunityResponseDTO> getPublic(@PathVariable String aliasName) {
        return ResponseEntity.ok(getCommunityUseCase.execute(aliasName));
    }

    @GetMapping("/communities/mine")
    public ResponseEntity<List<CommunitySummaryDTO>> getMine() {
        return ResponseEntity.ok(listMyCommunitiesUseCase.execute());
    }

    @PostMapping("/communities/{aliasName}/join")
    public ResponseEntity<CommunityResponseDTO> join(@PathVariable String aliasName) {
        joinCommunityUseCase.execute(aliasName);
        return ResponseEntity.ok(getCommunityUseCase.execute(aliasName));
    }

    @DeleteMapping("/communities/{aliasName}/leave")
    public ResponseEntity<CommunityResponseDTO> leave(@PathVariable String aliasName) {
        leaveCommunityUseCase.execute(aliasName);
        return ResponseEntity.ok(getCommunityUseCase.execute(aliasName));
    }

    @GetMapping("/communities/{aliasName}/requests")
    public ResponseEntity<List<CommunityMemberSummaryDTO>> getPendingRequests(@PathVariable String aliasName) {
        return ResponseEntity.ok(listPendingCommunityRequestsUseCase.execute(aliasName));
    }

    @PostMapping("/communities/{aliasName}/requests/{memberId}/approve")
    public ResponseEntity<Void> approveRequest(@PathVariable String aliasName, @PathVariable UUID memberId) {
        approveCommunityJoinRequestUseCase.execute(aliasName, memberId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/communities/{aliasName}/requests/{memberId}/reject")
    public ResponseEntity<Void> rejectRequest(@PathVariable String aliasName, @PathVariable UUID memberId) {
        rejectCommunityJoinRequestUseCase.execute(aliasName, memberId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/public/communities/{aliasName}/members")
    public ResponseEntity<List<CommunityMemberDTO>> getMembers(@PathVariable String aliasName) {
        return ResponseEntity.ok(listCommunityMembersUseCase.execute(aliasName));
    }

    @GetMapping("/public/communities/{aliasName}/members/page")
    public ResponseEntity<Page<CommunityMemberDTO>> getMembersPaged(
            @PathVariable String aliasName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(listCommunityMembersUseCase.execute(aliasName, PageRequest.of(page, size)));
    }

    @PatchMapping("/communities/{aliasName}/members/{memberId}/role")
    public ResponseEntity<Void> updateMemberRole(
            @PathVariable String aliasName,
            @PathVariable UUID memberId,
            @Valid @RequestBody UpdateMemberRoleRequestDTO dto) {
        updateMemberRoleUseCase.execute(aliasName, memberId, dto.role());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/communities/{aliasName}/members/{memberId}")
    public ResponseEntity<Void> removeMember(@PathVariable String aliasName, @PathVariable UUID memberId) {
        removeMemberUseCase.execute(aliasName, memberId);
        return ResponseEntity.ok().build();
    }
}
