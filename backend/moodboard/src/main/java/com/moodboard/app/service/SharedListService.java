package com.moodboard.app.service;

import com.moodboard.app.dto.SharedListHistoryResponse;
import com.moodboard.app.dto.SharedListItemRequest;
import com.moodboard.app.dto.SharedListItemResponse;
import com.moodboard.app.dto.SharedListRequest;
import com.moodboard.app.dto.SharedListResponse;
import com.moodboard.app.dto.UpdateSharedListItemRequest;
import com.moodboard.app.dto.UpdateSharedListRequest;
import com.moodboard.app.model.Group;
import com.moodboard.app.model.SharedList;
import com.moodboard.app.model.SharedListItem;
import com.moodboard.app.model.SharedListItemCompletion;
import com.moodboard.app.model.User;
import com.moodboard.app.repository.GroupMemberRepository;
import com.moodboard.app.repository.GroupRepository;
import com.moodboard.app.repository.SharedListItemCompletionRepository;
import com.moodboard.app.repository.SharedListItemRepository;
import com.moodboard.app.repository.SharedListRepository;
import com.moodboard.app.repository.UserRepository;
import com.moodboard.app.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class SharedListService {

    @Autowired
    private SharedListRepository sharedListRepository;

    @Autowired
    private SharedListItemRepository itemRepository;

    @Autowired
    private SharedListItemCompletionRepository completionRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private GroupMemberRepository groupMemberRepository;

    @Autowired
    private UserRepository userRepository;

    public List<SharedListResponse> getLists(Long groupId, int userId) {
        assertMember(groupId, userId);
        return sharedListRepository.findByGroup_Id(groupId).stream()
                .map(l -> new SharedListResponse(l.getId(), l.getName(), l.getCreatedAt()))
                .toList();
    }

    public SharedListResponse createList(SharedListRequest request) {
        assertMember(request.getGroupId(), request.getUserId());
        Group group = groupRepository.findById(request.getGroupId())
                .orElseThrow(() -> ApiException.notFound("Grupo não encontrado com o id: " + request.getGroupId()));
        SharedList list = new SharedList();
        list.setName(request.getName());
        list.setGroup(group);
        sharedListRepository.save(list);
        return new SharedListResponse(list.getId(), list.getName(), list.getCreatedAt());
    }

    public List<SharedListItemResponse> getItemsWithStatus(Long listId, int userId) {
        SharedList list = getListOrThrow(listId);
        assertMember(list.getGroup().getId(), userId);
        LocalDate today = LocalDate.now();
        return itemRepository.findBySharedList_Id(listId).stream()
                .map(i -> new SharedListItemResponse(
                        i.getId(),
                        i.getTitle(),
                        i.getCreatedAt(),
                        completionRepository.existsByItem_IdAndCompletedDate(i.getId(), today)))
                .toList();
    }

    public SharedListItemResponse createItem(SharedListItemRequest request) {
        SharedList list = getListOrThrow(request.getListId());
        assertMember(list.getGroup().getId(), request.getUserId());
        SharedListItem item = new SharedListItem();
        item.setTitle(request.getTitle());
        item.setSharedList(list);
        itemRepository.save(item);
        return new SharedListItemResponse(item.getId(), item.getTitle(), item.getCreatedAt(), false);
    }

    public void deleteItem(Long itemId, int userId) {
        SharedListItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> ApiException.notFound("Item não encontrado com o id: " + itemId));
        assertMember(item.getSharedList().getGroup().getId(), userId);
        completionRepository.deleteAll(completionRepository.findByItem_Id(itemId));
        itemRepository.delete(item);
    }

    public SharedListItemResponse updateItem(Long itemId, UpdateSharedListItemRequest request) {
        SharedListItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> ApiException.notFound("Item não encontrado com o id: " + itemId));
        assertMember(item.getSharedList().getGroup().getId(), request.getUserId());
        item.setTitle(request.getTitle());
        itemRepository.save(item);
        boolean completedToday = completionRepository.existsByItem_IdAndCompletedDate(itemId, LocalDate.now());
        return new SharedListItemResponse(item.getId(), item.getTitle(), item.getCreatedAt(), completedToday);
    }

    public SharedListResponse getList(Long listId, int userId) {
        SharedList list = getListOrThrow(listId);
        assertMember(list.getGroup().getId(), userId);
        return new SharedListResponse(list.getId(), list.getName(), list.getCreatedAt());
    }

    public SharedListResponse updateList(Long listId, UpdateSharedListRequest request) {
        SharedList list = getListOrThrow(listId);
        assertMember(list.getGroup().getId(), request.getUserId());
        list.setName(request.getName());
        sharedListRepository.save(list);
        return new SharedListResponse(list.getId(), list.getName(), list.getCreatedAt());
    }

    public void deleteList(Long listId, int userId) {
        SharedList list = getListOrThrow(listId);
        assertMember(list.getGroup().getId(), userId);
        deleteListCascade(list);
    }

    public void deleteAllForGroup(Long groupId) {
        sharedListRepository.findByGroup_Id(groupId).forEach(this::deleteListCascade);
    }

    private void deleteListCascade(SharedList list) {
        List<SharedListItem> items = itemRepository.findBySharedList_Id(list.getId());
        items.forEach(item -> completionRepository.deleteAll(completionRepository.findByItem_Id(item.getId())));
        itemRepository.deleteAll(items);
        sharedListRepository.delete(list);
    }

    public void completeItem(Long itemId, int userId) {
        SharedListItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> ApiException.notFound("Item não encontrado com o id: " + itemId));
        assertMember(item.getSharedList().getGroup().getId(), userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Usuário não encontrado com o id: " + userId));
        LocalDate today = LocalDate.now();
        if (!completionRepository.existsByItem_IdAndCompletedDate(itemId, today)) {
            SharedListItemCompletion completion = new SharedListItemCompletion();
            completion.setItem(item);
            completion.setUser(user);
            completion.setCompletedDate(today);
            completionRepository.save(completion);
        }
    }

    public void uncompleteItem(Long itemId, int userId) {
        SharedListItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> ApiException.notFound("Item não encontrado com o id: " + itemId));
        assertMember(item.getSharedList().getGroup().getId(), userId);
        completionRepository.findByItem_IdAndCompletedDate(itemId, LocalDate.now())
                .ifPresent(completionRepository::delete);
    }

    public List<SharedListHistoryResponse> getHistory(Long listId, int userId) {
        SharedList list = getListOrThrow(listId);
        assertMember(list.getGroup().getId(), userId);
        return completionRepository.findHistoryByListId(listId);
    }

    private SharedList getListOrThrow(Long listId) {
        return sharedListRepository.findById(listId)
                .orElseThrow(() -> ApiException.notFound("Lista não encontrada com o id: " + listId));
    }

    private void assertMember(Long groupId, int userId) {
        if (!groupMemberRepository.existsByGroup_IdAndUser_Id(groupId, userId)) {
            throw ApiException.forbidden("Usuário não é membro do grupo com o id: " + groupId);
        }
    }
}
