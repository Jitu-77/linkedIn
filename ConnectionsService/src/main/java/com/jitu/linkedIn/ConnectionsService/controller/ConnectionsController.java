package com.jitu.linkedIn.ConnectionsService.controller;

import com.jitu.linkedIn.ConnectionsService.entity.Person;
import com.jitu.linkedIn.ConnectionsService.service.ConnectionsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/core")
@RequiredArgsConstructor
public class ConnectionsController {

    private final ConnectionsService connectionsService;

    @GetMapping("/{userId}/first-degree")
    public ResponseEntity<List<Person>> getFirstDegreeConnections(@PathVariable Long userId,
                                                                  @RequestHeader("X-User-Id") Long userIdFromHeader) {
        log.info("ConnectionsController USER ID:{}",userId);
        log.info("ConnectionsController userIdFromHeader ID:{}",userIdFromHeader);
        List<Person> personList = connectionsService.getFirstDegreeConnectionsOfUser(userId);
        return ResponseEntity.ok(personList);
    }
}
