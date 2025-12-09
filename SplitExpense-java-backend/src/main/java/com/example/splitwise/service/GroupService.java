package com.example.splitwise.service;

import com.example.splitwise.model.Group;
import com.example.splitwise.repository.GroupRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class GroupService {

    private final GroupRepository repo;

    public GroupService(GroupRepository repo) {
        this.repo = repo;
    }

    public Group createGroup(Group g) {
        return repo.save(g);
    }

    public Optional<Group> findById(Long id) {
        return repo.findById(id);
    }

    // OLD — only groups created by user
    public List<Group> findByCreatedBy(Long userId) {
        return repo.findByCreatedBy(userId);
    }

    // NEW — return groups where user is a MEMBER
    public List<Group> findByMember(Long userId) {
        return repo.findAll().stream()
                .filter(g -> g.getMembers().contains(userId))
                .toList();
    }

    public Group save(Group g) {
        return repo.save(g);
    }
    public Group get(Long id) {
        return repo.findById(id)
                   .orElseThrow(() -> new RuntimeException("Group not found"));
    }

}
