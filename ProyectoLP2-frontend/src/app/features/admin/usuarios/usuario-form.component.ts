import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Catalogo, UsuarioRequest } from '../../../core/models/api.models';
import { CatalogoService } from '../../../core/services/catalogo.service';
import { UsuarioService } from '../../../core/services/usuario.service';

@Component({imports:[ReactiveFormsModule,RouterLink],template:`<div class="page-title"><div><small>ADMINISTRACIÓN</small><h1>{{id?'Editar':'Nuevo'}} usuario</h1></div></div>
  @if(error()){<p class="alert error">{{error()}}</p>}<form class="panel form-grid" [formGroup]="form" (ngSubmit)="guardar()">
  <label>Nombre<input formControlName="nombre"></label><label>Apellido<input formControlName="apellido"></label>
  <label>Correo<input type="email" formControlName="correo"></label><label>Contraseña<input type="password" formControlName="contrasena" [placeholder]="id?'Dejar vacía para conservar':'Mínimo 8 caracteres'"></label>
  <label>Rol<select formControlName="rolId">@for(x of roles();track x.id){<option [value]="x.id">{{x.nombre}}</option>}</select></label>
  <label>Estado<select formControlName="estadoId">@for(x of estados();track x.id){<option [value]="x.id">{{x.nombre}}</option>}</select></label>
  <div class="actions"><button [disabled]="form.invalid">Guardar</button><a class="button secondary" routerLink="/admin/usuarios">Cancelar</a></div></form>`,styles:[`.actions{display:flex;gap:.8rem;grid-column:1/-1}`]})
export class UsuarioFormComponent implements OnInit {private fb=inject(FormBuilder);private api=inject(UsuarioService);private cats=inject(CatalogoService);private route=inject(ActivatedRoute);private router=inject(Router);id=Number(this.route.snapshot.paramMap.get('id'))||0;roles=signal<Catalogo[]>([]);estados=signal<Catalogo[]>([]);error=signal('');form=this.fb.nonNullable.group({nombre:['',Validators.required],apellido:[''],correo:['',[Validators.required,Validators.email]],contrasena:[''],rolId:[2,Validators.required],estadoId:[1,Validators.required]});ngOnInit(){forkJoin({roles:this.cats.roles(),estados:this.cats.estados()}).subscribe(v=>{this.roles.set(v.roles);this.estados.set(v.estados)});if(this.id)this.api.buscar(this.id).subscribe(u=>this.form.patchValue({...u,contrasena:''}));else this.form.controls.contrasena.addValidators([Validators.required,Validators.minLength(8)]);}guardar(){if(this.form.invalid)return;const raw=this.form.getRawValue();const data:UsuarioRequest={...raw,contrasena:raw.contrasena.trim()||null};const call=this.id?this.api.actualizar(this.id,data):this.api.crear(data);call.subscribe({next:()=>this.router.navigateByUrl('/admin/usuarios'),error:e=>this.error.set(e.userMessage)});}}
