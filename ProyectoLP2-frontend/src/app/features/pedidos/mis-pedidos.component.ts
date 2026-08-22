import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Pedido } from '../../core/models/api.models';
import { AuthService } from '../../core/services/auth.service';
import { PedidoService } from '../../core/services/pedido.service';

@Component({
  imports: [CurrencyPipe, DatePipe, RouterLink],
  template: `<div class="page-title"><div><small>{{esAdmin()?'ADMINISTRACIÓN':'MI CUENTA'}}</small><h1>{{esAdmin()?'Todos los pedidos':'Mis pedidos'}}</h1></div></div>
    @if(cargando()){<p>Cargando pedidos...</p>}@if(error()){<p class="alert error">{{error()}}</p>}
    <div class="orders">@for(p of pedidos();track p.id){<article class="panel"><header><div><small>PEDIDO #{{p.id}}</small><h2>{{p.fecha|date:'medium'}}</h2>
      @if(esAdmin()){<p class="cliente"><strong>Cliente:</strong> {{p.usuario}} {{p.usuarioApellido||''}} · {{p.usuarioCorreo}}</p>}
      </div><span class="badge">{{p.estado}}</span></header><ul>@for(i of p.items;track i.productoId){<li><span>{{i.producto}} × {{i.cantidad}}</span><strong>{{i.subtotal|currency:'PEN':'S/ '}}</strong></li>}</ul>
      <footer>Total: {{p.total|currency:'PEN':'S/ '}}</footer></article>}@empty{@if(!cargando()){<div class="panel"><p>No hay pedidos registrados.</p><a class="button" routerLink="/catalogo">Explorar catálogo</a></div>}}</div>`,
  styles: [`.orders{display:grid;gap:1rem}.panel header,.panel li,.panel footer{display:flex;justify-content:space-between;align-items:center;gap:1rem}.panel h2{font:inherit;margin:.25rem 0}.cliente{margin:.45rem 0;color:#53645a}.panel ul{list-style:none;padding:0;border-block:1px solid #e1e9e3}.panel li{padding:.75rem 0}.panel footer{font-size:1.2rem;font-weight:800;padding-top:1rem}`]
})
export class MisPedidosComponent implements OnInit {
  private api = inject(PedidoService);
  private auth = inject(AuthService);
  pedidos = signal<Pedido[]>([]);
  error = signal('');
  cargando = signal(true);
  esAdmin = () => this.auth.usuario()?.rolId === 1;
  ngOnInit() {
    this.api.propios().subscribe({
      next: pedidos => { this.pedidos.set(pedidos); this.cargando.set(false); },
      error: error => { this.error.set(error.userMessage); this.cargando.set(false); }
    });
  }
}
