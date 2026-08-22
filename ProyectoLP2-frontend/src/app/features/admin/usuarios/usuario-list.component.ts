import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Usuario } from '../../../core/models/api.models';
import { UsuarioService } from '../../../core/services/usuario.service';

@Component({imports:[RouterLink],template:`<div class="page-title"><div><small>ADMINISTRACIÓN</small><h1>Usuarios</h1></div><a class="button" routerLink="/admin/usuarios/nuevo">Nuevo usuario</a></div>
  @if(error()){<p class="alert error">{{error()}}</p>}<div class="table-wrap"><table><thead><tr><th>ID</th><th>Nombre</th><th>Correo</th><th>Rol</th><th>Estado</th><th>Registro</th><th></th></tr></thead><tbody>
  @for(u of usuarios();track u.id){<tr><td>{{u.id}}</td><td>{{u.nombre}} {{u.apellido}}</td><td>{{u.correo}}</td><td>{{u.rol}}</td><td><span class="badge">{{u.estado}}</span></td><td>{{u.fechaRegistro}}</td><td><a [routerLink]="['/admin/usuarios',u.id,'editar']">Editar</a></td></tr>}</tbody></table></div>`})
export class UsuarioListComponent implements OnInit {private api=inject(UsuarioService);usuarios=signal<Usuario[]>([]);error=signal('');ngOnInit(){this.api.listar().subscribe({next:v=>this.usuarios.set(v),error:e=>this.error.set(e.userMessage)});}}
