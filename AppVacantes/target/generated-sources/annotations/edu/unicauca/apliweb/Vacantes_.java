package edu.unicauca.apliweb;

import edu.unicauca.apliweb.Categorias;
import edu.unicauca.apliweb.Solicitudes;
import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;
import java.util.Date;
import javax.annotation.processing.Generated;

@Generated(value="org.eclipse.persistence.internal.jpa.modelgen.CanonicalModelProcessor", date="2024-12-03T17:24:43", comments="EclipseLink-4.0.4.v20240719-r059428cdd2583c46f1f3e50d235854840a6fa9a7")
@StaticMetamodel(Vacantes.class)
@SuppressWarnings({"rawtypes", "deprecation"})
public class Vacantes_ { 

    public static volatile SingularAttribute<Vacantes, String> descripcion;
    public static volatile SingularAttribute<Vacantes, Date> fecha;
    public static volatile SingularAttribute<Vacantes, String> estatus;
    public static volatile SingularAttribute<Vacantes, Double> salario;
    public static volatile SingularAttribute<Vacantes, String> imagen;
    public static volatile SingularAttribute<Vacantes, String> detalles;
    public static volatile SingularAttribute<Vacantes, Integer> id;
    public static volatile SingularAttribute<Vacantes, Categorias> idCategoria;
    public static volatile ListAttribute<Vacantes, Solicitudes> solicitudesList;
    public static volatile SingularAttribute<Vacantes, String> nombre;
    public static volatile SingularAttribute<Vacantes, Integer> destacado;

}