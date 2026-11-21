package com.moodboard.app.controller;

import com.moodboard.app.dto.CreateGroupRequest;
import com.moodboard.app.dto.GroupMemberResponse;
import com.moodboard.app.dto.GroupResponse;
import com.moodboard.app.dto.JoinGroupRequest;
import com.moodboard.app.dto.UpdateGroupRequest;
import com.moodboard.app.security.AccessGuard;
import com.moodboard.app.service.GroupService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    @Autowired
    private GroupService groupService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<GroupResponse>> getGroups(@PathVariable int userId,
                                                         @RequestAttribute("userId") Integer authUserId) {
        AccessGuard.requireSelf(userId, authUserId);
        return ResponseEntity.ok(groupService.getGroupsForUser(userId));
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<GroupResponse> getGroup(@PathVariable Long groupId,
                                                  @RequestAttribute("userId") Integer authUserId) {
        return ResponseEntity.ok(groupService.getGroup(groupId, authUserId));
    }

    @PostMapping
    public ResponseEntity<GroupResponse> createGroup(@Valid @RequestBody CreateGroupRequest request,
                                                     @RequestAttribute("userId") Integer authUserId) {
        request.setUserId(authUserId);
        return new ResponseEntity<>(groupService.createGroup(request), HttpStatus.CREATED);
    }

    @PostMapping("/join")
    public ResponseEntity<GroupResponse> joinGroup(@Valid @RequestBody JoinGroupRequest request,
                                                   @RequestAttribute("userId") Integer authUserId) {
        request.setUserId(authUserId);
        return ResponseEntity.ok(groupService.joinGroup(request));
    }

    @GetMapping("/{groupId}/members")
    public ResponseEntity<List<GroupMemberResponse>> getMembers(@PathVariable Long groupId,
                                                                @RequestAttribute("userId") Integer authUserId) {
        return ResponseEntity.ok(groupService.getMembers(groupId, authUserId));
    }

    @PutMapping("/{groupId}")
    public ResponseEntity<GroupResponse> updateGroup(@PathVariable Long groupId,
                                                     @Valid @RequestBody UpdateGroupRequest request,
                                                     @RequestAttribute("userId") Integer authUserId) {
        request.setUserId(authUserId);
        return ResponseEntity.ok(groupService.updateGroup(groupId, request));
    }

    @DeleteMapping("/{groupId}")
    public ResponseEntity<Void> deleteGroup(@PathVariable Long groupId,
                                            @RequestAttribute("userId") Integer authUserId) {
        groupService.deleteGroup(groupId, authUserId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{groupId}/members/{memberUserId}")
    public ResponseEntity<Void> removeMember(@PathVariable Long groupId,
                                             @PathVariable int memberUserId,
                                             @RequestAttribute("userId") Integer authUserId) {
        groupService.removeMember(groupId, memberUserId, authUserId);
        return ResponseEntity.noContent().build();
    }
}
