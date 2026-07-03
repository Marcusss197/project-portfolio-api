package com.portfolio.core.repository;

import com.portfolio.core.model.ProjectMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    // conta projetos ativos do membro (fora ENCERRADO/CANCELADO), usado no limite de 3
    @Query("""
            select count(pm) from ProjectMember pm
            where pm.member.id = :memberId
            and pm.project.status not in ('ENCERRADO', 'CANCELADO')
            """)
    long countActiveAllocationsByMember(@Param("memberId") Long memberId);

    List<ProjectMember> findByProjectId(Long projectId);

    @Query("select distinct pm.member.id from ProjectMember pm")
    List<Long> findDistinctMemberIds();

}
