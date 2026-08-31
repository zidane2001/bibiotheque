import { Component, Input, Output, EventEmitter } from '@angular/core';
import { Books } from '../_model/books';
import { Users } from '../_model/users';

@Component({
  selector: 'app-reservation-form',
  templateUrl: './reservation-form.component.html',
  styleUrls: ['./reservation-form.component.css']
})
export class ReservationFormComponent {

  @Input() books: Books[] = [];
  @Input() users: Users[] = [];
  @Input() submitting: boolean = false;
  @Input() formError: string = '';
  @Input() formSuccess: string = '';

  @Output() submitForm = new EventEmitter<{ livreId: number; adherentId: number }>();

  selectedBookId: number | null = null;
  selectedAdherentId: number | null = null;

  isFormValid(): boolean {
    return this.selectedBookId !== null && this.selectedAdherentId !== null;
  }

  onSubmit(): void {
    if (!this.isFormValid()) return;
    this.submitForm.emit({
      livreId: this.selectedBookId!,
      adherentId: this.selectedAdherentId!
    });
    this.selectedBookId = null;
    this.selectedAdherentId = null;
  }
}
