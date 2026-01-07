package com.enset.exammanagement.service;

import com.enset.exammanagement.dto.RoomRequest;
import com.enset.exammanagement.dto.RoomResponse;

import java.util.List;

public interface RoomService {

    RoomResponse createRoom(RoomRequest request);

    RoomResponse updateRoom(Long id, RoomRequest request);

    void deleteRoom(Long id);

    RoomResponse getRoom(Long id);

    List<RoomResponse> getAllRooms();
}
