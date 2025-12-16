package com.aspman.rentalclub.service;

import com.aspman.rentalclub.model.Member;
import com.aspman.rentalclub.model.MembershipLevel;
import com.aspman.rentalclub.model.Rental;
import com.aspman.rentalclub.model.RentalStatus;
import com.aspman.rentalclub.repository.MemberRegistry;
import com.aspman.rentalclub.util.JsonFileHandler;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class MembershipService {

    private MemberRegistry memberRegistry;
    private JsonFileHandler jsonFileHandler;

    public MembershipService(JsonFileHandler jsonFileHandler) {
        this.memberRegistry = MemberRegistry.getInstance();
        this.jsonFileHandler = jsonFileHandler;
    }

    public Member createMember(String name, MembershipLevel level) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }

        Member member = new Member(name.trim(), level);
        memberRegistry.addMember(member);

        jsonFileHandler.saveMembers();

        return member;
    }

    public void updateMemberName(String memberId, String newName) {
        if (newName == null || newName.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty!");
        }

        Optional<Member> optionalMember = memberRegistry.getMemberById(memberId);
        if (optionalMember.isEmpty()) {
            throw new IllegalArgumentException("Member with ID:" + memberId + " does not exist!");
        }

        Member member = optionalMember.get();
        member.setName(newName.trim());

        jsonFileHandler.saveMembers();
    }

    public void updateMembershipLevel(String memberId, MembershipLevel newLevel) {
        Optional<Member> optionalMember = memberRegistry.getMemberById(memberId);
        if (optionalMember.isEmpty()) {
            throw new IllegalArgumentException("Member with ID " + memberId + " does not exist!");
        }

        Member member = optionalMember.get();
        member.setMembershipLevel(newLevel);

        jsonFileHandler.saveMembers();
    }

    public void deleteMember(String memberId) {
        Optional<Member> optionalMember = memberRegistry.getMemberById(memberId);
        if (optionalMember.isEmpty()) {
            throw new IllegalArgumentException("Member with ID " + memberId + " does not exist!");
        }

        Member member = optionalMember.get();
        List<Rental> activeRentals = getActiveMemberRentals(memberId);

        if(!activeRentals.isEmpty()) {
            throw new IllegalStateException("Cannot remove member with active rental! Return rented item first.");
        }

        memberRegistry.removeMember(memberId);

        jsonFileHandler.saveMembers();
    }

    public Optional<Member> getMemberById(String memberId) {
        return memberRegistry.getMemberById(memberId);
    }

    public List<Member> getAllMembers() {
        return memberRegistry.getAllMembers();
    }

    public List<Member> searchMembers(String keyword) {
        return memberRegistry.searchMembers(keyword);
    }

    public List<Rental> getMemberRentalHistory (String memberId) {
        Optional<Member> optionalMember = memberRegistry.getMemberById(memberId);

        if(optionalMember.isEmpty()) {
            throw new IllegalArgumentException("Member with ID: " + memberId + "does not exist!");
        }

        Member member = optionalMember.get();
        return member.getRentalHistory();
    }

    public List<Rental> getActiveMemberRentals(String memberId) {
        Optional<Member> optionalMember = memberRegistry.getMemberById(memberId);

        if(optionalMember.isEmpty()) {
            return List.of();
        }

        Member member = optionalMember.get();
        return member.getRentalHistory().stream()
                .filter(rental -> rental.getStatus() == RentalStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    public double calculateMemberDebt(String memberId) {
        List<Rental> activeRentals =getActiveMemberRentals(memberId);

        return activeRentals.stream()
                .mapToDouble(Rental::getTotalCost)
                .sum();
    }

    public int getMemberCount() {
        return memberRegistry.getMemberCount();
    }
}
