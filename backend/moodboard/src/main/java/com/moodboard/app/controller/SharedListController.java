package com.moodboard.app.controller;

import com.moodboard.app.dto.SharedListHistoryResponse;
import com.moodboard.app.dto.SharedListItemRequest;
import com.moodboard.app.dto.SharedListItemResponse;
import com.moodboard.app.dto.SharedListRequest;
import com.moodboard.app.dto.SharedListResponse;
import com.moodboard.app.dto.UpdateSharedListItemRequest;
import com.moodboard.app.dto.UpdateSharedListRequest;
import com.moodboard.app.service.SharedListService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shared-lists")
public class SharedListController {

    @Autowired
    private SharedListService sharedListService;

    @GetMapping("/group/{groupId}")
    public ResponseEntity<List<SharedListResponse>> getLists(@PathVariable Long groupId,
                                                             @RequestAttribute("userId") Integer authUserId) {
        return ResponseEntity.ok(sharedListService.getLists(groupId, authUserId));
    }

    @PostMapping
    public ResponseEntity<SharedListResponse> createList(@Valid @RequestBody SharedListRequest request,
                                                         @RequestAttribute("userId") Integer authUserId) {
        request.setUserId(authUserId);
        return new ResponseEntity<>(sharedListService.createList(request), HttpStatus.CREATED);
    }

    @GetMapping("/{listId}/items")
    public ResponseEntity<List<SharedListItemResponse>> getItems(@PathVariable Long listId,
                                                                 @RequestAttribute("userId") Integer authUserId) {
        return ResponseEntity.ok(sharedListService.getItemsWithStatus(listId, authUserId));
    }

    @PostMapping("/items")
    public ResponseEntity<SharedListItemResponse> createItem(@Valid @RequestBody SharedListItemRequest request,
                                                             @RequestAttribute("userId") Integer authUserId) {
        request.setUserId(authUserId);
        return new ResponseEntity<>(sharedListService.createItem(request), HttpStatus.CREATED);
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long itemId,
                                           @RequestAttribute("userId") Integer authUserId) {
        sharedListService.deleteItem(itemId, authUserId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/items/{itemId}/complete")
    public ResponseEntity<Void> completeItem(@PathVariable Long itemId,
                                             @RequestAttribute("userId") Integer authUserId) {
        sharedListService.completeItem(itemId, authUserId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/items/{itemId}/complete/today")
    public ResponseEntity<Void> uncompleteItem(@PathVariable Long itemId,
                                               @RequestAttribute("userId") Integer authUserId) {
        sharedListService.uncompleteItem(itemId, authUserId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{listId}/history")
    public ResponseEntity<List<SharedListHistoryResponse>> getHistory(@PathVariable Long listId,
                                                                      @RequestAttribute("userId") Integer authUserId) {
        return ResponseEntity.ok(sharedListService.getHistory(listId, authUserId));
    }

    @GetMapping("/{listId}")
    public ResponseEntity<SharedListResponse> getList(@PathVariable Long listId,
                                                      @RequestAttribute("userId") Integer authUserId) {
        return ResponseEntity.ok(sharedListService.getList(listId, authUserId));
    }

    @PutMapping("/{listId}")
    public ResponseEntity<SharedListResponse> updateList(@PathVariable Long listId,
                                                         @Valid @RequestBody UpdateSharedListRequest request,
                                                         @RequestAttribute("userId") Integer authUserId) {
        request.setUserId(authUserId);
        return ResponseEntity.ok(sharedListService.updateList(listId, request));
    }

    @DeleteMapping("/{listId}")
    public ResponseEntity<Void> deleteList(@PathVariable Long listId,
                                           @RequestAttribute("userId") Integer authUserId) {
        sharedListService.deleteList(listId, authUserId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<SharedListItemResponse> updateItem(@PathVariable Long itemId,
                                                             @Valid @RequestBody UpdateSharedListItemRequest request,
                                                             @RequestAttribute("userId") Integer authUserId) {
        request.setUserId(authUserId);
        return ResponseEntity.ok(sharedListService.updateItem(itemId, request));
    }
}
