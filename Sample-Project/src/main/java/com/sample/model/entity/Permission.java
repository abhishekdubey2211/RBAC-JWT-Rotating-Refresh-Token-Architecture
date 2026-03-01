package com.sample.model.entity;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "permissions")
@Getter 
@Setter
@ToString
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;
    
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(
            name = "module_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_permission_module")
    )
    @EqualsAndHashCode.Include
    private Module module;
    
    @Column(name = "can_create", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean canCreate;

    @Column(name = "can_read", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean canRead;

    @Column(name = "can_update", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean canUpdate;

    @Column(name = "can_delete", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean canDelete;
}
