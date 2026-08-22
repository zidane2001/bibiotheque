package com.ibizabroker.bibliotheque.service;

import com.ibizabroker.bibliotheque.dao.BooksRepository;
import com.ibizabroker.bibliotheque.dao.ReservationRepository;
import com.ibizabroker.bibliotheque.dao.UsersRepository;
import com.ibizabroker.bibliotheque.dto.ReservationRequest;
import com.ibizabroker.bibliotheque.dto.ReservationResponse;
import com.ibizabroker.bibliotheque.entity.Books;
import com.ibizabroker.bibliotheque.entity.Reservation;
import com.ibizabroker.bibliotheque.entity.StatutReservation;
import com.ibizabroker.bibliotheque.entity.Users;
import com.ibizabroker.bibliotheque.exceptions.ConflictException;
import com.ibizabroker.bibliotheque.exceptions.NotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private BooksRepository booksRepository;

    @Autowired
    private UsersRepository usersRepository;

    /**
     * Créer une réservation.
     * RG-01 : on ne peut réserver qu'un livre indisponible (noOfCopies == 0).
     * RG-02 : une seule réservation active par livre/adhérent.
     * RG-03 : max 3 réservations actives par adhérent.
     * RG-04 : dateExpiration = dateReservation + 7 jours.
     */
    public ReservationResponse creer(ReservationRequest request) {
        // --- Validation des champs obligatoires ---
        if (request.getLivreId() == null) {
            throw new IllegalArgumentException("Le champ 'livreId' est obligatoire.");
        }
        if (request.getAdherentId() == null) {
            throw new IllegalArgumentException("Le champ 'adherentId' est obligatoire.");
        }

        // --- Vérification existence ---
        Books livre = booksRepository.findById(request.getLivreId())
                .orElseThrow(() -> new NotFoundException("Livre avec id " + request.getLivreId() + " introuvable."));
        Users adherent = usersRepository.findById(request.getAdherentId())
                .orElseThrow(() -> new NotFoundException("Adhérent avec id " + request.getAdherentId() + " introuvable."));

        // --- RG-01 : on ne peut réserver qu'un livre indisponible ---
        if (livre.getNoOfCopies() > 0) {
            throw new ConflictException("RG-01 : Ce livre est disponible ("
                    + livre.getNoOfCopies() + " exemplaire(s)). Réserver un livre disponible est refusé.");
        }

        // --- RG-02 : une seule réservation active par livre/adhérent ---
        List<StatutReservation> statutsActifs = Arrays.asList(
                StatutReservation.EN_ATTENTE, StatutReservation.DISPONIBLE);
        List<Reservation> existantes = reservationRepository
                .findByLivre_BookIdAndAdherent_UserIdAndStatutIn(
                        request.getLivreId(), request.getAdherentId(), statutsActifs);
        if (!existantes.isEmpty()) {
            throw new ConflictException("RG-02 : Vous avez déjà une réservation active pour ce livre.");
        }

        // --- RG-03 : max 3 réservations actives ---
        long nbActives = reservationRepository.countByAdherent_UserIdAndStatutIn(
                request.getAdherentId(), statutsActifs);
        if (nbActives >= 3) {
            throw new ConflictException("RG-03 : Nombre maximal de 3 réservations actives atteint.");
        }

        // --- Création ---
        Reservation reservation = new Reservation();
        reservation.setLivre(livre);
        reservation.setAdherent(adherent);
        reservation.setDateReservation(new Date());

        // RG-04 : dateExpiration = dateReservation + 7 jours
        Calendar cal = Calendar.getInstance();
        cal.setTime(reservation.getDateReservation());
        cal.add(Calendar.DATE, 7);
        reservation.setDateExpiration(cal.getTime());

        reservation.setStatut(StatutReservation.EN_ATTENTE);

        reservation = reservationRepository.save(reservation);
        return toResponse(reservation);
    }

    /**
     * Lister les réservations, filtrable par statut et/ou adhérent.
     */
    public List<ReservationResponse> lister(StatutReservation statut, Integer adherentId) {
        List<Reservation> reservations;

        if (statut != null && adherentId != null) {
            reservations = reservationRepository.findByAdherent_UserIdAndStatut(adherentId, statut);
        } else if (statut != null) {
            reservations = reservationRepository.findByStatut(statut);
        } else if (adherentId != null) {
            reservations = reservationRepository.findByAdherent_UserId(adherentId);
        } else {
            reservations = reservationRepository.findAll();
        }

        return reservations.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Consulter une réservation par id.
     */
    public ReservationResponse consulter(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Réservation avec id " + id + " introuvable."));
        return toResponse(reservation);
    }

    /**
     * Annuler une réservation.
     * RG-05 : annulation uniquement si EN_ATTENTE ou DISPONIBLE.
     * RG-06 : une réservation ANNULEE/EXPIREE/HONOREE ne change plus d'état.
     */
    public ReservationResponse annuler(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Réservation avec id " + id + " introuvable."));

        // RG-06 : si déjà terminée, pas de changement possible
        if (reservation.getStatut() == StatutReservation.ANNULEE
                || reservation.getStatut() == StatutReservation.EXPIREE
                || reservation.getStatut() == StatutReservation.HONOREE) {
            throw new ConflictException("RG-06 : Une réservation " + reservation.getStatut()
                    + " ne peut plus changer d'état.");
        }

        // RG-05 : annulation possible uniquement si EN_ATTENTE ou DISPONIBLE
        if (reservation.getStatut() != StatutReservation.EN_ATTENTE
                && reservation.getStatut() != StatutReservation.DISPONIBLE) {
            throw new ConflictException("RG-05 : Annulation impossible pour le statut "
                    + reservation.getStatut() + ".");
        }

        reservation.setStatut(StatutReservation.ANNULEE);
        reservation = reservationRepository.save(reservation);
        return toResponse(reservation);
    }

    /**
     * Supprimer définitivement une réservation.
     */
    public void supprimer(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Réservation avec id " + id + " introuvable."));
        reservationRepository.delete(reservation);
    }

    /**
     * Convertit une entité Reservation en DTO de réponse.
     */
    private ReservationResponse toResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setLivreId(reservation.getLivre().getBookId());
        response.setLivreNom(reservation.getLivre().getBookName());
        response.setAdherentId(reservation.getAdherent().getUserId());
        response.setAdherentNom(reservation.getAdherent().getName());
        response.setDateReservation(reservation.getDateReservation());
        response.setDateExpiration(reservation.getDateExpiration());
        response.setStatut(reservation.getStatut());
        return response;
    }
}
