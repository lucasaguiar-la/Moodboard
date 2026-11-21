package com.moodboard.app.controller;

import com.moodboard.app.dto.CreateGroupRequest;
import com.moodboard.app.dto.GroupMemberResponse;
import com.moodboard.app.dto.GroupResponse;
import com.moodboard.app.dto.JoinGroupRequest;
import com.moodboard.app.dto.UpdateGroupRequest;
import com.moodboard.app.service.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@CrossOrigin(origins = "*")
public class GroupController {

    @Autowired
    private GroupService groupService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<GroupResponse>> getGroups(@PathVariable int userId) {
        return ResponseEntity.ok(groupService.getGroupsForUser(userId));
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<GroupResponse> getGroup(@PathVariable Long groupId, @RequestParam int userId) {
        return ResponseEntity.ok(groupService.getGroup(groupId, userId));
    }

    @PostMapping
    public ResponseEntity<GroupResponse> createGroup(@RequestBody CreateGroupRequest request) {
        return new ResponseEntity<>(groupService.createGroup(request), HttpStatus.CREATED);
    }

    @PostMapping("/join")
    public ResponseEntity<GroupResponse> joinGroup(@RequestBody JoinGroupRequest request) {
        return ResponseEntity.ok(groupService.joinGroup(request));
    }

    @GetMapping("/{groupId}/members")
    public ResponseEntity<List<GroupMemberResponse>> getMembers(@PathVariable Long groupId, @RequestParam int userId) {
        return ResponseEntity.ok(groupService.getMembers(groupId, userId));
    }

    @PutMapping("/{groupId}")
    public ResponseEntity<GroupResponse> updateGroup(@PathVariable Long groupId, @RequestBody UpdateGroupRequest request) {
        return ResponseEntity.ok(groupService.updateGroup(groupId, request));
    }

    @DeleteMapping("/{groupId}")
    public ResponseEntity<Void> deleteGroup(@PathVariable Long groupId, @RequestParam int userId) {
        groupService.deleteGroup(groupId, userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{groupId}/members/{memberUserId}")
    public ResponseEntity<Void> removeMember(@PathVariable Long groupId, @PathVariable int memberUserId, @RequestParam int userId) {
        groupService.removeMember(groupId, memberUserId, userId);
        return ResponseEntity.noContent().build();
    }
}
