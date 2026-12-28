package com.ravcube.jcube.data.hibernate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.AuditorAware;

public class DeletionAuditor {

    private AuditorAware<String> auditor;

    @Autowired(required = false)
    void setAuditor(AuditorAware<String> auditor) {
        this.auditor = auditor;
    }

    public String currentAuditor() {
        return auditor == null ? null : auditor.getCurrentAuditor().orElse(null);
    }
}
