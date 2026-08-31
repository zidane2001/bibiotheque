import { Component, OnInit } from '@angular/core';
import { ReservationService } from '../_service/reservation.service';
import { BooksService } from '../_service/books.service';
import { UsersService } from '../_service/users.service';
import { Reservation } from '../_model/reservation';
import { Books } from '../_model/books';
import { Users } from '../_model/users';

@Component({
  selector: 'app-reservations',
  templateUrl: './reservations.component.html',
  styleUrls: ['./reservations.component.css']
})
export class ReservationsComponent implements OnInit {

  // --- État de la liste ---
  reservations: Reservation[] = [];
  filteredReservations: Reservation[] = [];
  statutFilter: string = '';
  loading: boolean = false;
  error: string = '';

  // --- Données pour les listes déroulantes ---
  books: Books[] = [];
  users: Users[] = [];

  // --- Formulaire ---
  formError: string = '';
  formSuccess: string = '';
  submitting: boolean = false;

  // --- Annulation ---
  annulationError: string = '';

  // --- Statuts ---
  statuts: string[] = ['EN_ATTENTE', 'DISPONIBLE', 'ANNULEE', 'EXPIREE', 'HONOREE'];

  constructor(
    private reservationService: ReservationService,
    private booksService: BooksService,
    private usersService: UsersService
  ) { }

  ngOnInit(): void {
    this.loadReservations();
    this.loadBooks();
    this.loadUsers();
  }

  // ==================== CHARGEMENT ====================

  loadReservations(): void {
    this.loading = true;
    this.error = '';
    this.reservationService.getReservations().subscribe({
      next: (data) => {
        this.reservations = data;
        this.applyFilter();
        this.loading = false;
      },
      error: (err) => {
        this.loading = false;
        if (err.status === 0) {
          this.error = 'Le serveur est injoignable. Vérifiez que le backend est démarré.';
        } else {
          this.error = 'Erreur lors du chargement des réservations.';
        }
      }
    });
  }

  loadBooks(): void {
    this.booksService.getBooksList().subscribe({
      next: (data) => this.books = data,
      error: () => {}
    });
  }

  loadUsers(): void {
    this.usersService.getUsersList().subscribe({
      next: (data) => this.users = data.filter(u => {
        return u.role && u.role.some((r: any) => r.roleName === 'User');
      }),
      error: () => {}
    });
  }

  // ==================== FILTRE ====================

  applyFilter(): void {
    if (!this.statutFilter) {
      this.filteredReservations = [...this.reservations];
    } else {
      this.filteredReservations = this.reservations.filter(r => r.statut === this.statutFilter);
    }
  }

  onFilterChange(statut: string): void {
    this.statutFilter = statut;
    this.applyFilter();
  }

  // ==================== CRÉATION ====================

  onSubmitForm(data: { livreId: number; adherentId: number }): void {
    this.submitting = true;
    this.formError = '';
    this.formSuccess = '';

    this.reservationService.createReservation(data).subscribe({
      next: (res) => {
        this.formSuccess = 'Réservation créée avec succès (statut : ' + res.statut + ')';
        this.submitting = false;
        this.loadReservations();
      },
      error: (err) => {
        this.submitting = false;
        if (err.error && err.error.message) {
          this.formError = err.error.message;
        } else if (err.status === 400) {
          this.formError = 'Données invalides. Vérifiez les champs.';
        } else if (err.status === 404) {
          this.formError = 'Ressource introuvable.';
        } else if (err.status === 409) {
          this.formError = err.error?.message || 'Conflit : opération refusée.';
        } else if (err.status === 0) {
          this.formError = 'Le serveur est injoignable.';
        } else {
          this.formError = 'Erreur inattendue : ' + (err.message || 'Erreur serveur');
        }
      }
    });
  }

  // ==================== ANNULATION ====================

  onAnnuler(reservation: Reservation): void {
    const confirmation = confirm(
      'Voulez-vous vraiment annuler la réservation du livre "' + reservation.livreNom + '" ?'
    );
    if (!confirmation) return;

    this.reservationService.annulerReservation(reservation.id).subscribe({
      next: (updated) => {
        this.annulationError = '';
        const index = this.reservations.findIndex(r => r.id === updated.id);
        if (index !== -1) {
          this.reservations[index] = updated;
        }
        this.applyFilter();
      },
      error: (err) => {
        if (err.error && err.error.message) {
          this.annulationError = err.error.message;
        } else {
          this.annulationError = 'Erreur lors de l\'annulation.';
        }
      }
    });
  }
}
