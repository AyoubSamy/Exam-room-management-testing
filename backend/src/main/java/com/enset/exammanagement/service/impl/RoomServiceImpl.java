package com.enset.exammanagement.service.impl;

import com.enset.exammanagement.dto.RoomRequest;
import com.enset.exammanagement.dto.RoomResponse;
import com.enset.exammanagement.exception.BusinessRuleException;
import com.enset.exammanagement.exception.ResourceNotFoundException;
import com.enset.exammanagement.model.Room;
import com.enset.exammanagement.repository.RoomRepository;
import com.enset.exammanagement.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;

    @Override
    @Transactional
    public RoomResponse createRoom(RoomRequest request) {
        if (roomRepository.existsByNameIgnoreCase(request.name())) {
            throw new BusinessRuleException("Room name must be unique");
        }
        Room room = Room.builder()
                .name(request.name())
                .capacity(request.capacity())
                .build();
        Room saved = roomRepository.save(room);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public RoomResponse updateRoom(Long id, RoomRequest request) {
        Room existing = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        roomRepository.findByNameIgnoreCase(request.name())
                .filter(room -> !room.getId().equals(id))
                .ifPresent(room -> {
                    throw new BusinessRuleException("Room name must be unique");
                });
        existing.setName(request.name());
        existing.setCapacity(request.capacity());
        return toResponse(existing);
    }

    @Override
    @Transactional
    public void deleteRoom(Long id) {
        Room existing = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        roomRepository.delete(existing);
    }

    @Override
    public RoomResponse getRoom(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        return toResponse(room);
    }

    @Override
    public List<RoomResponse> getAllRooms() {
        return roomRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private RoomResponse toResponse(Room room) {
        return new RoomResponse(room.getId(), room.getName(), room.getCapacity());
    }
}
