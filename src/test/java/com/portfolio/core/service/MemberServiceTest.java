package com.portfolio.core.service;

import com.portfolio.core.dto.MemberRequestDTO;
import com.portfolio.core.exception.ResourceNotFoundException;
import com.portfolio.core.model.Member;
import com.portfolio.core.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberService memberService;

    @Test
    void deveCriarMembroComSucesso() {
        Member salvo = Member.builder().id(1L).name("fulano").assignment("funcionario").build();
        when(memberRepository.save(any(Member.class))).thenReturn(salvo);

        var response = memberService.create(new MemberRequestDTO("fulano", "funcionario"));

        assertEquals(1L, response.id());
        assertEquals("fulano", response.name());
        assertEquals("funcionario", response.assignment());
    }

    @Test
    void deveListarTodosOsMembros() {
        Member m1 = Member.builder().id(1L).name("fulano").assignment("funcionario").build();
        Member m2 = Member.builder().id(2L).name("susu").assignment("gerente").build();
        when(memberRepository.findAll()).thenReturn(List.of(m1, m2));

        var response = memberService.findAll();

        assertEquals(2, response.size());
    }

    @Test
    void deveBuscarMembroPorId() {
        Member m1 = Member.builder().id(1L).name("fulano").assignment("funcionario").build();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(m1));

        var response = memberService.findById(1L);

        assertEquals("fulano", response.name());
    }

    @Test
    void deveLancarExcecaoQuandoMembroNaoExiste() {
        when(memberRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> memberService.findById(99L));
    }

}
