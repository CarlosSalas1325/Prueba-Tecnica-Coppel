import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import {
  AbstractControl, FormBuilder, FormGroup, ReactiveFormsModule, ValidationErrors, Validators
} from '@angular/forms';

import { CatalogoService } from '../../core/catalogo.service';
import { DenunciaService } from '../../core/denuncia.service';
import { Catalogo, DenunciaCreada, NuevaDenuncia, Pais } from '../../core/models';

/** Verifica que la contraseña y su confirmación coincidan. */
function contrasenasIguales(grupo: AbstractControl): ValidationErrors | null {
  const password = grupo.get('password')?.value;
  const confirmacion = grupo.get('confirmacionPassword')?.value;
  return !password || !confirmacion || password === confirmacion ? null : { contrasenasDiferentes: true };
}

@Component({
  selector: 'app-registro',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './registro.component.html',
  styleUrl: './registro.component.css'
})
export class RegistroComponent implements OnInit {

  private readonly fb = inject(FormBuilder);
  private readonly catalogos = inject(CatalogoService);
  private readonly denuncias = inject(DenunciaService);

  /** Nombre y controles que integran cada uno de los 4 pasos. */
  readonly pasos = [
    { titulo: 'Datos de la denuncia', campos: ['idEmpresa', 'idPais', 'idEstado', 'numeroCentro'] },
    { titulo: 'Contacto',             campos: ['anonimo', 'nombreCompleto', 'correo', 'telefono'] },
    { titulo: 'Detalle de denuncia',  campos: ['detalle', 'fechaHechos', 'password', 'confirmacionPassword'] },
    { titulo: 'Revisión y envío',     campos: [] }
  ];

  readonly pasoActual = signal(0);
  readonly empresas = signal<Catalogo[]>([]);
  readonly paises = signal<Pais[]>([]);
  readonly estados = signal<Catalogo[]>([]);
  readonly enviando = signal(false);
  readonly errorApi = signal<string | null>(null);
  readonly resultado = signal<DenunciaCreada | null>(null);
  readonly mostrarPassword = signal(false);
  readonly mostrarConfirmacion = signal(false);

  readonly hoy = new Date().toISOString().substring(0, 10);

  readonly form: FormGroup = this.fb.group({
    // Paso 1
    idEmpresa: [null as number | null, Validators.required],
    idPais: [null as number | null, Validators.required],
    idEstado: [{ value: null as number | null, disabled: true }, Validators.required],
    numeroCentro: ['', [Validators.required, Validators.pattern(/^[0-9]{1,9}$/)]],
    // Paso 2
    anonimo: [null as boolean | null, Validators.required],
    nombreCompleto: [''],
    correo: [''],
    telefono: [''],
    // Paso 3
    detalle: ['', [Validators.required, Validators.minLength(10), Validators.maxLength(5000)]],
    fechaHechos: ['', Validators.required],
    password: ['', [Validators.required, Validators.minLength(8)]],
    confirmacionPassword: ['', Validators.required]
  }, { validators: contrasenasIguales });

  ngOnInit(): void {
    this.catalogos.empresas().subscribe(datos => this.empresas.set(datos));
    this.catalogos.paises().subscribe(datos => this.paises.set(datos));

    // Los estados dependen del país elegido
    this.form.get('idPais')!.valueChanges.subscribe(idPais => this.alCambiarPais(idPais));

    // Los datos de contacto solo son obligatorios si la denuncia no es anónima
    this.form.get('anonimo')!.valueChanges.subscribe(anonimo => this.alCambiarAnonimato(anonimo));
  }

  // ---------------------------------------------------------------- catálogos

  private alCambiarPais(idPais: number | null): void {
    const control = this.form.get('idEstado')!;
    control.reset(null, { emitEvent: false });
    this.estados.set([]);

    if (!idPais) {
      control.disable({ emitEvent: false });
      return;
    }

    this.catalogos.estados(idPais).subscribe(datos => {
      this.estados.set(datos);
      control.enable({ emitEvent: false });
    });
  }

