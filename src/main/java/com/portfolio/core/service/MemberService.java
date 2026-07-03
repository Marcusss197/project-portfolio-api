package com.portfolio.core.service;

import com.portfolio.core.dto.MemberRequestDTO;
import com.portfolio.core.dto.MemberResponseDTO;
import com.portfolio.core.exception.ResourceNotFoundException;
import com.portfolio.core.model.Member;
import com.portfolio.core.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberResponseDTO create(MemberRequestDTO dto) {
        Member member = Member.builder()
                .name(dto.name())
                .assignment(dto.assignment())
                .build();

        return MemberResponseDTO.from(memberRepository.save(member));
    }

    public List<MemberResponseDTO> findAll() {
        return memberRepository.findAll().stream()
                .map(MemberResponseDTO::from)
                .toList();
    }

    public MemberResponseDTO findById(Long id) {
        return MemberResponseDTO.from(getMemberOrThrow(id));
    }

    public Member getMemberOrThrow(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("membro nao encontrado com id " + id));
    }

}
