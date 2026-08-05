import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { CatalogoService } from '../../../core/catalogo.service';
import { DenunciaService } from '../../../core/denuncia.service';
import { DenunciaDetalle, Estatus } from '../../../core/models';

/** CU3: detalle del folio, captura de comentarios y cambio de estatus. */
@Component({
  selector: 'app-detalle',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './detalle.component.html'
})
export class DetalleComponent implements OnInit {

  private readonly fb = inject(FormBuilder);
  private readonly ruta = inject(ActivatedRoute);
  private readonly denuncias = inject(DenunciaService);
  private readonly catalogos = inject(CatalogoService);

  readonly folio = this.ruta.snapshot.paramMap.get('folio') ?? '';

  readonly cargando = signal(true);
  readonly guardando = signal(false);
  readonly error = signal<string | null>(null);
  readonly exito = signal<string | null>(null);
  readonly denuncia = signal<DenunciaDetalle | null>(null);
  readonly estatusDisponibles = signal<Estatus[]>([]);

  readonly formComentario = this.fb.nonNullable.group({
    comentario: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(2000)]]
  });

  readonly formEstatus = this.fb.nonNullable.group({
    codigoEstatus: ['', Validators.required],
    comentario: ['']
  });

  ngOnInit(): void {
    this.cargar();
    this.catalogos.estatus().subscribe(datos => this.estatusDisponibles.set(datos));
  }

  private cargar(): void {
    this.denuncias.detalle(this.folio).subscribe({
      next: datos => {
        this.denuncia.set(datos);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No fue posible cargar la denuncia.');
        this.cargando.set(false);
      }
    });
  }

  comentar(): void {
    if (this.formComentario.invalid) {
      this.formComentario.markAllAsTouched();
      return;
    }

    this.guardando.set(true);
    this.mensajes(null, null);

    this.denuncias.comentar(this.folio, this.formComentario.getRawValue().comentario).subscribe({
      next: () => {
        this.formComentario.reset();
        this.guardando.set(false);
        this.exito.set('Comentario agregado');
        this.cargar();
      },
      error: error => {
        this.error.set(error?.error?.mensaje ?? 'No fue posible agregar el comentario.');
        this.guardando.set(false);
      }
    });
  }

  cambiarEstatus(): void {
    if (this.formEstatus.invalid) {
      this.formEstatus.markAllAsTouched();
      return;
    }

    const { codigoEstatus, comentario } = this.formEstatus.getRawValue();
    this.guardando.set(true);
    this.mensajes(null, null);

    this.denuncias.cambiarEstatus(this.folio, codigoEstatus, comentario).subscribe({
      next: actualizada => {
        this.denuncia.set(actualizada);
        this.formEstatus.reset({ codigoEstatus: '', comentario: '' });
        this.guardando.set(false);
        this.exito.set(`La denuncia quedó ${actualizada.estatus.toLowerCase()}`);
      },
      error: error => {
        this.error.set(error?.error?.mensaje ?? 'No fue posible cambiar el estatus.');
        this.guardando.set(false);
      }
    });
  }

  private mensajes(error: string | null, exito: string | null): void {
    this.error.set(error);
    this.exito.set(exito);
  }

  claseEstatus(codigo: string): string {
    if (codigo === 'FINALIZADA') { return 'distintivo distintivo--finalizada'; }
    if (codigo === 'CANCELADA')  { return 'distintivo distintivo--cancelada'; }
    return 'distintivo distintivo--proceso';
  }
}