  private alCambiarAnonimato(anonimo: boolean | null): void {
    const nombre = this.form.get('nombreCompleto')!;
    const correo = this.form.get('correo')!;
    const telefono = this.form.get('telefono')!;

    if (anonimo === false) {
      nombre.setValidators([Validators.required, Validators.maxLength(150)]);
      correo.setValidators([Validators.required, Validators.email]);
      telefono.setValidators([Validators.required, Validators.pattern(/^[0-9]{10,20}$/)]);
    } else {
      nombre.clearValidators();
      correo.clearValidators();
      telefono.clearValidators();
      nombre.reset('', { emitEvent: false });
      correo.reset('', { emitEvent: false });
      telefono.reset('', { emitEvent: false });
    }

    nombre.updateValueAndValidity({ emitEvent: false });
    correo.updateValueAndValidity({ emitEvent: false });
    telefono.updateValueAndValidity({ emitEvent: false });
  }

  // ------------------------------------------------------------- navegación

  pasoValido(indice: number): boolean {
    const campos = this.pasos[indice].campos;
    const camposOk = campos.every(campo => {
      const control = this.form.get(campo)!;
      return control.disabled ? false : control.valid;
    });

    // El paso 3 además exige que las contraseñas coincidan
    if (indice === 2) {
      return camposOk && !this.form.hasError('contrasenasDiferentes');
    }
    return camposOk;
  }

  siguiente(): void {
    const indice = this.pasoActual();
    if (!this.pasoValido(indice)) {
      this.pasos[indice].campos.forEach(campo => this.form.get(campo)!.markAsTouched());
      return;
    }
    this.pasoActual.set(Math.min(indice + 1, this.pasos.length - 1));
  }

  anterior(): void {
    this.pasoActual.set(Math.max(this.pasoActual() - 1, 0));
  }

  irAlPaso(indice: number): void {
    // Solo se permite regresar a un paso ya completado
    if (indice < this.pasoActual()) {
      this.pasoActual.set(indice);
    }
  }

  // ------------------------------------------------------------------ envío

  enviar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const valores = this.form.getRawValue();
    const anonimo = valores.anonimo === true;

    const carga: NuevaDenuncia = {
      idEmpresa: Number(valores.idEmpresa),
      idPais: Number(valores.idPais),
      idEstado: Number(valores.idEstado),
      numeroCentro: Number(valores.numeroCentro),
      anonimo,
      nombreCompleto: anonimo ? null : valores.nombreCompleto,
      correo: anonimo ? null : valores.correo,
      telefono: anonimo ? null : valores.telefono,
      detalle: valores.detalle,
      fechaHechos: valores.fechaHechos,
      password: valores.password,
      confirmacionPassword: valores.confirmacionPassword
    };

    this.enviando.set(true);
    this.errorApi.set(null);

    this.denuncias.registrar(carga).subscribe({
      next: respuesta => {
        this.resultado.set(respuesta);
        this.enviando.set(false);
      },
      error: error => {
        this.errorApi.set(error?.error?.mensaje ?? 'No fue posible registrar la denuncia. Intenta de nuevo.');
        this.enviando.set(false);
      }
    });
  }

  // ------------------------------------------------------------------ apoyo

  control(nombre: string): AbstractControl {
    return this.form.get(nombre)!;
  }

  invalido(nombre: string): boolean {
    const control = this.control(nombre);
    return control.touched && control.invalid;
  }

  /** Impide capturar cualquier carácter que no sea dígito en el número de centro. */
  soloNumeros(evento: KeyboardEvent): void {
    if (!/^[0-9]$/.test(evento.key) && evento.key.length === 1) {
      evento.preventDefault();
    }
  }

  alternarPassword(): void {
    this.mostrarPassword.update(v => !v);
  }

  alternarConfirmacion(): void {
    this.mostrarConfirmacion.update(v => !v);
  }

  nombreEmpresa(): string {
    return this.empresas().find(e => e.id === Number(this.form.get('idEmpresa')!.value))?.nombre ?? '';
  }

  nombrePais(): string {
    return this.paises().find(p => p.id === Number(this.form.get('idPais')!.value))?.nombre ?? '';
  }

  nombreEstado(): string {
    return this.estados().find(e => e.id === Number(this.form.get('idEstado')!.value))?.nombre ?? '';
  }
}
