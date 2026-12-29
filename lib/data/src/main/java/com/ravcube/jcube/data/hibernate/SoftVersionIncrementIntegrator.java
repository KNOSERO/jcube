package com.ravcube.jcube.data.hibernate;

import com.ravcube.jcube.data.entity.SoftVersionedEntity;
import com.ravcube.jcube.data.entity.SoftDeleteEntity;
import jakarta.persistence.LockModeType;
import jakarta.persistence.OptimisticLockException;
import org.hibernate.FlushMode;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.spi.BootstrapContext;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.event.service.spi.EventListenerRegistry;
import org.hibernate.event.spi.DeleteContext;
import org.hibernate.event.spi.DeleteEvent;
import org.hibernate.event.spi.DeleteEventListener;
import org.hibernate.event.spi.EventType;
import org.hibernate.integrator.spi.Integrator;
import org.hibernate.resource.beans.spi.ManagedBeanRegistry;
import org.hibernate.service.spi.SessionFactoryServiceRegistry;

import java.time.Instant;

public final class SoftVersionIncrementIntegrator implements Integrator {

    @Override
    public void integrate(Metadata metadata, BootstrapContext context, SessionFactoryImplementor factory) {
        factory.getServiceRegistry().getService(EventListenerRegistry.class)
                .prependListeners(EventType.DELETE, new VersionBeforeDelete());
    }

    @Override
    public void disintegrate(SessionFactoryImplementor factory, SessionFactoryServiceRegistry registry) {
    }

    private static class VersionBeforeDelete implements DeleteEventListener {

        @Override
        public void onDelete(DeleteEvent event) {
            prepareDeletion(event);
        }

        @Override
        public void onDelete(DeleteEvent event, DeleteContext context) {
            prepareDeletion(event);
        }

        private void prepareDeletion(DeleteEvent event) {
            Object entity = event.getObject();
            var session = event.getSession();
            if (!(entity instanceof SoftDeleteEntity) || !session.contains(entity)) {
                return;
            }
            if (entity instanceof SoftVersionedEntity) {
                session.lock(entity, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
            }
            var auditor = session.getFactory().getServiceRegistry().getService(ManagedBeanRegistry.class)
                    .getBean(DeletionAuditor.class).getBeanInstance();
            String hql = "update " + session.getEntityName(entity)
                    + " e set e.deletedAt = :at, e.deletedBy = :by where id(e) = :id";
            int updated = session.createMutationQuery(hql)
                    .setHibernateFlushMode(FlushMode.MANUAL)
                    .setParameter("at", Instant.now())
                    .setParameter("by", auditor.currentAuditor(), String.class)
                    .setParameter("id", session.getIdentifier(entity))
                    .executeUpdate();
            if (updated != 1) {
                throw new OptimisticLockException("Soft-deleted entity was not found");
            }
        }
    }
}
