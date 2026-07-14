/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.unicauca.apliweb.persistence.jpa;

import java.io.Serializable;
import jakarta.persistence.Query;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import edu.unicauca.apliweb.Categorias;
import edu.unicauca.apliweb.Solicitudes;
import edu.unicauca.apliweb.Vacantes;
import edu.unicauca.apliweb.persistence.jpa.exceptions.IllegalOrphanException;
import edu.unicauca.apliweb.persistence.jpa.exceptions.NonexistentEntityException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Yamile
 */
public class VacantesJpaController implements Serializable {

    public VacantesJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Vacantes vacantes) {
        if (vacantes.getSolicitudesList() == null) {
            vacantes.setSolicitudesList(new ArrayList<Solicitudes>());
        }
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Categorias idCategoria = vacantes.getIdCategoria();
            if (idCategoria != null) {
                idCategoria = em.getReference(idCategoria.getClass(), idCategoria.getId());
                vacantes.setIdCategoria(idCategoria);
            }
            List<Solicitudes> attachedSolicitudesList = new ArrayList<Solicitudes>();
            for (Solicitudes solicitudesListSolicitudesToAttach : vacantes.getSolicitudesList()) {
                solicitudesListSolicitudesToAttach = em.getReference(solicitudesListSolicitudesToAttach.getClass(), solicitudesListSolicitudesToAttach.getId());
                attachedSolicitudesList.add(solicitudesListSolicitudesToAttach);
            }
            vacantes.setSolicitudesList(attachedSolicitudesList);
            em.persist(vacantes);
            if (idCategoria != null) {
                idCategoria.getVacantesList().add(vacantes);
                idCategoria = em.merge(idCategoria);
            }
            for (Solicitudes solicitudesListSolicitudes : vacantes.getSolicitudesList()) {
                Vacantes oldIdVacanteOfSolicitudesListSolicitudes = solicitudesListSolicitudes.getIdVacante();
                solicitudesListSolicitudes.setIdVacante(vacantes);
                solicitudesListSolicitudes = em.merge(solicitudesListSolicitudes);
                if (oldIdVacanteOfSolicitudesListSolicitudes != null) {
                    oldIdVacanteOfSolicitudesListSolicitudes.getSolicitudesList().remove(solicitudesListSolicitudes);
                    oldIdVacanteOfSolicitudesListSolicitudes = em.merge(oldIdVacanteOfSolicitudesListSolicitudes);
                }
            }
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void edit(Vacantes vacantes) throws IllegalOrphanException, NonexistentEntityException, Exception {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Vacantes persistentVacantes = em.find(Vacantes.class, vacantes.getId());
            Categorias idCategoriaOld = persistentVacantes.getIdCategoria();
            Categorias idCategoriaNew = vacantes.getIdCategoria();
            List<Solicitudes> solicitudesListOld = persistentVacantes.getSolicitudesList();
            List<Solicitudes> solicitudesListNew = vacantes.getSolicitudesList();
            List<String> illegalOrphanMessages = null;
            for (Solicitudes solicitudesListOldSolicitudes : solicitudesListOld) {
                if (!solicitudesListNew.contains(solicitudesListOldSolicitudes)) {
                    if (illegalOrphanMessages == null) {
                        illegalOrphanMessages = new ArrayList<String>();
                    }
                    illegalOrphanMessages.add("You must retain Solicitudes " + solicitudesListOldSolicitudes + " since its idVacante field is not nullable.");
                }
            }
            if (illegalOrphanMessages != null) {
                throw new IllegalOrphanException(illegalOrphanMessages);
            }
            if (idCategoriaNew != null) {
                idCategoriaNew = em.getReference(idCategoriaNew.getClass(), idCategoriaNew.getId());
                vacantes.setIdCategoria(idCategoriaNew);
            }
            List<Solicitudes> attachedSolicitudesListNew = new ArrayList<Solicitudes>();
            for (Solicitudes solicitudesListNewSolicitudesToAttach : solicitudesListNew) {
                solicitudesListNewSolicitudesToAttach = em.getReference(solicitudesListNewSolicitudesToAttach.getClass(), solicitudesListNewSolicitudesToAttach.getId());
                attachedSolicitudesListNew.add(solicitudesListNewSolicitudesToAttach);
            }
            solicitudesListNew = attachedSolicitudesListNew;
            vacantes.setSolicitudesList(solicitudesListNew);
            vacantes = em.merge(vacantes);
            if (idCategoriaOld != null && !idCategoriaOld.equals(idCategoriaNew)) {
                idCategoriaOld.getVacantesList().remove(vacantes);
                idCategoriaOld = em.merge(idCategoriaOld);
            }
            if (idCategoriaNew != null && !idCategoriaNew.equals(idCategoriaOld)) {
                idCategoriaNew.getVacantesList().add(vacantes);
                idCategoriaNew = em.merge(idCategoriaNew);
            }
            for (Solicitudes solicitudesListNewSolicitudes : solicitudesListNew) {
                if (!solicitudesListOld.contains(solicitudesListNewSolicitudes)) {
                    Vacantes oldIdVacanteOfSolicitudesListNewSolicitudes = solicitudesListNewSolicitudes.getIdVacante();
                    solicitudesListNewSolicitudes.setIdVacante(vacantes);
                    solicitudesListNewSolicitudes = em.merge(solicitudesListNewSolicitudes);
                    if (oldIdVacanteOfSolicitudesListNewSolicitudes != null && !oldIdVacanteOfSolicitudesListNewSolicitudes.equals(vacantes)) {
                        oldIdVacanteOfSolicitudesListNewSolicitudes.getSolicitudesList().remove(solicitudesListNewSolicitudes);
                        oldIdVacanteOfSolicitudesListNewSolicitudes = em.merge(oldIdVacanteOfSolicitudesListNewSolicitudes);
                    }
                }
            }
            em.getTransaction().commit();
        } catch (Exception ex) {
            String msg = ex.getLocalizedMessage();
            if (msg == null || msg.length() == 0) {
                Integer id = vacantes.getId();
                if (findVacantes(id) == null) {
                    throw new NonexistentEntityException("The vacantes with id " + id + " no longer exists.");
                }
            }
            throw ex;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void destroy(Integer id) throws IllegalOrphanException, NonexistentEntityException {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Vacantes vacantes;
            try {
                vacantes = em.getReference(Vacantes.class, id);
                vacantes.getId();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The vacantes with id " + id + " no longer exists.", enfe);
            }
            List<String> illegalOrphanMessages = null;
            List<Solicitudes> solicitudesListOrphanCheck = vacantes.getSolicitudesList();
            for (Solicitudes solicitudesListOrphanCheckSolicitudes : solicitudesListOrphanCheck) {
                if (illegalOrphanMessages == null) {
                    illegalOrphanMessages = new ArrayList<String>();
                }
                illegalOrphanMessages.add("This Vacantes (" + vacantes + ") cannot be destroyed since the Solicitudes " + solicitudesListOrphanCheckSolicitudes + " in its solicitudesList field has a non-nullable idVacante field.");
            }
            if (illegalOrphanMessages != null) {
                throw new IllegalOrphanException(illegalOrphanMessages);
            }
            Categorias idCategoria = vacantes.getIdCategoria();
            if (idCategoria != null) {
                idCategoria.getVacantesList().remove(vacantes);
                idCategoria = em.merge(idCategoria);
            }
            em.remove(vacantes);
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public List<Vacantes> findVacantesEntities() {
        return findVacantesEntities(true, -1, -1);
    }

    public List<Vacantes> findVacantesEntities(int maxResults, int firstResult) {
        return findVacantesEntities(false, maxResults, firstResult);
    }

    private List<Vacantes> findVacantesEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Vacantes.class));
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

    public Vacantes findVacantes(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Vacantes.class, id);
        } finally {
            em.close();
        }
    }

    public int getVacantesCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Vacantes> rt = cq.from(Vacantes.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
