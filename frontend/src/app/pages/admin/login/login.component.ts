import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink, ActivatedRoute } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { AuthService } from '../../../core/auth.service';

/** Acceso al portal administrativo. */
@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.component.html'
})
export class LoginComponent {

  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly ruta = inject(ActivatedRoute);
  private readonly auth = inject(AuthService);

  readonly entrando = signal(false);
  readonly error = signal<string | null>(null);
  readonly sesionExpirada = this.ruta.snapshot.queryParamMap.has('expirada');

  readonly form = this.fb.nonNullable.group({
    usuario: ['', Validators.required],
    password: ['', Validators.required]
  });

  entrar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { usuario, password } = this.form.getRawValue();
    this.entrando.set(true);
    this.error.set(null);

    this.auth.login(usuario, password).subscribe({
      next: () => this.router.navigate(['/admin/denuncias']),
      error: error => {
        this.error.set(error?.error?.mensaje ?? 'No fue posible iniciar sesión.');
        this.entrando.set(false);
      }
    });
  }
}
