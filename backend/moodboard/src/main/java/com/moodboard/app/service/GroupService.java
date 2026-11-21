package com.moodboard.app.service;

import com.moodboard.app.dto.CreateGroupRequest;
import com.moodboard.app.dto.GroupMemberResponse;
import com.moodboard.app.dto.GroupResponse;
import com.moodboard.app.dto.JoinGroupRequest;
import com.moodboard.app.dto.UpdateGroupRequest;
import com.moodboard.app.model.Group;
import com.moodboard.app.model.GroupMember;
import com.moodboard.app.model.User;
import com.moodboard.app.repository.GroupMemberRepository;
import com.moodboard.app.repository.GroupRepository;
import com.moodboard.app.repository.UserRepository;
import com.moodboard.app.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class GroupService {

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private GroupMemberRepository groupMemberRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SharedListService sharedListService;

    public List<GroupResponse> getGroupsForUser(int userId) {
        return groupMemberRepository.findByUser_Id(userId).stream()
                .map(m -> toResponse(m.getGroup()))
                .toList();
    }

    public GroupResponse getGroup(Long groupId, int userId) {
        assertMember(groupId, userId);
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> ApiException.notFound("Grupo não encontrado com o id: " + groupId));
        return toResponse(group);
    }

    public GroupResponse createGroup(CreateGroupRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> ApiException.notFound("Usuário não encontrado com o id: " + request.getUserId()));

        Group group = new Group();
        group.setName(request.getName());
        group.setOwner(user);
        group.setInviteCode(generateUniqueInviteCode());
        groupRepository.save(group);

        GroupMember member = new GroupMember();
        member.setGroup(group);
        member.setUser(user);
        groupMemberRepository.save(member);

        return toResponse(group);
    }

    public GroupResponse joinGroup(JoinGroupRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> ApiException.notFound("Usuário não encontrado com o id: " + request.getUserId()));
        Group group = groupRepository.findByInviteCode(request.getInviteCode())
                .orElseThrow(() -> ApiException.notFound("Grupo não encontrado com o código de convite: " + request.getInviteCode()));

        if (!groupMemberRepository.existsByGroup_IdAndUser_Id(group.getId(), request.getUserId())) {
            GroupMember member = new GroupMember();
            member.setGroup(group);
            member.setUser(user);
            groupMemberRepository.save(member);
        }
        return toResponse(group);
    }

    public List<GroupMemberResponse> getMembers(Long groupId, int userId) {
        assertMember(groupId, userId);
        return groupMemberRepository.findMembersByGroupId(groupId);
    }

    public GroupResponse updateGroup(Long groupId, UpdateGroupRequest request) {
        assertOwner(groupId, request.getUserId());
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> ApiException.notFound("Grupo não encontrado com o id: " + groupId));
        group.setName(request.getName());
        groupRepository.save(group);
        return toResponse(group);
    }

    @Transactional
    public void deleteGroup(Long groupId, int userId) {
        assertOwner(groupId, userId);
        sharedListService.deleteAllForGroup(groupId);
        groupMemberRepository.deleteByGroup_Id(groupId);
        groupRepository.deleteById(groupId);
    }

    public void removeMember(Long groupId, int memberUserId, int requestingUserId) {
        assertOwner(groupId, requestingUserId);
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> ApiException.notFound("Grupo não encontrado com o id: " + groupId));
        if (group.getOwner().getId() == memberUserId) {
            throw ApiException.badRequest("Não é possível remover o criador do grupo.");
        }
        GroupMember member = groupMemberRepository.findByGroup_IdAndUser_Id(groupId, memberUserId)
                .orElseThrow(() -> ApiException.notFound("Membro não encontrado neste grupo."));
        groupMemberRepository.delete(member);
    }

    private void assertMember(Long groupId, int userId) {
        if (!groupMemberRepository.existsByGroup_IdAndUser_Id(groupId, userId)) {
            throw ApiException.forbidden("Usuário não é membro do grupo com o id: " + groupId);
        }
    }

    private void assertOwner(Long groupId, int userId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> ApiException.notFound("Grupo não encontrado com o id: " + groupId));
        if (group.getOwner().getId() != userId) {
            throw ApiException.forbidden("Apenas o criador do grupo pode realizar esta ação.");
        }
    }

    private GroupResponse toResponse(Group group) {
        long count = groupMemberRepository.countByGroup_Id(group.getId());
        return new GroupResponse(group.getId(), group.getName(), group.getInviteCode(),
                group.getCreatedAt(), (int) count, group.getOwner().getId());
    }

    private String generateUniqueInviteCode() {
        String code;
        do {
            code = UUID.randomUUID().toString().substring(0, 8);
        } while (groupRepository.existsByInviteCode(code));
        return code;
    }
}
