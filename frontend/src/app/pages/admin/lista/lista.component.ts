import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

import { DenunciaService } from '../../../core/denuncia.service';
import { DenunciaResumen } from '../../../core/models';

/** CU3: listado de folios registrados. */
@Component({
  selector: 'app-lista',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './lista.component.html'
})
export class ListaComponent implements OnInit {

  private readonly denuncias = inject(DenunciaService);

  readonly cargando = signal(true);
  readonly error = signal<string | null>(null);
  readonly registros = signal<DenunciaResumen[]>([]);
  readonly filtro = signal<string>('TODAS');

  readonly visibles = computed(() => {
    const filtro = this.filtro();
    return filtro === 'TODAS'
      ? this.registros()
      : this.registros().filter(d => d.codigoEstatus === filtro);
  });

  readonly enProceso = computed(() => this.registros().filter(d => d.codigoEstatus === 'EN_PROCESO').length);

  ngOnInit(): void {
    this.denuncias.listar().subscribe({
      next: datos => {
        this.registros.set(datos);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No fue posible cargar las denuncias.');
        this.cargando.set(false);
      }
    });
  }

  claseEstatus(codigo: string): string {
    if (codigo === 'FINALIZADA') { return 'distintivo distintivo--finalizada'; }
    if (codigo === 'CANCELADA')  { return 'distintivo distintivo--cancelada'; }
    return 'distintivo distintivo--proceso';
  }
}
