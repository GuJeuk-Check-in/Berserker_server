package com.example.burserker.gujeuk.domain.purpose.domain;

import com.example.burserker.gujeuk.domain.organ.domain.Organ;
import com.example.burserker.gujeuk.global.entity.BaseIdEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Purpose extends BaseIdEntity {

    @Column(name = "purpose", nullable = false, length = 30)
    private String purposeName;

    @Column(nullable = false)
    private int purposeIndex;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organ_id", nullable = false)
    private Organ organ;

    @Column(name = "sub_include",nullable = false)
    private boolean subInclude;

    @Column(name = "sub_fixed", nullable = false)
    private boolean subFixed;

    @Column(length = 100)
    private String description;

    public void updatePurpose(String purposeName) {
        this.purposeName = purposeName;
    }

    public void updatePurposeIndex(int purposeIndex) {
        this.purposeIndex = purposeIndex;
    }

    public void changeSubInclude(boolean subInclude) {
        this.subInclude = subInclude;
    }

    public void updateDescription(String description) {
        this.description = description == null || description.isBlank() ? null : description.strip();
    }
}
