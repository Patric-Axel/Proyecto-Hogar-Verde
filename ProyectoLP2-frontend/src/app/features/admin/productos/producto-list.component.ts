import { CurrencyPipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Producto } from '../../../core/models/api.models';
import { ProductoService } from '../../../core/services/producto.service';

@Component({imports:[RouterLink,CurrencyPipe],template:`<div class="page-title"><div><small>ADMINISTRACIÓN</small><h1>Productos</h1></div><a class="button" routerLink="/admin/productos/nuevo">Nuevo producto</a></div>
  @if(error()){<p class="alert error">{{error()}}</p>}<div class="table-wrap"><table><thead><tr><th>ID</th><th>Nombre</th><th>Precio</th><th>Stock</th><th>Categoría</th><th>Proveedor</th><th>Estado</th><th></th></tr></thead>
  <tbody>@for(p of productos();track p.id){<tr><td>{{p.id}}</td><td>{{p.nombre}}</td><td>{{p.precio|currency:'PEN':'S/ '}}</td><td>{{p.cantidad}}</td><td>{{p.categoria}}</td><td>{{p.proveedor}}</td><td><span class="badge">{{p.estado}}</span></td><td><a [routerLink]="['/admin/productos',p.id,'editar']">Editar</a></td></tr>}</tbody></table></div>`})
export class ProductoListComponent implements OnInit {private api=inject(ProductoService);productos=signal<Producto[]>([]);error=signal('');ngOnInit(){this.api.listar().subscribe({next:v=>this.productos.set(v),error:e=>this.error.set(e.userMessage)});}}
