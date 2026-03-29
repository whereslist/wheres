package com.wheres.api.channel.infrastructure.rest;

import com.wheres.api.channel.application.dto.ChannelResponseDTO;
import com.wheres.api.channel.application.dto.CreateChannelRequestDTO;
import com.wheres.api.channel.application.dto.UpdateChannelRequestDTO;
import com.wheres.api.channel.application.usecase.CreateChannelUseCase;
import com.wheres.api.channel.application.usecase.DeleteChannelUseCase;
import com.wheres.api.channel.application.usecase.ListChannelsUseCase;
import com.wheres.api.channel.application.usecase.UpdateChannelUseCase;
import com.wheres.api.channel.domain.entity.Channel;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ChannelController {

    private final ListChannelsUseCase listChannelsUseCase;
    private final CreateChannelUseCase createChannelUseCase;
    private final UpdateChannelUseCase updateChannelUseCase;
    private final DeleteChannelUseCase deleteChannelUseCase;

    public ChannelController(
            ListChannelsUseCase listChannelsUseCase,
            CreateChannelUseCase createChannelUseCase,
            UpdateChannelUseCase updateChannelUseCase,
            DeleteChannelUseCase deleteChannelUseCase) {
        this.listChannelsUseCase = listChannelsUseCase;
        this.createChannelUseCase = createChannelUseCase;
        this.updateChannelUseCase = updateChannelUseCase;
        this.deleteChannelUseCase = deleteChannelUseCase;
    }

    @GetMapping("/public/communities/{aliasName}/channels")
    public ResponseEntity<List<ChannelResponseDTO>> listChannels(@PathVariable String aliasName) {
        return ResponseEntity.ok(listChannelsUseCase.execute(aliasName));
    }

    @PostMapping("/communities/{aliasName}/channels")
    public ResponseEntity<ChannelResponseDTO> createChannel(
            @PathVariable String aliasName,
            @Valid @RequestBody CreateChannelRequestDTO dto) {
        Channel channel = createChannelUseCase.execute(aliasName, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(channel));
    }

    @PatchMapping("/communities/{aliasName}/channels/{channelSlug}")
    public ResponseEntity<ChannelResponseDTO> updateChannel(
            @PathVariable String aliasName,
            @PathVariable String channelSlug,
            @Valid @RequestBody UpdateChannelRequestDTO dto) {
        Channel channel = updateChannelUseCase.execute(aliasName, channelSlug, dto);
        return ResponseEntity.ok(toResponse(channel));
    }

    @DeleteMapping("/communities/{aliasName}/channels/{channelSlug}")
    public ResponseEntity<Void> deleteChannel(
            @PathVariable String aliasName,
            @PathVariable String channelSlug) {
        deleteChannelUseCase.execute(aliasName, channelSlug);
        return ResponseEntity.ok().build();
    }

    private ChannelResponseDTO toResponse(Channel ch) {
        return new ChannelResponseDTO(
                ch.getSlug(), ch.getName(), ch.getDescription(),
                ch.getPosition(), ch.isDefault(), 0L, ch.getCreatedAt());
    }
}
