package com.ravcube.jcube.data.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("SPECIALIZED")
public class SpecializedTestItem extends TestItem {

    private Long byId;

    protected SpecializedTestItem() {
    }

    public SpecializedTestItem(Long id) {
        super(id);
    }

    public Long getById() {
        return byId;
    }

    public void setById(Long byId) {
        this.byId = byId;
    }
}
