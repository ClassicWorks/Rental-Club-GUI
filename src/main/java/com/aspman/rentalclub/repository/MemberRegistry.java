package com.aspman.rentalclub.repository;

import com.aspman.rentalclub.model.Member;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class MemberRegistry {

    private static MemberRegistry instance;

    private List<Member> members;

    private MemberRegistry() {
        this.members = new ArrayList<>();
    }

    public static MemberRegistry getInstance() {
        if (instance == null) {
            instance = new MemberRegistry();
        }
        return instance;
    }

    public void addMember(Member member) {
        members.add(member);
    }

    public boolean removeMember(String id) {
        return members.removeIf(member -> member.getId().equals(id));
    }

    public Optional<Member> getMemberById(String id) {
        return members.stream()
                .filter(member -> member.getId().equals(id))
                .findFirst();
    }

    public List<Member> getAllMembers () {
        return new ArrayList<>(members);
    }

    public List<Member> searchMembers(String keyword) {
        String lowerKeyword = keyword.toLowerCase();

        return members.stream()
                .filter(member -> {
                    boolean matchName = member.getName().toLowerCase().contains(lowerKeyword);
                    boolean matchId = member.getId().toLowerCase().contains(lowerKeyword);

                    return matchName || matchId;
                })
                .collect(Collectors.toList());
    }

    public void setMembers(List<Member> members) {
        this.members = members;
    }

    public void clear() {
        members.clear();
    }

    public int getMemberCount() {
        return members.size();
    }
}
