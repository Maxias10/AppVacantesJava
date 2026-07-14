/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.unicauca.apliweb.persistence.jpa;

import edu.unicauca.apliweb.Categorias;
import java.io.Serializable;
import jakarta.persistence.Query;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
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
public class CategoriasJpaController implements Serializable {

    public CategoriasJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Categorias categorias) {
        if (categorias.getVacantesList() == null) {
            categorias.setVacantesList(new ArrayList<Vacantes>());
        }
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            List<Vacantes> attachedVacantesList = new ArrayList<Vacantes>();
            for (Vacantes vacantesListVacantesToAttach : categorias.getVacantesList()) {
                vacantesListVacantesToAttach = em.getReference(vacantesListVacantesToAttach.getClass(), vacantesListVacantesToAttach.getId());
                attachedVacantesList.add(vacantesListVacantesToAttach);
            }
            categorias.setVacantesList(attachedVacantesList);
            em.persist(categorias);
            for (Vacantes vacantesListVacantes : categorias.getVacantesList()) {
                Categorias oldIdCategoriaOfVacantesListVacantes = vacantesListVacantes.getIdCategoria();
                vacantesListVacantes.setIdCategoria(categorias);
                vacantesListVacantes = em.merge(vacantesListVacantes);
                if (oldIdCategoriaOfVacantesListVacantes != null) {
                    oldIdCategoriaOfVacantesListVacantes.getVacantesList().remove(vacantesListVacantes);
                    oldIdCategoriaOfVacantesListVacantes = em.merge(oldIdCategoriaOfVacantesListVacantes);
                }
            }
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void edit(Categorias categorias) throws IllegalOrphanException, NonexistentEntityException, Exception {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Categorias persistentCategorias = em.find(Categorias.class, categorias.getId());
            List<Vacantes> vacantesListOld = persistentCategorias.getVacantesList();
            List<Vacantes> vacantesListNew = categorias.getVacantesList();
            List<String> illegalOrphanMessages = null;
            for (Vacantes vacantesListOldVacantes : vacantesListOld) {
                if (!vacantesListNew.contains(vacantesListOldVacantes)) {
                    if (illegalOrphanMessages == null) {
                        illegalOrphanMessages = new ArrayList<String>();
                    }
                    illegalOrphanMessages.add("You must retain Vacantes " + vacantesListOldVacantes + " since its idCategoria field is not nullable.");
                }
            }
            if (illegalOrphanMessages != null) {
                throw new IllegalOrphanException(illegalOrphanMessages);
            }
            List<Vacantes> attachedVacantesListNew = new ArrayList<Vacantes>();
            for (Vacantes vacantesListNewVacantesToAttach : vacantesListNew) {
                vacantesListNewVacantesToAttach = em.getReference(vacantesListNewVacantesToAttach.getClass(), vacantesListNewVacantesToAttach.getId());
                attachedVacantesListNew.add(vacantesListNewVacantesToAttach);
            }
            vacantesListNew = attachedVacantesListNew;
            categorias.setVacantesList(vacantesListNew);
            categorias = em.merge(categorias);
            for (Vacantes vacantesListNewVacantes : vacantesListNew) {
                if (!vacantesListOld.contains(vacantesListNewVacantes)) {
                    Categorias oldIdCategoriaOfVacantesListNewVacantes = vacantesListNewVacantes.getIdCategoria();
                    vacantesListNewVacantes.setIdCategoria(categorias);
                    vacantesListNewVacantes = em.merge(vacantesListNewVacantes);
                    if (oldIdCategoriaOfVacantesListNewVacantes != null && !oldIdCategoriaOfVacantesListNewVacantes.equals(categorias)) {
                        oldIdCategoriaOfVacantesListNewVacantes.getVacantesList().remove(vacantesListNewVacantes);
                        oldIdCategoriaOfVacantesListNewVacantes = em.merge(oldIdCategoriaOfVacantesListNewVacantes);
                    }
                }
            }
            em.getTransaction().commit();
        } catch (Exception ex) {
            String msg = ex.getLocalizedMessage();
            if (msg == null || msg.length() == 0) {
                Integer id = categorias.getId();
                if (findCategorias(id) == null) {
                    throw new NonexistentEntityException("The categorias with id " + id + " no longer exists.");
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
            Categorias categorias;
            try {
                categorias = em.getReference(Categorias.class, id);
                categorias.getId();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The categorias with id " + id + " no longer exists.", enfe);
            }
            List<String> illegalOrphanMessages = null;
            List<Vacantes> vacantesListOrphanCheck = categorias.getVacantesList();
            for (Vacantes vacantesListOrphanCheckVacantes : vacantesListOrphanCheck) {
                if (illegalOrphanMessages == null) {
                    illegalOrphanMessages = new ArrayList<String>();
                }
                illegalOrphanMessages.add("This Categorias (" + categorias + ") cannot be destroyed since the Vacantes " + vacantesListOrphanCheckVacantes + " in its vacantesList field has a non-nullable idCategoria field.");
            }
            if (illegalOrphanMessages != null) {
                throw new IllegalOrphanException(illegalOrphanMessages);
            }
            em.remove(categorias);
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public List<Categorias> findCategoriasEntities() {
        return findCategoriasEntities(true, -1, -1);
    }

    public List<Categorias> findCategoriasEntities(int maxResults, int firstResult) {
        return findCategoriasEntities(false, maxResults, firstResult);
    }

    private List<Categorias> findCategoriasEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Categorias.class));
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

    public Categorias findCategorias(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Categorias.class, id);
        } finally {
            em.close();
        }
    }

    public int getCategoriasCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Categorias> rt = cq.from(Categorias.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
