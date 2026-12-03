package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.model.ChargeUtilisateur;
import fr.codingfactory.kanban.model.TacheEnRetard;
import fr.codingfactory.kanban.repository.StatistiquesRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Statistiques calculées par la base (US-9).
 * À la différence de {@link Statistiques}, aucune tâche n'est chargée en mémoire :
 * la base fait le calcul et ne renvoie que le résultat.
 */
@Service
public class StatistiquesService {

    private final StatistiquesRepository statistiques;

    public StatistiquesService(StatistiquesRepository statistiques) {
        this.statistiques = statistiques;
    }

    /** Nombre de tâches non terminées par personne, de la plus chargée à la moins chargée. */
    public List<ChargeUtilisateur> chargeParPersonne() {
        return statistiques.chargeParPersonne();
    }

    /** Tâches en retard, de la plus ancienne à la plus récente. */
    public List<TacheEnRetard> tachesEnRetard() {
        return statistiques.tachesEnRetard();
    }
}