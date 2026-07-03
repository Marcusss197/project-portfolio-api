package com.portfolio.core.dto;

import com.portfolio.core.model.Member;

public record MemberResponseDTO(
        Long id,
        String name,
        String assignment
) {
    public static MemberResponseDTO from(Member member) {
        return new MemberResponseDTO(member.getId(), member.getName(), member.getAssignment());
    }
}
