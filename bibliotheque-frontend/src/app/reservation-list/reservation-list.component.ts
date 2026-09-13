import { Component, Input, Output, EventEmitter } from '@angular/core';
import { Reservation } from '../_model/reservation';

@Component({
  selector: 'app-reservation-list',
  templateUrl: './reservation-list.component.html',
  styleUrls: ['./reservation-list.component.css']
})
export class ReservationListComponent {

  @Input() reservations: Reservation[] = [];
  @Input() filteredReservations: Reservation[] = [];
  @Input() loading: boolean = false;
  @Input() error: string = '';
  @Input() statutFilter: string = '';
  @Input() statuts: string[] = [];

  @Output() filterChange = new EventEmitter<string>();
  @Output() annuler = new EventEmitter<Reservation>();
  @Output() retry = new EventEmitter<void>();

  onFilterChange(value: string): void {
    this.filterChange.emit(value);
  }

  onAnnuler(reservation: Reservation): void {
    this.annuler.emit(reservation);
  }

  onRetry(): void {
    this.retry.emit();
  }

  canAnnuler(statut: string): boolean {
    return statut === 'EN_ATTENTE' || statut === 'DISPONIBLE';
  }

  getStatutBadgeClass(statut: string): string {
    switch (statut) {
      case 'EN_ATTENTE': return 'badge bg-warning text-dark';
      case 'DISPONIBLE': return 'badge bg-success';
      case 'ANNULEE': return 'badge bg-secondary';
      case 'EXPIREE': return 'badge bg-danger';
      case 'HONOREE': return 'badge bg-info';
      default: return 'badge bg-dark';
    }
  }

  getStatutLabel(statut: string): string {
    switch (statut) {
      case 'EN_ATTENTE': return 'En attente';
      case 'DISPONIBLE': return 'Disponible';
      case 'ANNULEE': return 'Annulée';
      case 'EXPIREE': return 'Expirée';
      case 'HONOREE': return 'Honorée';
      default: return statut;
    }
  }

  formatDate(date: Date): string {
    if (!date) return '-';
    return new Date(date).toLocaleDateString('fr-FR', {
      day: '2-digit', month: '2-digit', year: 'numeric',
      hour: '2-digit', minute: '2-digit'
    });
  }
}
