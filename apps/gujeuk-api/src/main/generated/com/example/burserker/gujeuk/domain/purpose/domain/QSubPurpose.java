package com.example.burserker.gujeuk.domain.purpose.domain;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QSubPurpose is a Querydsl query type for SubPurpose
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QSubPurpose extends EntityPathBase<SubPurpose> {

    private static final long serialVersionUID = -1467497867L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QSubPurpose subPurpose = new QSubPurpose("subPurpose");

    public final com.example.burserker.gujeuk.global.entity.QBaseIdEntity _super = new com.example.burserker.gujeuk.global.entity.QBaseIdEntity(this);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final QPurpose purpose;

    public final BooleanPath reservationStatus = createBoolean("reservationStatus");

    public final NumberPath<Integer> subPurposeIndex = createNumber("subPurposeIndex", Integer.class);

    public final StringPath subPurposeName = createString("subPurposeName");

    public QSubPurpose(String variable) {
        this(SubPurpose.class, forVariable(variable), INITS);
    }

    public QSubPurpose(Path<? extends SubPurpose> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QSubPurpose(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QSubPurpose(PathMetadata metadata, PathInits inits) {
        this(SubPurpose.class, metadata, inits);
    }

    public QSubPurpose(Class<? extends SubPurpose> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.purpose = inits.isInitialized("purpose") ? new QPurpose(forProperty("purpose"), inits.get("purpose")) : null;
    }

}

