/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.unicauca.apliweb.persistence.jpa;

import edu.unicauca.apliweb.Solicitudes;
import java.io.Serializable;
import jakarta.persistence.Query;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import edu.unicauca.apliweb.Usuarios;
import edu.unicauca.apliweb.Vacantes;
import edu.unicauca.apliweb.persistence.jpa.exceptions.NonexistentEntityException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;

/**
 *
 * @author Yamile
 */
public class SolicitudesJpaController implements Serializable {

    public SolicitudesJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Solicitudes solicitudes) {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Usuarios idUsuario = solicitudes.getIdUsuario();
            if (idUsuario != null) {
                idUsuario = em.getReference(idUsuario.getClass(), idUsuario.getId());
                solicitudes.setIdUsuario(idUsuario);
            }
            Vacantes idVacante = solicitudes.getIdVacante();
            if (idVacante != null) {
                idVacante = em.getReference(idVacante.getClass(), idVacante.getId());
                solicitudes.setIdVacante(idVacante);
            }
            em.persist(solicitudes);
            if (idUsuario != null) {
                idUsuario.getSolicitudesList().add(solicitudes);
                idUsuario = em.merge(idUsuario);
            }
            if (idVacante != null) {
                idVacante.getSolicitudesList().add(solicitudes);
                idVacante = em.merge(idVacante);
            }
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void edit(Solicitudes solicitudes) throws NonexistentEntityException, Exception {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Solicitudes persistentSolicitudes = em.find(Solicitudes.class, solicitudes.getId());
            Usuarios idUsuarioOld = persistentSolicitudes.getIdUsuario();
            Usuarios idUsuarioNew = solicitudes.getIdUsuario();
            Vacantes idVacanteOld = persistentSolicitudes.getIdVacante();
            Vacantes idVacanteNew = solicitudes.getIdVacante();
            if (idUsuarioNew != null) {
                idUsuarioNew = em.getReference(idUsuarioNew.getClass(), idUsuarioNew.getId());
                solicitudes.setIdUsuario(idUsuarioNew);
            }
            if (idVacanteNew != null) {
                idVacanteNew = em.getReference(idVacanteNew.getClass(), idVacanteNew.getId());
                solicitudes.setIdVacante(idVacanteNew);
            }
            solicitudes = em.merge(solicitudes);
            if (idUsuarioOld != null && !idUsuarioOld.equals(idUsuarioNew)) {
                idUsuarioOld.getSolicitudesList().remove(solicitudes);
                idUsuarioOld = em.merge(idUsuarioOld);
            }
            if (idUsuarioNew != null && !idUsuarioNew.equals(idUsuarioOld)) {
                idUsuarioNew.getSolicitudesList().add(solicitudes);
                idUsuarioNew = em.merge(idUsuarioNew);
            }
            if (idVacanteOld != null && !idVacanteOld.equals(idVacanteNew)) {
                idVacanteOld.getSolicitudesList().remove(solicitudes);
                idVacanteOld = em.merge(idVacanteOld);
            }
            if (idVacanteNew != null && !idVacanteNew.equals(idVacanteOld)) {
                idVacanteNew.getSolicitudesList().add(solicitudes);
                idVacanteNew = em.merge(idVacanteNew);
            }
            em.getTransaction().commit();
        } catch (Exception ex) {
            String msg = ex.getLocalizedMessage();
            if (msg == null || msg.length() == 0) {
                Integer id = solicitudes.getId();
                if (findSolicitudes(id) == null) {
                    throw new NonexistentEntityException("The solicitudes with id " + id + " no longer exists.");
                }
            }
            throw ex;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void destroy(Integer id) throws NonexistentEntityException {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Solicitudes solicitudes;
            try {
                solicitudes = em.getReference(Solicitudes.class, id);
                solicitudes.getId();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The solicitudes with id " + id + " no longer exists.", enfe);
            }
            Usuarios idUsuario = solicitudes.getIdUsuario();
            if (idUsuario != null) {
                idUsuario.getSolicitudesList().remove(solicitudes);
                idUsuario = em.merge(idUsuario);
            }
            Vacantes idVacante = solicitudes.getIdVacante();
            if (idVacante != null) {
                idVacante.getSolicitudesList().remove(solicitudes);
                idVacante = em.merge(idVacante);
            }
            em.remove(solicitudes);
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public List<Solicitudes> findSolicitudesEntities() {
        return findSolicitudesEntities(true, -1, -1);
    }

    public List<Solicitudes> findSolicitudesEntities(int maxResults, int firstResult) {
        return findSolicitudesEntities(false, maxResults, firstResult);
    }

    private List<Solicitudes> findSolicitudesEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Solicitudes.class));
            Query q = em.createQuery(cq);
            if (!all) {
                q.setMaxResults(maxResults);
                q.setFirstResult(firstResult);
            }
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public Solicitudes findSolicitudes(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Solicitudes.class, id);
        } finally {
            em.close();
        }
    }

    public int getSolicitudesCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Solicitudes> rt = cq.from(Solicitudes.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
