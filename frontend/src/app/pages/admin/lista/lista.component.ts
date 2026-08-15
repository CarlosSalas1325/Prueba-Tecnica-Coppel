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
  readonly guardando = signal(false);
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
    this.cargar();
  }

  reactivarCaso(folio: string): void {
    this.guardando.set(true);
    this.error.set(null);

    this.denuncias.reabrir(folio).subscribe({
      next: () => {
        this.guardando.set(false);
        this.cargar();
      },
      error: (error) => {
        this.error.set(error?.error?.mensaje ?? 'No fue posible reactivar la denuncia.');
        this.guardando.set(false);
      }
    });
  }

  private cargar(): void {
    this.cargando.set(true);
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


  haceDiezDias(): Date {
    const hoy = new Date();
    const haceDiezDias = new Date(hoy);
    haceDiezDias.setDate(hoy.getDate() - 10);
    return haceDiezDias;
  }

  puedeReactivar(denuncia: DenunciaResumen): boolean {
    if (denuncia.codigoEstatus !== 'FINALIZADA' && denuncia.codigoEstatus !== 'CANCELADA') {
      return false;
    }
    return !!denuncia.fechaRegistro && new Date(denuncia.fechaRegistro) >= this.haceDiezDias();
  }

  diasRestantes(denuncia: DenunciaResumen): number {
    if (!denuncia.fechaRegistro) {
      return 0;
    }
    const fechaRegistro = new Date(denuncia.fechaRegistro);
    const hoy = new Date();
    const diferencia = hoy.getTime() - fechaRegistro.getTime();
    const diasTranscurridos = Math.floor(diferencia / (1000 * 60 * 60 * 24));
    return Math.max(0, 10 - diasTranscurridos);
  }
}
