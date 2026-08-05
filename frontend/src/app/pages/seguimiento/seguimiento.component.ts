import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { DenunciaService } from '../../core/denuncia.service';
import { Seguimiento } from '../../core/models';

/** CU2: consulta del estatus y la bitácora con folio + contraseña. */
@Component({
  selector: 'app-seguimiento',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './seguimiento.component.html'
})
export class SeguimientoComponent {

  private readonly fb = inject(FormBuilder);
  private readonly denuncias = inject(DenunciaService);

  readonly consultando = signal(false);
  readonly error = signal<string | null>(null);
  readonly denuncia = signal<Seguimiento | null>(null);

  readonly form = this.fb.nonNullable.group({
    folio: ['', [Validators.required, Validators.pattern(/^[0-9]{5}$/)]],
    password: ['', Validators.required]
  });

  consultar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { folio, password } = this.form.getRawValue();
    this.consultando.set(true);
    this.error.set(null);

    this.denuncias.consultarSeguimiento(folio, password).subscribe({
      next: respuesta => {
        this.denuncia.set(respuesta);
        this.consultando.set(false);
      },
      error: error => {
        this.error.set(error?.error?.mensaje ?? 'No fue posible consultar la denuncia.');
        this.consultando.set(false);
      }
    });
  }

  nuevaConsulta(): void {
    this.denuncia.set(null);
    this.form.reset();
  }

  soloNumeros(evento: KeyboardEvent): void {
    if (!/^[0-9]$/.test(evento.key) && evento.key.length === 1) {
      evento.preventDefault();
    }
  }

  claseEstatus(codigo: string): string {
    if (codigo === 'FINALIZADA') { return 'distintivo distintivo--finalizada'; }
    if (codigo === 'CANCELADA')  { return 'distintivo distintivo--cancelada'; }
    return 'distintivo distintivo--proceso';
  }
}
