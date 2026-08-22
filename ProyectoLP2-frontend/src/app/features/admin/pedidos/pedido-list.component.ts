import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { Catalogo, Pedido } from '../../../core/models/api.models';
import { CatalogoService } from '../../../core/services/catalogo.service';
import { PedidoService } from '../../../core/services/pedido.service';

@Component({imports:[CurrencyPipe,DatePipe],template:`<div class="page-title"><div><small>ADMINISTRACIÓN</small><h1>Pedidos</h1></div></div>
  @if(error()){<p class="alert error">{{error()}}</p>}<div class="table-wrap"><table><thead><tr><th>ID</th><th>Fecha</th><th>Cliente</th><th>Total</th><th>Estado</th><th>Productos</th></tr></thead><tbody>
  @for(p of pedidos();track p.id){<tr><td>{{p.id}}</td><td>{{p.fecha|date:'short'}}</td><td>{{p.usuario}}</td><td>{{p.total|currency:'PEN':'S/ '}}</td><td><select [value]="p.estadoId" (change)="cambiar(p,$event)">@for(e of estados();track e.id){<option [value]="e.id" [selected]="e.id === p.estadoId">{{e.nombre}}</option>}</select></td><td>{{p.items.length}}</td></tr>}</tbody></table></div>`})
export class PedidoListComponent implements OnInit {private api=inject(PedidoService);private cats=inject(CatalogoService);pedidos=signal<Pedido[]>([]);estados=signal<Catalogo[]>([]);error=signal('');ngOnInit(){this.cargar();this.cats.estadosPedido().subscribe(v=>this.estados.set(v));}cargar(){this.api.listar().subscribe({next:v=>this.pedidos.set(v),error:e=>this.error.set(e.userMessage)});}cambiar(p:Pedido,event:Event){const id=Number((event.target as HTMLSelectElement).value);this.api.cambiarEstado(p.id,id).subscribe({next:()=>this.cargar(),error:e=>this.error.set(e.userMessage)});}}
